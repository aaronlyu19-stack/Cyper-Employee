package cn.caijiajia.channelcore.dal.mybatis.model;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;
/**
 * @author xiayu
 */
@Getter
@Setter
@Table(name = "bus_bind_card")
public class BindCard {

    /**
     * 主键
     */
    @Id
    private Long id;

    private String serial;

    private String channel;

    private String cuid;

    private String uid;

    private String idNo;

    private String mobile;

    private String name;

    private String bankCardNo;

    private String cardId;

    private String cardUse;

    private String cardType;

    private String bankCode;

    private String bankName;

    private String bankAddress;

    private String signStatus;

    private String extInfo;

    private Date createdAt;

    private Date updatedAt;

    private String assetBank;

    private Integer signNum;

    private String busType;

    private String transSerial;

    private String verifySerial;

    private String verifyToken;

    private String thirdOrderNo;

    private String repaySerial;

    private String lendScene;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getCuid() {
        return cuid;
    }

    public void setCuid(String cuid) {
        this.cuid = cuid;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getIdNo() {
        return idNo;
    }

    public void setIdNo(String idNo) {
        this.idNo = idNo;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBankCardNo() {
        return bankCardNo;
    }

    public void setBankCardNo(String bankCardNo) {
        this.bankCardNo = bankCardNo;
    }

    public String getCardId() {
        return cardId;
    }

    public void setCardId(String cardId) {
        this.cardId = cardId;
    }

    public String getCardUse() {
        return cardUse;
    }

    public void setCardUse(String cardUse) {
        this.cardUse = cardUse;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getBankCode() {
        return bankCode;
    }

    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getBankAddress() {
        return bankAddress;
    }

    public void setBankAddress(String bankAddress) {
        this.bankAddress = bankAddress;
    }

    public String getSignStatus() {
        return signStatus;
    }

    public void setSignStatus(String signStatus) {
        this.signStatus = signStatus;
    }

    public String getExtInfo() {
        return extInfo;
    }

    public void setExtInfo(String extInfo) {
        this.extInfo = extInfo;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getAssetBank() {
        return assetBank;
    }

    public void setAssetBank(String assetBank) {
        this.assetBank = assetBank;
    }

    public Integer getSignNum() {
        return signNum;
    }

    public void setSignNum(Integer signNum) {
        this.signNum = signNum;
    }

    public String getBusType() {
        return busType;
    }

    public void setBusType(String busType) {
        this.busType = busType;
    }

    public String getTransSerial() {
        return transSerial;
    }

    public void setTransSerial(String transSerial) {
        this.transSerial = transSerial;
    }

    public String getVerifySerial() {
        return verifySerial;
    }

    public void setVerifySerial(String verifySerial) {
        this.verifySerial = verifySerial;
    }

    public String getVerifyToken() {
        return verifyToken;
    }

    public void setVerifyToken(String verifyToken) {
        this.verifyToken = verifyToken;
    }

    public String getThirdOrderNo() {
        return thirdOrderNo;
    }

    public void setThirdOrderNo(String thirdOrderNo) {
        this.thirdOrderNo = thirdOrderNo;
    }

    public String getRepaySerial() {
        return repaySerial;
    }

    public void setRepaySerial(String repaySerial) {
        this.repaySerial = repaySerial;
    }

    public String getLendScene() {
        return lendScene;
    }

    public void setLendScene(String lendScene) {
        this.lendScene = lendScene;
    }
}