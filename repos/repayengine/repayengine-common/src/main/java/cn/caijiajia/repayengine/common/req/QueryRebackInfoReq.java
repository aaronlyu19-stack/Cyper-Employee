package cn.caijiajia.repayengine.common.req;

import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.req.base.BaseArchiveQueryReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 还款返现记录查询请求，承载还款申请编号、订单号和返现状态等筛选条件。
 *
 * @author: wuqingwu
 * @create: 2024/03/04 11:01
 */
@EqualsAndHashCode(callSuper = true)
@Setter
@Getter
@Builder
@ApiModel(description = "还款返现记录查询请求定义")
@NoArgsConstructor
@AllArgsConstructor
public class QueryRebackInfoReq extends BaseArchiveQueryReq {

    @ApiModelProperty(value = "还款申请编号列表", required = true)
    private List<String> repayApplyNoList;

    @ApiModelProperty(value = "订单号")
    private String stageOrderNo;

    @ApiModelProperty(value = "清还款返现状态")
    private RefundStatus refundStatus;
}
