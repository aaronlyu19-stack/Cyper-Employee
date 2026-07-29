package cn.caijiajia.repayengine.domain.base;

import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * REQ-34526 RE大表治理：优惠券返现单归档查询 Def。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@ApiModel(description = "优惠还款返现记录查询请求定义")
public class QueryRebateBillDef extends BaseArchiveQueryDef {

    @ApiModelProperty(value = "订单号")
    private String stageOrderNo;

    @ApiModelProperty(value = "还款申请编号")
    private String repayApplyNo;

    @ApiModelProperty(value = "还款申请编号列表，如 repayApplyNo 有值则该参数失效")
    private List<String> repayApplyNoList;

    @ApiModelProperty(value = "优惠还款返现单编号")
    private String rebateBillNo;

    @ApiModelProperty(value = "优惠还款返现状态")
    private RebateStatus rebateStatus;
}