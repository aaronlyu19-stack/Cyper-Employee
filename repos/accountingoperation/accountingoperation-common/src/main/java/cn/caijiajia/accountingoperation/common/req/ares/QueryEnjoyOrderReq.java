package cn.caijiajia.accountingoperation.common.req.ares;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 贷后查询还享花订单
 *
 * @author: wuqingwu
 * @create: 2025/09/19 14:40
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryEnjoyOrderReq {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("手机号")
    private String phoneNum;

    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("交易类型,STMT-账单")
    private String tradeType;
}
