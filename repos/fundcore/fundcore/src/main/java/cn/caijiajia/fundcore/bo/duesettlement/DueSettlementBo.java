package cn.caijiajia.fundcore.bo.duesettlement;

import java.util.Date;

/**
 * @author zengxiaojie
 */
public class DueSettlementBo {

    /**
     * 资方
     */
    private String bank;

    /**
     * 代偿、回购触发天数
     */
    private Integer triggerDays;

    /**
     * 推送截止时间
     */
    private String pushNotifyEndTime;

    /**
     * 应还款日开始时间，根据触发天数反推计算
     */
    private Date startRepayDate;

    /**
     * 分期计划创建日期 小于 传入的值
     */
    private Date stagePlanCreatAtLessThan;

    /**
     * 分期计划创建日期 大于 传入的值
     */
    private Date stagePlanCreatAtGreaterThan;

    /**
     * 应还款日结束时间，根据触发天数反推计算
     */
    private Date endRepayDate;

    /**
     * 执行日期，默认当前日
     */
    private Date execDate;


    private String stageOrderNo;

    private Integer stageNo;

    public String getBank() {
        return bank;
    }

    public void setBank(String bank) {
        this.bank = bank;
    }


    public Integer getTriggerDays() {
        return triggerDays;
    }

    public void setTriggerDays(Integer triggerDays) {
        this.triggerDays = triggerDays;
    }

    public String getPushNotifyEndTime() {
        return pushNotifyEndTime;
    }

    public void setPushNotifyEndTime(String pushNotifyEndTime) {
        this.pushNotifyEndTime = pushNotifyEndTime;
    }

    public Date getStartRepayDate() {
        return startRepayDate;
    }

    public void setStartRepayDate(Date startRepayDate) {
        this.startRepayDate = startRepayDate;
    }

    public Date getEndRepayDate() {
        return endRepayDate;
    }

    public void setEndRepayDate(Date endRepayDate) {
        this.endRepayDate = endRepayDate;
    }

    public String getStageOrderNo() {
        return stageOrderNo;
    }

    public void setStageOrderNo(String stageOrderNo) {
        this.stageOrderNo = stageOrderNo;
    }

    public Integer getStageNo() {
        return stageNo;
    }

    public void setStageNo(Integer stageNo) {
        this.stageNo = stageNo;
    }

    public Date getStagePlanCreatAtLessThan() {
        return stagePlanCreatAtLessThan;
    }

    public void setStagePlanCreatAtLessThan(Date stagePlanCreatAtLessThan) {
        this.stagePlanCreatAtLessThan = stagePlanCreatAtLessThan;
    }

    public Date getStagePlanCreatAtGreaterThan() {
        return stagePlanCreatAtGreaterThan;
    }

    public void setStagePlanCreatAtGreaterThan(Date stagePlanCreatAtGreaterThan) {
        this.stagePlanCreatAtGreaterThan = stagePlanCreatAtGreaterThan;
    }

    public Date getExecDate() {
        return execDate;
    }

    public void setExecDate(Date execDate) {
        this.execDate = execDate;
    }
}
