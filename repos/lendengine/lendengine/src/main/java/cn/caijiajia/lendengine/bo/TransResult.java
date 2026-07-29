/**
 *
 */
package cn.caijiajia.lendengine.bo;


import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author roderickwang
 */
@Data
public class TransResult {

    private Integer code;

    private String message;

    private TransResultStatus result;

    private String transSerial;

    //恒丰专用借据号
    private String thirdInfo;

    private String merchSerial;

    private String transResultCode;

    private Integer successAmount;

    private Boolean useSuccessAmount;

    private String channel;

    private String lendFailReason;

    /**
     * 原始资方原因，不可后期加工
     */
    private String rawReason;

    private String bindCardNo;

    /**
     * 海尔消金
     */
    private BankStageOrderBo bankStageOrderBo;

    /**
     * 放款成功日期
     */
    private Date bizDate;


    private String bank;

    /**
     * 每期应还金额
     */
    private Integer eachPeriodPayable;

    /**
     * 客服电话
     */
    private String serviceCall;

    /**
     * 年利率
     */
    private BigDecimal interestRate;

    /**
     * 出资银行,多个逗号分割
     */
    private String coopName;

    /**
     * 担保费率
     */
    private BigDecimal insuFeeRate;

    /**
     * 担保方
     */
    private String insuName;


    /**
     * 资方利率，取tradeSatus接口返回
     */
    private BigDecimal fundInterestRate;

    /**
     * 是否浮动利率 取tradeSatus接口返回
     */
    private Boolean isVariableInterestRate;


}
