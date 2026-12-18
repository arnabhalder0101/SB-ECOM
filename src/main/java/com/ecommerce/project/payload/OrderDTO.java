package com.ecommerce.project.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class OrderDTO {
    private Long orderId;
    private String email;
    private LocalDateTime orderDate;
    private Double totalAmount;
    private String orderStatus;
    private PaymentDTO payment;
    private AddressDTO address;
    private List<OrderItemDTO> orderItems;

}
