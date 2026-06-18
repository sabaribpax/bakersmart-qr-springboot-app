package com.example.qrcode.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;

@Service
public class PrintService {

    private static final Logger log = LoggerFactory.getLogger(PrintService.class);

    @Value("${bartender.exe-path}")
    private String exePath;

    @Value("${bartender.btw-path}")
    private String btwPath;

    @Value("${bartender.printer-name}")
    private String printerName;

    private final ObjectMapper objectMapper;

    public PrintService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public boolean print(String itemCode, String itemName, String batchNo, String expiry, String uom, int printQty) {
        try {
            // 1. Build the map and convert to a clean JSON string
            Map<String, String> dataMap = new HashMap<>();
            dataMap.put("itemCode", itemCode);
            dataMap.put("itemName", itemName);
            dataMap.put("batchNo", batchNo);
            dataMap.put("expiry", expiry);
            dataMap.put("uom", uom);

            String jsonString = objectMapper.writeValueAsString(dataMap);
            log.info("Constructed QR Code JSON payload: {}", jsonString);
            return print(jsonString, printQty);
        } catch (Exception e) {
            log.error("Failed to serialize label data: ", e);
            return false;
        }
    }

    public boolean print(String rawText, int printQty) {
        File tempXmlFile = null;
        try {
            // 2. Build the BTXML script using CDATA to safely wrap JSON/raw data
            String btxml = buildBtxml(btwPath, printerName, rawText, printQty);
            log.debug("Generated BTXML: \n{}", btxml);

            // 3. Write BTXML to a temporary file
            tempXmlFile = File.createTempFile("bt_print_", ".xml");
            Files.writeString(tempXmlFile.toPath(), btxml, StandardOpenOption.WRITE);
            log.info("Created temporary print script: {}", tempXmlFile.getAbsolutePath());

            // 4. Construct Command Line and execute process
            log.info("Verifying BarTender executable at: {}", exePath);
            File exeFile = new File(exePath);
            if (!exeFile.exists()) {
                log.error("BarTender executable not found at specified path: {}. Please verify your configuration in application.properties.", exePath);
                return false;
            }

            // Command syntax: "path/to/bartend.exe" /X /XMLScript="path/to/xml"
            log.info("Executing BarTender command line...");
            ProcessBuilder pb = new ProcessBuilder(
                    exePath,
                    "/X",
                    "/XMLScript=" + tempXmlFile.getAbsolutePath()
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();

            // Read the output logs of BarTender
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.info("[BarTender Output] {}", line);
                }
            }

            int exitCode = process.waitFor();
            log.info("BarTender process completed with exit code: {}", exitCode);
            return exitCode == 0;

        } catch (Exception e) {
            log.error("Failed to execute print job: ", e);
            return false;
        } finally {
            // Clean up the temporary XML script
            if (tempXmlFile != null && tempXmlFile.exists()) {
                boolean deleted = tempXmlFile.delete();
                log.info("Deleted temporary print script: {} (Success: {})", tempXmlFile.getAbsolutePath(), deleted);
            }
        }
    }

    String buildBtxml(String btwFile, String printer, String jsonData, int printQty) {
        String printerTag = (printer == null || printer.trim().isEmpty()) ? "" : "                <Printer>" + printer + "</Printer>\n";
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<XMLScript Version=\"2.0\">\n" +
                "    <Command Name=\"PrintJob\">\n" +
                "        <Print>\n" +
                "            <Format>" + btwFile + "</Format>\n" +
                "            <PrintSetup>\n" +
                printerTag +
                "                <IdenticalCopiesOfLabel>" + printQty + "</IdenticalCopiesOfLabel>\n" +
                "            </PrintSetup>\n" +
                "            <NamedSubString Name=\"QrData\">\n" +
                "                <Value><![CDATA[" + jsonData + "]]></Value>\n" +
                "            </NamedSubString>\n" +
                "        </Print>\n" +
                "    </Command>\n" +
                "</XMLScript>";
    }
}
