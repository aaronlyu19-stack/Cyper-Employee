package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 账户交易对象
 *
 * @author: wuqingwu
 * @create: 2025/08/22 11:12
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "账户交易对象")
public class AccountTransVo {

    @ApiModelProperty("账户名称")
    private String accountName;

    @ApiModelProperty("交易时间")
    private String transTime;

    @ApiModelProperty("内部流水号")
    private String innerSerial;

    @ApiModelProperty("交易流水号")
    private String transSerial;

    @ApiModelProperty("账户交易类型")
    private String transType;

    @ApiModelProperty("对方账户名称")
    private String otherAccountName;

    @ApiModelProperty("交易摘要名称")
    private String transSummary;

    @ApiModelProperty("交易金额")
    private Long transAmount;

    @ApiModelProperty("交易状态")
    private String transStatus;

    @ApiModelProperty("账户余额")
    private Long accountBalance;
}
