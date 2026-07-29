package cn.sunline.cls.base.service.api.bankgateway;

import java.util.Date;
import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/6/28.
 */
public class BankStageOrderBo {

    private String orderNo;
    private String loanReceiptNo;
    private String accountNo;
    private String uid;
    private String businessType;
    private Integer amount;
    private String bank;
    private String bankCore;
    private String lendCardNo;
    private String bankStatus;
    private Integer earlySettleFee;
    private Integer poundageAmount;
    private Integer realRepayAmount;
    private Integer principal;
    private Integer interest;
    private String hbStatus;
    private Integer totalStage;
    private Date createdAt;
    private String assetId;
    private String bizSerial;
    private String orderStatus;
    private Date orderLendDate;
    private Boolean isClaim;
    private Date claimDate;
    private List<BankStagePlanBo> stagePlans;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getLoanReceiptNo() {
        return loanReceiptNo;
    }

    public void setLoanReceiptNo(String loanReceiptNo) {
        this.loanReceiptNo = loanReceiptNo;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public String getBank() {
        return bank;
    }

    public void setBank(String bank) {
        this.bank = bank;
    }

    public String getBankCore() {
        return bankCore;
    }

    public void setBankCore(String bankCore) {
        this.bankCore = bankCore;
    }

    public String getLendCardNo() {
        return lendCardNo;
    }

    public void setLendCardNo(String lendCardNo) {
        this.lendCardNo = lendCardNo;
    }

    public String getBankStatus() {
        return bankStatus;
    }

    public void setBankStatus(String bankStatus) {
        this.bankStatus = bankStatus;
    }

    public Integer getEarlySettleFee() {
        return earlySettleFee;
    }

    public void setEarlySettleFee(Integer earlySettleFee) {
        this.earlySettleFee = earlySettleFee;
    }

    public Integer getPoundageAmount() {
        return poundageAmount;
    }

    public void setPoundageAmount(Integer poundageAmount) {
        this.poundageAmount = poundageAmount;
    }

    public Integer getRealRepayAmount() {
        return realRepayAmount;
    }

    public void setRealRepayAmount(Integer realRepayAmount) {
        this.realRepayAmount = realRepayAmount;
    }

    public Integer getPrincipal() {
        return principal;
    }

    public void setPrincipal(Integer principal) {
        this.principal = principal;
    }

    public Integer getInterest() {
        return interest;
    }

    public void setInterest(Integer interest) {
        this.interest = interest;
    }

    public String getHbStatus() {
        return hbStatus;
    }

    public void setHbStatus(String hbStatus) {
        this.hbStatus = hbStatus;
    }

    public Integer getTotalStage() {
        return totalStage;
    }

    public void setTotalStage(Integer totalStage) {
        this.totalStage = totalStage;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getAssetId() {
        return assetId;
    }

    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }

    public String getBizSerial() {
        return bizSerial;
    }

    public void setBizSerial(String bizSerial) {
        this.bizSerial = bizSerial;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Date getOrderLendDate() {
        return orderLendDate;
    }

    public void setOrderLendDate(Date orderLendDate) {
        this.orderLendDate = orderLendDate;
    }

    public Boolean getClaim() {
        return isClaim;
    }

    public void setClaim(Boolean claim) {
        isClaim = claim;
    }

    public Date getClaimDate() {
        return claimDate;
    }

    public void setClaimDate(Date claimDate) {
        this.claimDate = claimDate;
    }

    public List<BankStagePlanBo> getStagePlans() {
        return stagePlans;
    }

    public void setStagePlans(List<BankStagePlanBo> stagePlans) {
        this.stagePlans = stagePlans;
    }
}
