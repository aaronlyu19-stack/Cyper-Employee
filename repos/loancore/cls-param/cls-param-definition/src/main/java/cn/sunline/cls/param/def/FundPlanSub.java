/** 
 * Project Name:cls-param-api <br/>
 * File Name:FundPlanConfig.java <br/>
 * Package Name:cn.sunline.cls.param.def <br/> 
 * Date:2017年6月14日上午11:22:20 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.param.def;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/** 
 * <p>资金计划配置定义</p>
 * @version 1.0 2017年6月14日 Zcoup 修改内容:初版
 */

public class FundPlanSub implements Serializable {

    private static final long serialVersionUID = -597953940856347911L;
    
    /**
     * 资金计划代码
     */
    @NotBlank
    @PropertyInfo(name = "资金计划代码", length = 20)
    public String fundPartnerCd;
    
    //*********************资金方准入设置*********************
    
    /**
     * 合作状态（是否启用）
     */
    @PropertyInfo(name = "合作状态", length = 20)
    public Indicator coopStatus;
    
    /**
     * 优先级
     */
    @PropertyInfo(name = "优先级", length = 3)
    public Integer priority;

    /**
     * 单笔金额上限
     */
    @PropertyInfo(name = "单笔金额上限", length = 15, precision = 2)
    public BigDecimal singleMaxAmt;

    /**
     * 单笔金额下限
     */
    @PropertyInfo(name = "单笔金额下限", length = 15, precision = 2)
    public BigDecimal singleMinAmt;

    /**
     * 单日金额上限
     */
    @PropertyInfo(name = "单日金额上限", length = 15, precision = 2)
    public BigDecimal dayMaxAmt;

    /**
     * 年化利率上限
     */
    @PropertyInfo(name = "年化利率上限", length = 16, precision = 8)
    public BigDecimal maxYearRate;

    /**
     * 年化利率下限
     */
    @PropertyInfo(name = "年化利率下限", length = 16, precision = 8)
    public BigDecimal minYearRate;

    /**
     * 标签 人群(学生,白领...) 行业(医疗,农业...) 地区(北京,天津...)
     * 
     * key - tagType - 数据字典类型 value - tagTypeVal - 数据字典值
     */
    public Map<String, List<String>> tag;
    
    //*********************资金方定价设置*********************
    /**
     * 资金方利率
     */
    @NotNull
    @PropertyInfo(name = "资金方利率", length = 5, precision = 2)
    public BigDecimal fundPartnerInterestRate;
    
    /**
     * 提前还款手续费分成比例
     */
    @NotNull
    @PropertyInfo(name = "提前还款手续费分成比例", length = 5, precision = 2)
    public BigDecimal advRepayFeeSharingRatio;
    
    /**
     * 保证金比例
     */
    @PropertyInfo(name = "保证金比例", length = 5, precision = 2)
    public BigDecimal marginRatio;
    
    /**
     * 结算方式
     */
    @PropertyInfo(name = "结算方式", length = 20)
    public String settlementMethod;
     
     /**
      * 每月结算日
      */
     @PropertyInfo(name = "每月结算日", length = 20)
     public Integer monthSettleDay;
     
     /**
      * 结算截止日
      */
     @PropertyInfo(name = "结算截止日", length = 20)
     public Integer endSettleDay;
    
}
