package com.example.qrcode.controller;

import com.example.qrcode.service.PrintService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "*")
@RestController
public class PrintController {

    private final PrintService printService;

    public PrintController(PrintService printService) {
        this.printService = printService;
    }

    /**
     * Exposes GET /printLabel endpoint.
     * Takes parameters as URL query parameters.
     *
     * Example:
     * http://localhost:8082/printLabel?itemCode=ITM-12&itemName=Widget&batchNo=B01&expiry=2026-12-31&uom=PCS
     */
    @GetMapping("/printLabel")
    public ResponseEntity<String> printLabel(
            @RequestParam(name = "itemCode", required = false) String itemCode,
            @RequestParam(name = "itemName", required = false) String itemName,
            @RequestParam(name = "batchNo", required = false) String batchNo,
            @RequestParam(name = "expiry", required = false) String expiry,
            @RequestParam(name = "uom", required = false) String uom,
            @RequestParam(name = "printQty", defaultValue = "1") int printQty,
            @RequestParam(name = "rawText", required = false) String rawText) {

        boolean success;
        if (rawText != null && !rawText.trim().isEmpty()) {
            success = printService.print(rawText, printQty);
        } else {
            success = printService.print(itemCode, itemName, batchNo, expiry, uom, printQty);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_HTML);

        String htmlContent = buildHtmlResponse(success, itemCode, itemName, batchNo, expiry, uom, printQty, null);

        if (success) {
            return new ResponseEntity<>(htmlContent, headers, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(htmlContent, headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private String buildHtmlResponse(boolean success, String itemCode, String itemName, String batchNo, String expiry, String uom, int printQty, String errorMessage) {
        String themeColor = success ? "#10b981" : "#ef4444";
        String iconSvg = success 
            ? "<svg class=\"icon-svg success\" viewBox=\"0 0 52 52\"><circle class=\"icon-circle\" cx=\"26\" cy=\"26\" r=\"25\" fill=\"none\"/><path class=\"icon-check\" fill=\"none\" d=\"M14.1 27.2l7.1 7.2 16.7-16.8\"/></svg>"
            : "<svg class=\"icon-svg error\" viewBox=\"0 0 52 52\"><circle class=\"icon-circle-err\" cx=\"26\" cy=\"26\" r=\"25\" fill=\"none\"/><path class=\"icon-cross-1\" fill=\"none\" d=\"M16 16 36 36\"/><path class=\"icon-cross-2\" fill=\"none\" d=\"M36 16 16 36\"/></svg>";
        
        String title = success ? "Print Job Dispatched" : "Print Failed";
        String subtitle = success 
            ? "Your label print job has been successfully sent to the BarTender queue."
            : (errorMessage != null ? errorMessage : "Failed to print label. Please check the server console logs for details.");

        return "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>" + title + " | Bakersmart</title>\n" +
                "    <link href=\"https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@500;700&display=swap\" rel=\"stylesheet\">\n" +
                "    <style>\n" +
                "        * { box-sizing: border-box; margin: 0; padding: 0; }\n" +
                "        body {\n" +
                "            font-family: 'Inter', sans-serif;\n" +
                "            background: radial-gradient(circle at 50% 50%, #1e293b, #0f172a);\n" +
                "            color: #f8fafc;\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            justify-content: center;\n" +
                "            min-height: 100vh;\n" +
                "            overflow: hidden;\n" +
                "            padding: 20px;\n" +
                "        }\n" +
                "        .card {\n" +
                "            background: rgba(30, 41, 59, 0.7);\n" +
                "            backdrop-filter: blur(12px);\n" +
                "            -webkit-backdrop-filter: blur(12px);\n" +
                "            border: 1px solid rgba(255, 255, 255, 0.08);\n" +
                "            border-radius: 20px;\n" +
                "            padding: 40px 30px;\n" +
                "            width: 100%;\n" +
                "            max-width: 480px;\n" +
                "            text-align: center;\n" +
                "            box-shadow: 0 20px 40px rgba(0, 0, 0, 0.4);\n" +
                "            transform: translateY(20px);\n" +
                "            opacity: 0;\n" +
                "            animation: slideUp 0.6s cubic-bezier(0.16, 1, 0.3, 1) forwards;\n" +
                "        }\n" +
                "        @keyframes slideUp {\n" +
                "            to { transform: translateY(0); opacity: 1; }\n" +
                "        }\n" +
                "        .icon-wrapper {\n" +
                "            width: 80px;\n" +
                "            height: 80px;\n" +
                "            margin: 0 auto 24px;\n" +
                "        }\n" +
                "        .icon-svg {\n" +
                "            width: 80px;\n" +
                "            height: 80px;\n" +
                "            display: block;\n" +
                "        }\n" +
                "        .icon-circle { stroke: #10b981; stroke-width: 2; stroke-dasharray: 166; stroke-dashoffset: 166; stroke-linecap: round; animation: stroke 0.6s cubic-bezier(0.65, 0, 0.45, 1) forwards; }\n" +
                "        .icon-circle-err { stroke: #ef4444; stroke-width: 2; stroke-dasharray: 166; stroke-dashoffset: 166; stroke-linecap: round; animation: stroke 0.6s cubic-bezier(0.65, 0, 0.45, 1) forwards; }\n" +
                "        .icon-check { transform-origin: 50% 50%; stroke: #10b981; stroke-width: 3; stroke-dasharray: 48; stroke-dashoffset: 48; stroke-linecap: round; animation: stroke 0.3s cubic-bezier(0.65, 0, 0.45, 1) 0.6s forwards; }\n" +
                "        .icon-cross-1 { transform-origin: 50% 50%; stroke: #ef4444; stroke-width: 3; stroke-dasharray: 48; stroke-dashoffset: 48; stroke-linecap: round; animation: stroke 0.3s cubic-bezier(0.65, 0, 0.45, 1) 0.4s forwards; }\n" +
                "        .icon-cross-2 { transform-origin: 50% 50%; stroke: #ef4444; stroke-width: 3; stroke-dasharray: 48; stroke-dashoffset: 48; stroke-linecap: round; animation: stroke 0.3s cubic-bezier(0.65, 0, 0.45, 1) 0.6s forwards; }\n" +
                "        @keyframes stroke {\n" +
                "            to { stroke-dashoffset: 0; }\n" +
                "        }\n" +
                "        h1 {\n" +
                "            font-size: 24px;\n" +
                "            font-weight: 700;\n" +
                "            margin-bottom: 12px;\n" +
                "            color: #ffffff;\n" +
                "            letter-spacing: -0.5px;\n" +
                "        }\n" +
                "        .subtitle {\n" +
                "            font-size: 14px;\n" +
                "            color: #94a3b8;\n" +
                "            line-height: 1.5;\n" +
                "            margin-bottom: 30px;\n" +
                "        }\n" +
                "        .details-grid {\n" +
                "            background: rgba(15, 23, 42, 0.4);\n" +
                "            border-radius: 12px;\n" +
                "            border: 1px solid rgba(255, 255, 255, 0.04);\n" +
                "            padding: 16px;\n" +
                "            text-align: left;\n" +
                "            margin-bottom: 30px;\n" +
                "            font-size: 13px;\n" +
                "        }\n" +
                "        .details-row {\n" +
                "            display: flex;\n" +
                "            justify-content: space-between;\n" +
                "            padding: 10px 0;\n" +
                "            border-bottom: 1px solid rgba(255, 255, 255, 0.04);\n" +
                "        }\n" +
                "        .details-row:last-child { border-bottom: none; }\n" +
                "        .label {\n" +
                "            color: #64748b;\n" +
                "            font-weight: 500;\n" +
                "        }\n" +
                "        .value {\n" +
                "            color: #e2e8f0;\n" +
                "            font-weight: 600;\n" +
                "            max-width: 240px;\n" +
                "            white-space: nowrap;\n" +
                "            overflow: hidden;\n" +
                "            text-overflow: ellipsis;\n" +
                "        }\n" +
                "        .mono { font-family: 'JetBrains Mono', monospace; font-size: 12px; color: " + themeColor + "; }\n" +
                "        .footer {\n" +
                "            margin-top: 10px;\n" +
                "        }\n" +
                "        .progress-container {\n" +
                "            width: 100%;\n" +
                "            height: 4px;\n" +
                "            background: rgba(255, 255, 255, 0.05);\n" +
                "            border-radius: 2px;\n" +
                "            overflow: hidden;\n" +
                "            margin-top: 16px;\n" +
                "        }\n" +
                "        .progress-bar {\n" +
                "            height: 100%;\n" +
                "            width: 100%;\n" +
                "            background: " + themeColor + ";\n" +
                "            animation: countdown 5s linear forwards;\n" +
                "            transform-origin: left;\n" +
                "        }\n" +
                "        @keyframes countdown {\n" +
                "            from { transform: scaleX(1); }\n" +
                "            to { transform: scaleX(0); }\n" +
                "        }\n" +
                "        .close-note {\n" +
                "            font-size: 11px;\n" +
                "            color: #475569;\n" +
                "        }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"card\">\n" +
                "        <div class=\"icon-wrapper\">\n" +
                "            " + iconSvg + "\n" +
                "        </div>\n" +
                "        <h1>" + title + "</h1>\n" +
                "        <p class=\"subtitle\">" + subtitle + "</p>\n" +
                "        \n" +
                "        <div class=\"details-grid\">\n" +
                "            <div class=\"details-row\">\n" +
                "                <span class=\"label\">Item Name</span>\n" +
                "                <span class=\"value\" title=\"" + (itemName != null ? itemName : "-") + "\">" + (itemName != null ? itemName : "-") + "</span>\n" +
                "            </div>\n" +
                "            <div class=\"details-row\">\n" +
                "                <span class=\"label\">Item Code</span>\n" +
                "                <span class=\"value mono\">" + (itemCode != null ? itemCode : "-") + "</span>\n" +
                "            </div>\n" +
                "            <div class=\"details-row\">\n" +
                "                <span class=\"label\">Batch No</span>\n" +
                "                <span class=\"value mono\">" + (batchNo != null ? batchNo : "-") + "</span>\n" +
                "            </div>\n" +
                "            <div class=\"details-row\">\n" +
                "                <span class=\"label\">Expiry</span>\n" +
                "                <span class=\"value\">" + (expiry != null ? expiry : "-") + "</span>\n" +
                "            </div>\n" +
                "            <div class=\"details-row\">\n" +
                "                <span class=\"label\">UOM | Qty</span>\n" +
                "                <span class=\"value\">" + (uom != null ? uom : "-") + " | " + printQty + " copies</span>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "        \n" +
                "        <div class=\"footer\">\n" +
                "            <p class=\"close-note\">Closing window automatically in <span id=\"countdown-timer\">5</span>s</p>\n" +
                "            <div class=\"progress-container\">\n" +
                "                <div class=\"progress-bar\"></div>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "    </div>\n" +
                "    \n" +
                "    <script>\n" +
                "        let seconds = 5;\n" +
                "        const timerElement = document.getElementById('countdown-timer');\n" +
                "        const interval = setInterval(() => {\n" +
                "            seconds--;\n" +
                "            if (timerElement) {\n" +
                "                timerElement.innerText = seconds;\n" +
                "            }\n" +
                "            if (seconds <= 0) {\n" +
                "                clearInterval(interval);\n" +
                "            }\n" +
                "        }, 1000);\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";
    }
}
