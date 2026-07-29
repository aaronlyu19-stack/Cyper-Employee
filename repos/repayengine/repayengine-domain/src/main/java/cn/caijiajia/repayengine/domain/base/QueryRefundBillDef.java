package cn.caijiajia.repayengine.domain.base;

import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.enums.RefundType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：提前结清返现单归档查询 Def。
 *
 * <p>注意：BaseArchiveQueryDef 继承链中的 timeStart/timeEnd 用于归档路由（create_at）。
 * refundSubmitDatetimeStart/End 仅作为退款提交时间（refund_submit_datetime）业务过滤条件。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@ApiModel(description = "提前结清还款返现记录查询请求定义")
public class QueryRefundBillDef extends BaseArchiveQueryDef {

    @ApiModelProperty(value = "订单号")
    private String stageOrderNo;

    @ApiModelProperty(value = "还款申请编号")
    private String repayApplyNo;

    @ApiModelProperty(value = "还款申请编号列表，如 repayApplyNo 有值则该参数失效")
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
