package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * 账户余额对象
 *
 * @author: wuqingwu
 * @create: 2025/08/11 20:24
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "账户余额对象")
public class AccountBalanceVo {

    @ApiModelProperty("账户内部编号")
    private String accountId;

    @ApiModelProperty("渠道账户编号")
    private String channelAccountNo;

    @ApiModelProperty("账户金额")
    private Long accountBalance;

    @ApiModelProperty("账户可用金额")
    private Long availableBalance;

    @ApiModelProperty("账户冻结金额")
    private Long frozenBalance;

    @ApiModelProperty("账户在途金额")
    private Long onWayBalance;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

    @ApiModelProperty("更新人")
    private String updatedBy;

}
