package cn.caijiajia.accountingoperation.common.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author yuyizhao
 */
@Data
public class RefundAccountReq {
    /*** 收款人姓名 ***/
    @NotBlank
    private String payeeName;
    /*** 收款卡号 ***/
    @NotBlank
    private String payeeAccount;
    /*** 退款金额 ***/
    @NotNull
    private Integer amount;
    /*** 所属银行 ***/
    @NotBlank
    private String bank;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 复核结果
     */
    private Boolean checkResult;
    /**
     * 收款方账户性质
     */
    private String payeeAccountType;
    /**
     * 银行流水
     */
    private String bankSerial;
}
