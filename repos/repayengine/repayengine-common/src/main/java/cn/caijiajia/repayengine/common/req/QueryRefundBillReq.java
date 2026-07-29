package cn.caijiajia.repayengine.common.req;

import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.enums.RefundType;
import cn.caijiajia.repayengine.common.req.base.BaseArchiveQueryReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 提前结清还款返现记录查询请求，承载订单、还款申请、返现单号、返现类型、返现状态和发起时间等筛选条件。
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "提前结清还款返现记录查询请求定义")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueryRefundBillReq extends BaseArchiveQueryReq {

    @ApiModelProperty(value = "订单号", required = true)
    private String stageOrderNo;

    @ApiModelProperty(value = "还款申请编号")
    private String repayApplyNo;

    @ApiModelProperty(value = "还款申请编号列表,如repayApplyNo有值，则该参数失效")
    private List<String> repayApplyNoList;

    @ApiModelProperty(value = "提前结清还款返现单编号")
    private String refundBillNo;

    @ApiModelProperty(value = "提前结清还款返现类型")
    private RefundType refundType;

    @ApiModelProperty(value = "提前结清还款返现状态")
    private RefundStatus refundStatus;

    @ApiModelProperty(value = "提前结清还款返现发起时间-开始")
    private Date refundSubmitDatetimeStart;

    @ApiModelProperty(value = "提前结清还款返现发起时间-结束")
    private Date refundSubmitDatetimeEnd;
}
