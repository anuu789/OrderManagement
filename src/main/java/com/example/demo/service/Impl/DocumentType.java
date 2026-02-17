package com.example.demo.service.Impl;

//Sirf InvoiceDoc aur BillDoc hi isse implement kar sakte hain
public sealed interface DocumentType permits InvoiceDoc, BillDoc {
 String getCode();
}


final record InvoiceDoc(String description) implements DocumentType {
 @Override public String getCode() { return "INV"; }
}

final record BillDoc(String transactionId) implements DocumentType {
 @Override public String getCode() { return "BILL"; }
}