package com.example.qrcode.controller;

import com.example.qrcode.service.PrintService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PrintController.class)
public class PrintControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PrintService printService;

    @Test
    public void testPrintLabelWithQty() throws Exception {
        when(printService.print(anyString(), anyString(), anyString(), anyString(), anyString(), anyInt()))
                .thenReturn(true);

        mockMvc.perform(get("/printLabel")
                        .param("itemCode", "ITM-12")
                        .param("itemName", "Widget")
                        .param("batchNo", "B01")
                        .param("expiry", "2026-12-31")
                        .param("uom", "PCS")
                        .param("printQty", "5"))
                .andExpect(status().isOk())
                .andExpect(content().string("Print job successfully sent to BarTender queue."));

        verify(printService).print("ITM-12", "Widget", "B01", "2026-12-31", "PCS", 5);
    }

    @Test
    public void testPrintLabelDefaultQty() throws Exception {
        when(printService.print(anyString(), anyString(), anyString(), anyString(), anyString(), anyInt()))
                .thenReturn(true);

        mockMvc.perform(get("/printLabel")
                        .param("itemCode", "ITM-12")
                        .param("itemName", "Widget")
                        .param("batchNo", "B01")
                        .param("expiry", "2026-12-31")
                        .param("uom", "PCS"))
                .andExpect(status().isOk())
                .andExpect(content().string("Print job successfully sent to BarTender queue."));

        verify(printService).print("ITM-12", "Widget", "B01", "2026-12-31", "PCS", 1);
    }

    @Test
    public void testPrintLabelWithRawText() throws Exception {
        when(printService.print(anyString(), anyInt()))
                .thenReturn(true);

        mockMvc.perform(get("/printLabel")
                        .param("rawText", "12345678")
                        .param("printQty", "3"))
                .andExpect(status().isOk())
                .andExpect(content().string("Print job successfully sent to BarTender queue."));

        verify(printService).print("12345678", 3);
    }
}
