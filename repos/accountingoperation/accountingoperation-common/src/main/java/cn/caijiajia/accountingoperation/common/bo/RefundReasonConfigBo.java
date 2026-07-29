package cn.caijiajia.accountingoperation.common.bo;

import lombok.Data;

import java.util.List;

/**
 * @author yuyizhao
 */
@Data
public class RefundReasonConfigBo {
    private List<CodeName> refundChargeUpReasons;
    private List<CodeName> refundCompensateReasons;
}
