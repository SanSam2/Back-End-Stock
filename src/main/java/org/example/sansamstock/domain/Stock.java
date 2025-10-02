package org.example.sansamstock.domain;

import jakarta.persistence.*;
import lombok.Getter;


@Entity
@Table(name = "stock")
@Getter
public class Stock {

    @Id
    @Column(name = "stock_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    @Column(name = "product_details_id", nullable = false)
    private Long productDetailsId;


    protected Stock() {
        //JPA only
    }

    public Stock(int stockQuantity, Long productDetailsId) {
        this.stockQuantity = stockQuantity;
        this.productDetailsId = productDetailsId;
    }


}