package cn.caijiajia.fundcore.bo.guarantor;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 担保方放款申请请求 BO
 */
@Getter
@Setter
public class GuarantorLoanApplyReqBo {

    /** 长银放款流水号 */
    private String loanCde;

    /** 资产放款流水号 */
    private String outLoanSeq;

    /** 长银授信流水号 */
    private String applCde;

    /** 长银订单流水号 */
    private String applySeq;

    /** 担保授信流水号（授信申请返回的） */
    private String guarApplSeq;

    /** 同步标识 0:异步 1:同步 */
    private String syncFlag;

    /** 客户姓名 */
    private String custName;

    /** 客户身份证号 */
    private String idNo;

    /** 申请金额 */
    private BigDecimal loanAmt;

    /** 贷款用途 */
    private String loanPurpose;

    /** 贷款期数 */
    private String termNum;

    /** 还款方式 */
    private String mtdCde;

    /** 账号信息 */
    private List<Map<String, Object>> accInfoList;

    /** 设备信息 */
    private Map<String, Object> deviceInfo;

    /** 联系人信息 */
    private List<Map<String, Object>> relationList;
}
