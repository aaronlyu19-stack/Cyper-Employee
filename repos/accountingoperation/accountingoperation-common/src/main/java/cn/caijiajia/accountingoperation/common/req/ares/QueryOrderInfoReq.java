package cn.caijiajia.accountingoperation.common.req.ares;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 预约查询订单请求
 *
 * @author: wuqingwu
 * @create: 2025/09/19 14:04
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryOrderInfoReq {

    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("手机号")
    private String phoneNum;
    @ApiModelProperty("客户号")
    private String customerNo;
}
