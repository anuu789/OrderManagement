package com.example.demo.controller;

import com.example.demo.dto.InvoiceResponseDTO;
import com.example.demo.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/invoices")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    
    @PostMapping("/generate/{orderId}")
    public ResponseEntity<InvoiceResponseDTO> generate(@PathVariable UUID orderId) {
        return ResponseEntity.ok(invoiceService.createInvoiceForOrder(orderId));
    }

    
    @PatchMapping("/pay/{invoiceId}")
    public ResponseEntity<InvoiceResponseDTO> pay(@PathVariable UUID invoiceId) {
        return ResponseEntity.ok(invoiceService.markAsPaid(invoiceId));
    }
}