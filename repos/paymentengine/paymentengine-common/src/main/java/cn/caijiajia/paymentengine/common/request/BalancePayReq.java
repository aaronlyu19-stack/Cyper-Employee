package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.constant.BalanceLogTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/12/16
 * Time:下午7:42
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class BalancePayReq {
    /*
     * 触发事件
     * */
    @ApiModelProperty(value = "触发事件/不能为空")
    private BalanceLogTypeEnum event;
    /*
     * 账户号
     * */
    @ApiModelProperty(value = "余额账号/不能为空")
    private String accountNo;
    /*
     * 账户类型
     * */
    @ApiModelProperty(value = "账户类型/不能为空")
    private AccountTypeEnum balanceType;
}
