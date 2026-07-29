package cn.caijiajia.customercenter.migration.bo.card;

import cn.caijiajia.card.common.constant.CardType;

import java.util.Date;

/**
 * @author 黄昊
 * @date 2024/8/30 2:15 PM
 */
public class CardBinBo {


    private String cardBin;
    private Integer length;
    private String cardName;
    private CardType cardType;
    private String bankName;
    private String unipayBankCode;
    private String fundttBankCode;
    private String baofuBankCode;
    private String supernetBankCode;
    private String supernetBankNo;
    private String source;
    private Integer valid;
    private Date createdAt;
    private Date updatedAt;

    /**
     * @return the bankName
     */
    public String getBankName() {
        return bankName;
    }

    /**
     * @param bankName the bankName to set
     */
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    /**
     * @return the cardBin
     */
    public String getCardBin() {
        return cardBin;
    }

    /**
     * @param cardBin the cardBin to set
     */
    public void setCardBin(String cardBin) {
        this.cardBin = cardBin;
    }

    /**
     * @return the length
     */
    public Integer getLength() {
        return length;
    }

    /**
     * @param length the length to set
     */
    public void setLength(Integer length) {
        this.length = length;
    }

    /**
     * @return the cardName
     */
    public String getCardName() {
        return cardName;
    }

    /**
     * @param cardName the cardName to set
     */
    public void setCardName(String cardName) {
        this.cardName = cardName;
    }

    /**
     * @return the cardType
     */
    public CardType getCardType() {
        return cardType;
    }

    /**
     * @param cardType the cardType to set
     */
    public void setCardType(CardType cardType) {
        this.cardType = cardType;
    }

    /**
     * @return the unipayBankCode
     */
    public String getUnipayBankCode() {
        return unipayBankCode;
    }

    /**
     * @param unipayBankCode the unipayBankCode to set
     */
    public void setUnipayBankCode(String unipayBankCode) {
        this.unipayBankCode = unipayBankCode;
    }

    /**
     * @return the fundttBankCode
     */
    public String getFundttBankCode() {
        return fundttBankCode;
    }

    /**
     * @param fundttBankCode the fundttBankCode to set
     */
    public void setFundttBankCode(String fundttBankCode) {
        this.fundttBankCode = fundttBankCode;
    }

    /**
     * @return the baofuBankCode
     */
    public String getBaofuBankCode() {
        return baofuBankCode;
    }

    /**
     * @param baofuBankCode the baofuBankCode to set
     */
    public void setBaofuBankCode(String baofuBankCode) {
        this.baofuBankCode = baofuBankCode;
    }

    /**
     * @return the supernetBankCode
     */
    public String getSupernetBankCode() {
        return supernetBankCode;
    }

    /**
     * @param supernetBankCode the supernetBankCode to set
     */
    public void setSupernetBankCode(String supernetBankCode) {
        this.supernetBankCode = supernetBankCode;
    }

    /**
     * @return the supernetBankNo
     */
    public String getSupernetBankNo() {
        return supernetBankNo;
    }

    /**
     * @param supernetBankNo the supernetBankNo to set
     */
    public void setSupernetBankNo(String supernetBankNo) {
        this.supernetBankNo = supernetBankNo;
    }

    /**
     * @return the createdAt
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * @param createdAt the createdAt to set
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * @return the updatedAt
     */
    public Date getUpdatedAt() {
        return updatedAt;
    }

    /**
     * @param updatedAt the updatedAt to set
     */
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Integer getValid() {
        return valid;
    }

    public void setValid(Integer valid) {
        this.valid = valid;
    }
}
