package cn.caijiajia.accountingoperation.common.resp.manualdeduction.suning;

import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 苏宁银行线下还款提交请求
 * </pre>
 * Created by maxinyu on 2022-03-25.
 */
@Data
public class SuningSubmitReq {

    /** 订单号 */
    @NotBlank(message = "订单号不能为空,请填写所有字段后重新提交!")
    private String orderNo;
    /** 转账姓名 */
    @NotBlank(message = "转账姓名不能为空,请填写所有字段后重新提交!")
    private String transferName;
    /** 转账卡号 */
    @NotBlank(message = "转账卡号不能为空,请填写所有字段后重新提交!")
    private String transferCardNo;
    /** 转账金额 */

    @NotNull(message = "扣款金额不能为空,请填写所有字段后重新提交!")
    @Range(min = 0,max = 100000000000L)
    private Double transferAmount;
    /** 结清方式 */
    @NotBlank(message = "结清方式不能为空,请填写所有字段后重新提交!")
    private String settleType;
    /** 操作人 */
    @NotBlank(message = "操作人不能为空,请填写所有字段后重新提交!")
    private String operator;

}
