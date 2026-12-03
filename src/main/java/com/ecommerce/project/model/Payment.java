package com.ecommerce.project.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long paymentId;

    @NotBlank
    @Size(min = 4, message = "Payment method must be atleast of 4 Characters")
    private String paymentMethod;

    private String pgStatus;
    private String pgPaymentId;
    private String pgResponseMessage;
    private String pgName;

    @OneToOne(mappedBy = "payment", cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            orphanRemoval = true)
    private Order order;

    public Payment(String paymentMethod, String pgStatus, String pgPaymentId, String pgResponseMessage, String pgName) {
        this.paymentMethod = paymentMethod;
        this.pgStatus = pgStatus;
        this.pgPaymentId = pgPaymentId;
        this.pgResponseMessage = pgResponseMessage;
        this.pgName = pgName;
    }
}
