package cn.caijiajia.fundcore.bo.guarantor;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 担保方授信申请请求 BO
 */
@Getter
@Setter
public class GuarantorCreditApplyReqBo {

    /** 长银授信流水号 */
    private String applCde;

    /** 长银订单流水号 */
    private String applySeq;

    /** 外部授信流水号 */
    private String outApplSeq;

    /** 贷款品种 */
    private String loanType;

    /** 同步标识 0:异步 1:同步 */
    private String syncFlag;

    /** 建议担保金额 */
    private BigDecimal adviceGuarAmt;

    /** 担保费率 */
    private BigDecimal guarRate;

    /** 客户身份证号 */
    private String idNo;

    /** 姓名 */
    private String custName;

    /** 长银客户编号 */
    private String custId;

    /** 客户手机号 */
    private String mobile;

    /** 设备信息 */
    private Map<String, Object> deviceInfo;

    /** 联系人信息 */
    private List<Map<String, Object>> relationList;
}
