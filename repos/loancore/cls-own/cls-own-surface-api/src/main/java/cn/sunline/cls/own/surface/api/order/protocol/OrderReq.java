package cn.sunline.cls.own.surface.api.order.protocol;

import java.io.Serializable;

public class OrderReq implements Serializable {

    /** 
     * 
     */
    private static final long serialVersionUID = 1L;

    private String orderId;

    private String cardNo;

    private String orderType;

    private String dealTime;

    private String instrType;

    private String orderStatus;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public String getDealTime() {
        return dealTime;
    }

    public void setDealTime(String dealTime) {
        this.dealTime = dealTime;
    }

    public String getInstrType() {
        return instrType;
    }

    public void setInstrType(String instrType) {
        this.instrType = instrType;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public OrderReq() {
        super();
    }

    @Override
    public String toString() {
        return "ClsLoanOrderQueryParam [orderId=" + orderId + ", cardNo=" + cardNo + ", orderType=" + orderType
                + ", dealTime=" + dealTime + ", instrType=" + instrType + ", orderStatus=" + orderStatus + "]";
    }

}
