package cn.caijiajia.fundcore.bo.guarantor;

import lombok.Getter;
import lombok.Setter;

/**
 * 担保方授信查询请求 BO
 */
@Getter
@Setter
public class GuarantorCreditQueryReqBo {

    /** 长银授信流水号 */
    private String applCde;

    /** 长银订单流水号 */
    private String applySeq;

    /** 担保授信流水号 */
    private String guarApplSeq;
}
