package org.example.sansamstock.global.exception;


public enum ErrorCode {
    NOT_ENOUGH_STOCK("주문하신 상품 중 품절된 상품이 포함되었습니다."),
    PRODUCT_NOT_FOUND("상품을 찾을 수 없습니다."),
    ORDER_ALREADY_FINISHED("이미 처리된 주문입니다."),
    INTERNAL_SERVER_ERROR("내부 서버 오류입니다."),
    NO_ITEM("구매하려는 상품의 재고가 없습니다."),
    ZERO_STOCK("재고가 0입니다."),
    CANNOT_FIND_FILE_IMAGE("이미지를 찾을 수 없습니다."),
    ORDER_NOT_CANCELABLE("취소하지 못하는 주문입니다."),
    OUTBOX_PAYLOAD_PARSE_ERROR("메시지큐 파싱 에러");

    private final String message;

    ErrorCode(String message){
        this.message=message;
    }

    public String getMessage(){
        return message;
    }
}
