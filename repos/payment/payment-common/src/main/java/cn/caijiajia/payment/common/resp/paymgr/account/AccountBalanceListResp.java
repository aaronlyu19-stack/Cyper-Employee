package cn.caijiajia.payment.common.resp.paymgr.account;

import cn.caijiajia.payment.common.resp.paging.BasePagingResultResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 账户余额响应
 *
 * @author: wuqingwu
 * @create: 2025/08/11 20:10
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "账户列表查询响应")
public class AccountBalanceListResp extends BasePagingResultResp {

    @ApiModelProperty("账户余额列表")
    private List<AccountBalanceVo> records;

}
