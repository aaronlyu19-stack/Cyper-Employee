package cn.caijiajia.payment.bo;

import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;

import java.math.BigInteger;
import java.util.Date;

/**
 * Created by zhangrong on 16/12/13.
 */
public class CardBo extends CardBinBo {
    /**
     * 银行卡ID
     */
    private String cardId;
    /**
     * 银行卡类型
     */
    private String cardType;
    /**
     * 银行卡号
     */
    private String cardNo;
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 绑定状态
     */
    private String bindStatus;
    /**
     * 功能
     */
    private String functions;
    /**
     * 银行卡BIN
     */
    private String cardBin;
    /**
     * 信用卡额度
     */
    private BigInteger creditcardLimit;
    /**
     * 信用卡到期日
     */
    private String creditcardDueDate;
    /**
     * 银行卡图片
     */
    private String cardPic;
    /**
     * 来源APP名称
     */
    private String fromAppName;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 是否默认
     */
    private boolean isDefault;


    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean aDefault) {
        isDefault = aDefault;
    }

    public String getCardId() {
        return cardId;
    }

    public void setCardId(String cardId) {
        this.cardId = cardId;
    }

    @Override
    public String getCardType() {
        return cardType;
    }

    @Override
    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getBindStatus() {
        return bindStatus;
    }

    public void setBindStatus(String bindStatus) {
        this.bindStatus = bindStatus;
    }

    public String getFunctions() {
        return functions;
    }

    public void setFunctions(String functions) {
        this.functions = functions;
    }

    @Override
    public String getCardBin() {
        return cardBin;
    }

    @Override
    public void setCardBin(String cardBin) {
        this.cardBin = cardBin;
    }

    public BigInteger getCreditcardLimit() {
        return creditcardLimit;
    }

    public void setCreditcardLimit(BigInteger creditcardLimit) {
        this.creditcardLimit = creditcardLimit;
    }

    public String getCreditcardDueDate() {
        return creditcardDueDate;
    }

    public void setCreditcardDueDate(String creditcardDueDate) {
        this.creditcardDueDate = creditcardDueDate;
    }

    public String getCardPic() {
        return cardPic;
    }

    public void setCardPic(String cardPic) {
        this.cardPic = cardPic;
    }

    public String getFromAppName() {
        return fromAppName;
    }

    public void setFromAppName(String fromAppName) {
        this.fromAppName = fromAppName;
    }

    @Override
    public Date getCreatedAt() {
        return createdAt;
    }

    @Override
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
