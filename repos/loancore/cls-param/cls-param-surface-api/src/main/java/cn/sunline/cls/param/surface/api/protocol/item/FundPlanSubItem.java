/** 
 * Project Name:cls-param-api <br/>
 * File Name:FundPlanConfig.java <br/>
 * Package Name:cn.sunline.cls.param.def <br/> 
 * Date:2017年6月14日上午11:22:20 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.param.surface.api.protocol.item;

import cn.sunline.common.enums.Indicator;
import org.hibernate.validator.constraints.NotEmpty;

import java.io.Serializable;

/** 
 * <p>资金计划配置定义</p>
 * @version 1.0 2017年6月14日 Zcoup 修改内容:初版
 */

public class FundPlanSubItem implements Serializable {

    private static final long serialVersionUID = -597953940856347911L;
    
    /**
     * 资金计划代码
     */
    @NotEmpty
    private String fundPartnerCd;
    
    //*********************资金方准入设置*********************
    
    /**
     * 合作状态（是否启用）
     */
    private Indicator coopStatus;
    /**
     * 优先级
     */
    private Integer priority;
    /**
     * 单笔金额上限
     */
    private String singleMaxAmt;
    /**
     * 单笔金额下限
     */
    private String singleMinAmt;
    /**
     * 单日金额上限
     */
    private String dayMaxAmt;
    /**
     * 年化利率上限
     */
    private String maxYearRate;
    /**
     * 年化利率下限
     */
    private String minYearRate;
    /**
     * 标签 人群(学生,白领...) 行业(医疗,农业...) 地区(北京,天津...)
     * 
     * key - tagType - 数据字典类型 value - tagTypeVal - 数据字典值
     */
    private String tag;
    
    //*********************资金方定价设置*********************
    /**
     * 资金方利率
     */
    @NotEmpty
    private String fundPartnerInterestRate;
    /**
     * 提前还款手续费分成比例
     */
    @NotEmpty
    private String advRepayFeeSharingRatio;
    /**
     * 保证金比例
     */
    private String marginRatio;
    /**
     * 结算方式
     */
    private String settlementMethod;
    
    /**
     * 每月结算日
     */
    private Integer monthSettleDay;
    
    /**
     * 结算截止日
     */
    private Integer endSettleDay;

    public String getFundPartnerCd() {
        return fundPartnerCd;
    }
    
    public void setFundPartnerCd(String fundPartnerCd) {
        this.fundPartnerCd = fundPartnerCd;
    }
    
    public Indicator getCoopStatus() {
        return coopStatus;
    }
    
    public void setCoopStatus(Indicator coopStatus) {
        this.coopStatus = coopStatus;
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
    }
    
    public String getSingleMaxAmt() {
        return singleMaxAmt;
    }
    
    public void setSingleMaxAmt(String singleMaxAmt) {
        this.singleMaxAmt = singleMaxAmt;
    }
    
    public String getSingleMinAmt() {
        return singleMinAmt;
    }
    
    public void setSingleMinAmt(String singleMinAmt) {
        this.singleMinAmt = singleMinAmt;
    }
    
    public String getDayMaxAmt() {
        return dayMaxAmt;
    }
    
    public void setDayMaxAmt(String dayMaxAmt) {
        this.dayMaxAmt = dayMaxAmt;
    }
    
    public String getMaxYearRate() {
        return maxYearRate;
    }
    
    public void setMaxYearRate(String maxYearRate) {
        this.maxYearRate = maxYearRate;
    }
    
    public String getMinYearRate() {
        return minYearRate;
    }
    
    public void setMinYearRate(String minYearRate) {
        this.minYearRate = minYearRate;
    }
    
    public String getTag() {
        return tag;
    }
    
    public void setTag(String tag) {
        this.tag = tag;
    }
    
    public String getFundPartnerInterestRate() {
        return fundPartnerInterestRate;
    }
    
    public void setFundPartnerInterestRate(String fundPartnerInterestRate) {
        this.fundPartnerInterestRate = fundPartnerInterestRate;
    }
    
    public String getAdvRepayFeeSharingRatio() {
        return advRepayFeeSharingRatio;
    }
    
    public void setAdvRepayFeeSharingRatio(String advRepayFeeSharingRatio) {
        this.advRepayFeeSharingRatio = advRepayFeeSharingRatio;
    }
    
    public String getMarginRatio() {
        return marginRatio;
    }
    
    public void setMarginRatio(String marginRatio) {
        this.marginRatio = marginRatio;
    }
    
    public String getSettlementMethod() {
        return settlementMethod;
    }
    
    public void setSettlementMethod(String settlementMethod) {
        this.settlementMethod = settlementMethod;
    }
    
    public Integer getMonthSettleDay() {
        return monthSettleDay;
    }
    
    public void setMonthSettleDay(Integer monthSettleDay) {
        this.monthSettleDay = monthSettleDay;
    }
    
    public Integer getEndSettleDay() {
        return endSettleDay;
    }
    
    public void setEndSettleDay(Integer endSettleDay) {
        this.endSettleDay = endSettleDay;
    }
    
}
