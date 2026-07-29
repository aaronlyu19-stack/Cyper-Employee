package cn.sunline.cls.base.service.api.bankgateway;

import java.util.Date;
import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/6/28.
 */
public class BankStagePlanBo {

    private Integer id;
    private String stageOrderNo;
    private String stagePlanNo;
    private Integer stageNo;
    private Integer totalStage;
    private Date repayDate;
    private Integer principal;
    private Integer interest;
    private Integer totalAmount;
    private String hbStatus;
    private Integer repayStatusEnum;
    private Integer damageFee;
    private Integer realRepayAmount;
    private Date realRepayDate;
    private Integer exceedDays;
    private Date createdAt;
    private List<BankStagePlanBo.BalanceItem> components;
    private List<BankStagePlanBo.BalanceItem> oweComponents;
    private List<BankStagePlanBo.BalanceItem> realComponents;
    private Boolean isClaim;
    private Date claimDate;
    private String fundStatus;
    private Date fundRepayTime;
    private String fundPreStatus;
    public Integer shdPayPenalty;
    public Integer realPayPenalty;
    public Integer shdPayProcedureFee;
    public Integer realPayProcedureFee;
    public String repayDateChangeLog;

    public static class BalanceItem {
        private String type;
        private Integer amount;

        public String getType() {
            return this.type;
        }

        public Integer getAmount() {
            return this.amount;
        }

        public void setType(String type) {
            this.type = type;
        }

        public void setAmount(Integer amount) {
            this.amount = amount;
        }

    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getStageOrderNo() {
        return stageOrderNo;
    }

    public void setStageOrderNo(String stageOrderNo) {
        this.stageOrderNo = stageOrderNo;
    }

    public String getStagePlanNo() {
        return stagePlanNo;
    }

    public void setStagePlanNo(String stagePlanNo) {
        this.stagePlanNo = stagePlanNo;
    }

    public Integer getStageNo() {
        return stageNo;
    }

    public void setStageNo(Integer stageNo) {
        this.stageNo = stageNo;
    }

    public Integer getTotalStage() {
        return totalStage;
    }

    public void setTotalStage(Integer totalStage) {
        this.totalStage = totalStage;
    }

    public Date getRepayDate() {
        return repayDate;
    }

    public void setRepayDate(Date repayDate) {
        this.repayDate = repayDate;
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

    public Integer getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getHbStatus() {
        return hbStatus;
    }

    public void setHbStatus(String hbStatus) {
        this.hbStatus = hbStatus;
    }

    public Integer getRepayStatusEnum() {
        return repayStatusEnum;
    }

    public void setRepayStatusEnum(Integer repayStatusEnum) {
        this.repayStatusEnum = repayStatusEnum;
    }

    public Integer getDamageFee() {
        return damageFee;
    }

    public void setDamageFee(Integer damageFee) {
        this.damageFee = damageFee;
    }

    public Integer getRealRepayAmount() {
        return realRepayAmount;
    }

    public void setRealRepayAmount(Integer realRepayAmount) {
        this.realRepayAmount = realRepayAmount;
    }

    public Date getRealRepayDate() {
        return realRepayDate;
    }

    public void setRealRepayDate(Date realRepayDate) {
        this.realRepayDate = realRepayDate;
    }

    public Integer getExceedDays() {
        return exceedDays;
    }

    public void setExceedDays(Integer exceedDays) {
        this.exceedDays = exceedDays;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public List<BalanceItem> getComponents() {
        return components;
    }

    public void setComponents(List<BalanceItem> components) {
        this.components = components;
    }

    public List<BalanceItem> getOweComponents() {
        return oweComponents;
    }

    public void setOweComponents(List<BalanceItem> oweComponents) {
        this.oweComponents = oweComponents;
    }

    public List<BalanceItem> getRealComponents() {
        return realComponents;
    }

    public void setRealComponents(List<BalanceItem> realComponents) {
        this.realComponents = realComponents;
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

    public String getFundStatus() {
        return fundStatus;
    }

    public void setFundStatus(String fundStatus) {
        this.fundStatus = fundStatus;
    }

    public Date getFundRepayTime() {
        return fundRepayTime;
    }

    public void setFundRepayTime(Date fundRepayTime) {
        this.fundRepayTime = fundRepayTime;
    }

    public String getFundPreStatus() {
        return fundPreStatus;
    }

    public void setFundPreStatus(String fundPreStatus) {
        this.fundPreStatus = fundPreStatus;
    }

    public Integer getShdPayPenalty() {
        return shdPayPenalty;
    }

    public void setShdPayPenalty(Integer shdPayPenalty) {
        this.shdPayPenalty = shdPayPenalty;
    }

    public Integer getRealPayPenalty() {
        return realPayPenalty;
    }

    public void setRealPayPenalty(Integer realPayPenalty) {
        this.realPayPenalty = realPayPenalty;
    }

    public Integer getShdPayProcedureFee() {
        return shdPayProcedureFee;
    }

    public void setShdPayProcedureFee(Integer shdPayProcedureFee) {
        this.shdPayProcedureFee = shdPayProcedureFee;
    }

    public Integer getRealPayProcedureFee() {
        return realPayProcedureFee;
    }

    public void setRealPayProcedureFee(Integer realPayProcedureFee) {
        this.realPayProcedureFee = realPayProcedureFee;
    }

    public String getRepayDateChangeLog() {
        return repayDateChangeLog;
    }

    public void setRepayDateChangeLog(String repayDateChangeLog) {
        this.repayDateChangeLog = repayDateChangeLog;
    }
}
