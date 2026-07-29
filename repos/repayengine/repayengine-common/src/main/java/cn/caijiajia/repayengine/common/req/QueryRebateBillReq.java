package cn.caijiajia.repayengine.common.req;

import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.enums.RefundType;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.common.req.base.BaseArchiveQueryReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 优惠还款返现记录查询请求，承载用户、订单、还款申请、返现单号和返现状态等筛选条件。
 *
 * @author: wuqingwu
 * @create: 2024/03/01 17:32
 */
@EqualsAndHashCode(callSuper = true)
@Setter
@Getter
@Builder
@ApiModel(description = "优惠还款返现记录查询请求定义")
@NoArgsConstructor
@AllArgsConstructor
public class QueryRebateBillReq extends BaseArchiveQueryReq {

    @ApiModelProperty(value = "用户id")
    private String uid;

    @ApiModelProperty(value = "订单号")
    private String stageOrderNo;

    @ApiModelProperty(value = "还款申请编号")
    private String repayApplyNo;

    @ApiModelProperty(value = "还款申请编号列表,如repayApplyNo有值，则该参数失效")
    private List<String> repayApplyNoList;

    @ApiModelProperty(value = "优惠还款返现单编号")
    private String rebateBillNo;


    @ApiModelProperty(value = "优惠还款返现状态")
    private RebateStatus rebateStatus;
}
