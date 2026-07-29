package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.req.paging.BasePagingReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 查询账户余额列表
 *
 * @author: wuqingwu
 * @create: 2025/08/11 20:08
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "查询账户余额列表请求")
public class QueryAccountBalanceListReq extends BasePagingReq {

    /**
     * 账户编号
     */
    @ApiModelProperty("账户编号")
    private String accountId;
}
