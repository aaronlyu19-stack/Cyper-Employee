package cn.caijiajia.accountingoperation.common.req;

import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpFirstReasonType;
import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpSecondReasonType;
import cn.caijiajia.accountingoperation.common.constants.RefundType;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class RefundChargeUpSubmitReq {
    /*** 挂帐订单号银行流水 ***/
    private List<RefundVoucherReq> voucherReqs;
    /*** 提交人 ***/
    private String submitBy;
    /*** 类型 ***/
    @NotNull
    private RefundType refundType;
    /*** 一级原因 ***/
    @NotNull
    private RefundChargeUpFirstReasonType refundFirstReason;
    /*** 二级原因 ***/
    @NotNull
    private RefundChargeUpSecondReasonType refundSecondReason;
    /*** 原因详述 ***/
    @NotBlank
    private String refundReasonDetail;
    /*** 附件编号 ***/
    private List<String> attachmentNos;
    /*** 收款信息 ***/
    @NotNull
    @NotEmpty
    private List<RefundAccountReq> accountReqs;

    /**
     * 有责投诉
     */
    private String isComplaint;

    /**
     * 客诉经济补偿方案申请
     */
    private String compensationWorkOrderNo;

    public int calculateRefundAmount(){
        return accountReqs.stream().mapToInt(RefundAccountReq::getAmount).sum();
    }
}
