package cn.caijiajia.repayengine.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @description: 资方下线还款入参明细，SNBNAK新增
 * @author: wuqingwu
 * @create: 2022/04/13 11:59
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FundOfflinePayParams {

    @ApiModelProperty("还款账户名")
    private String repayAccountName;
    @ApiModelProperty("还款账号")
    private String repayAccount;
    @ApiModelProperty("用户申报金额")
    private String dockingSubmitAmt;
}
