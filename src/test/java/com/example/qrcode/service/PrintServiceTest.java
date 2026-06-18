package com.example.qrcode.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class PrintServiceTest {

    @Test
    public void testBuildBtxml() {
        ObjectMapper objectMapper = new ObjectMapper();
        PrintService printService = new PrintService(objectMapper);
        
        String btwFile = "C:\\Labels\\template.btw";
        String printer = "Zebra GK420t";
        String jsonData = "{\"itemCode\":\"ITM-12\"}";
        int printQty = 5;

        String btxml = printService.buildBtxml(btwFile, printer, jsonData, printQty);

        assertTrue(btxml.contains("<IdenticalCopiesOfLabel>5</IdenticalCopiesOfLabel>"), 
                "BTXML should contain identical copies count specified by printQty");
        assertTrue(btxml.contains("<Format>C:\\Labels\\template.btw</Format>"),
                "BTXML should contain format filename");
        assertTrue(btxml.contains("<Printer>Zebra GK420t</Printer>"),
                "BTXML should contain printer name");
        assertTrue(btxml.contains("<Value><![CDATA[" + jsonData + "]]></Value>"),
                "BTXML should wrap json data in CDATA block");
    }
}
