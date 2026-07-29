package cn.caijiajia.hbloandeal.form;

import cn.caijiajia.loanproduct.common.constant.LendTagEnum;
import cn.caijiajia.loanproduct.common.constant.LendTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by zhangrong on 17/2/8.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrePayForm {

    private String thirdPayType;

    private String goodsOrderId;

    private String productId;

    private String uid;

    private String sessionId;

    private String clientIp;

    private Integer groupId;

    private LendTypeEnum lendType;

    /** 业务类型 **/
    private String businessType;

    /**
     * 借款流水id
     */
    private String orderId;

    /**
     * 还款分期计划流水id
     */
    private String stageOrderIdList;

    private Boolean isPackPay;

    private String parentTransLogId;

    private String loanLifeToken;

    /**标记是否为大额贷，businessType=CASH时，有效*/
    private boolean largeLoan;

    /**
     * 代偿信用卡还款金额
     */
    private Integer preferredAmount;

    /**
     * 代偿信用卡卡号
     */
    private String preferredCardId;

    /**
     * 信用卡还款方式的标志（目前仅有"还呗代偿"和"还呗无忧"的标志）
     */
    private LendTagEnum lendTagEnum;

    /**
     * 还呗代偿-借款流水号
     */
    private String preferredOrderId;

    public Boolean getPackPay() {
        return isPackPay;
    }

    public void setPackPay(Boolean packPay) {
        isPackPay = packPay;
    }

    public String getParentTransLogId() {
        return parentTransLogId;
    }

    public void setParentTransLogId(String parentTransLogId) {
        this.parentTransLogId = parentTransLogId;
    }

    public String getThirdPayType() {
        return thirdPayType;
    }

    public void setThirdPayType(String thirdPayType) {
        this.thirdPayType = thirdPayType;
    }

    public String getGoodsOrderId() {
        return goodsOrderId;
    }

    public void setGoodsOrderId(String goodsOrderId) {
        this.goodsOrderId = goodsOrderId;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getStageOrderIdList() {
        return stageOrderIdList;
    }

    public void setStageOrderIdList(String stageOrderIdList) {
        this.stageOrderIdList = stageOrderIdList;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public boolean getLargeLoan() {
        return largeLoan;
    }

    public void setLargeLoan(boolean largeLoan) {
        this.largeLoan = largeLoan;
    }
}
