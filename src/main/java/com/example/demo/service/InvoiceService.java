package com.example.demo.service;

import com.example.demo.dto.InvoiceResponseDTO;
import com.example.demo.entity.Invoice;
import com.example.demo.entity.Order;
import com.example.demo.repository.InvoiceRepository;
import com.example.demo.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;
    
    @Autowired
    private OrderRepository orderRepository;

   
    @Transactional
    public InvoiceResponseDTO createInvoiceForOrder(UUID orderId) { 
        // Idempotency check: Agar invoice pehle se bana hai toh naya mat banao
        return invoiceRepository.findByOrderId(orderId)
                .map(this::mapToDTO)
                .orElseGet(() -> {
                    Order order = orderRepository.findById(orderId)
                            .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));

                    double base = order.getTotalAmount();
                    double tax = base * 0.18;

                    Invoice invoice = Invoice.builder()
                            .invoiceNumber("INV-" + System.currentTimeMillis())
                            .order(order)
                            .baseAmount(base)
                            .taxAmount(tax)
                            .totalAmount(base + tax)
                            .generatedAt(LocalDateTime.now())
                            .documentType("INVOICE") 
                            .status("PENDING")       
                            .build();

                    return mapToDTO(invoiceRepository.save(invoice));
                });
    }

    
    @Transactional
    public InvoiceResponseDTO markAsPaid(UUID invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        invoice.setStatus("PAID");
        invoice.setDocumentType("BILL"); 
        
        return mapToDTO(invoiceRepository.save(invoice));
    }

    
    private InvoiceResponseDTO mapToDTO(Invoice inv) {
        return new InvoiceResponseDTO(
            inv.getId(),
            inv.getInvoiceNumber(),
            inv.getOrder().getId(),
            inv.getTotalAmount(),
            inv.getDocumentType(),
            inv.getStatus(),
            inv.getOrder().getUser().getFullName(),
            inv.getGeneratedAt()
        );
    }
}