package cn.caijiajia.payment.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


/**
 * 同方退款请求参数
 *
 * @author yude
 * @date 2025-12-18
 */
@Data
public class RefundReq {


    /**
     * 用户id
     */
    @NotBlank(message = "uid不能为空")
    private String uid;

    /**
     * 用户名
     */
    private String name;


    /**
     * 正向交易流水号
     */
    @NotBlank(message = "originBizSerial不能为空")
    private String originBizSerial;

    /**
     * 业务流水号
     */
    @NotBlank(message = "bizSerial不能为空")
    private String bizSerial;

    /**
     * 金额
     */
    @NotNull(message = "amount 不能为空")
    private Long amount;

    /**
     * 退款卡号（收款方银行卡号）
     */
    private String cardNo;

    /**
     * 业务码
     */
    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    /**
     * 交易来源
     */
    private String transactionChannelSource;

    /**
     * 备注
     */
    private String remark;

}
