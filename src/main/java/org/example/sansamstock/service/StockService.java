package org.example.sansamstock.service;

import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.example.sansamstock.global.exception.CustomException;
import org.example.sansamstock.global.exception.ErrorCode;
import org.example.sansamstock.domain.Stock;
import org.example.sansamstock.repository.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;

    @Transactional
    public void decreaseStock(Long productDetailId, int quantity) {
        log.error("들어왔다!!! 재고 감소 시작~!!");
        long now = System.currentTimeMillis();
        int updated = stockRepository.decreaseIfEnough(productDetailId, quantity);
        long afterDecrease = System.currentTimeMillis();
        log.error("재고감소에 걸린 시간 = {}", afterDecrease-now);
        log.error("감소 완료 시각 = {}, decreaseStock detailId={}, qty={}, updated={}", LocalDateTime.now(),productDetailId, quantity, updated);
        if (updated == 0) {
            throw new CustomException(ErrorCode.NOT_ENOUGH_STOCK);
        }
    }

    @Transactional
    public void increaseStock(Long productDetailId, int quantity) {
        stockRepository.increase(productDetailId, quantity);
    }

    @Transactional(readOnly = true)
    public int checkItemStock(Long detailId){
        return stockRepository.findByProductDetailsId(detailId)
                .map(Stock::getStockQuantity)
                .orElse(0);
    }

}
