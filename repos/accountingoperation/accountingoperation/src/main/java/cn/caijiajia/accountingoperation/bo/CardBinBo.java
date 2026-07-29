package cn.caijiajia.accountingoperation.bo;

import java.util.Date;

/**
 * Created by zhangrong on 16/12/13.
 */
public class CardBinBo {
    private String cardBin;
    private int length;
    private String cardName;
    private String cardType;
    private String bankName;    //银行名称
    private String unipayBankCode;
    private String fundttBankCode;
    private Date createdAt;
    private Date updateAt;
    private String baofuBankCode;

    private String superNetBankCode;
    private String superNetBankNo;
    private String superNetCardTypeValue;

    private String shortBankCode;
    private String bankPicUrl;
    private Integer deductLimit;

    public String getCardBin() {
        return cardBin;
    }

    public void setCardBin(String cardBin) {
        this.cardBin = cardBin;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public String getCardName() {
        return cardName;
    }

    public void setCardName(String cardName) {
        this.cardName = cardName;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getUnipayBankCode() {
        return unipayBankCode;
    }

    public void setUnipayBankCode(String unipayBankCode) {
        this.unipayBankCode = unipayBankCode;
    }

    public String getFundttBankCode() {
        return fundttBankCode;
    }

    public void setFundttBankCode(String fundttBankCode) {
        this.fundttBankCode = fundttBankCode;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdateAt() {
        return updateAt;
    }

    public void setUpdateAt(Date updateAt) {
        this.updateAt = updateAt;
    }

    public String getBaofuBankCode() {
        return baofuBankCode;
    }

    public void setBaofuBankCode(String baofuBankCode) {
        this.baofuBankCode = baofuBankCode;
    }

    public String getSuperNetBankCode() {
        return superNetBankCode;
    }

    public void setSuperNetBankCode(String superNetBankCode) {
        this.superNetBankCode = superNetBankCode;
    }

    public String getSuperNetBankNo() {
        return superNetBankNo;
    }

    public void setSuperNetBankNo(String superNetBankNo) {
        this.superNetBankNo = superNetBankNo;
    }

    public String getSuperNetCardTypeValue() {
        return superNetCardTypeValue;
    }

    public void setSuperNetCardTypeValue(String superNetCardTypeValue) {
        this.superNetCardTypeValue = superNetCardTypeValue;
    }

    public String getShortBankCode() {
        return shortBankCode;
    }

    public void setShortBankCode(String shortBankCode) {
        this.shortBankCode = shortBankCode;
    }

    public String getBankPicUrl() {
        return bankPicUrl;
    }

    public void setBankPicUrl(String bankPicUrl) {
        this.bankPicUrl = bankPicUrl;
    }

    public Integer getDeductLimit() {
        return deductLimit;
    }

    public void setDeductLimit(Integer deductLimit) {
        this.deductLimit = deductLimit;
    }
}
