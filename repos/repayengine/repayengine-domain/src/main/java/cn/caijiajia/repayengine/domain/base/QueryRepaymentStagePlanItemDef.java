package cn.caijiajia.repayengine.domain.base;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * REQ-34526 RE大表治理：repayment_stage_plan_item 归档查询 Def。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class QueryRepaymentStagePlanItemDef extends BaseArchiveQueryDef {

    /**
     * 还款账单编号（精确匹配）
     */
    private String repaymentBillNo;

    /**
     * 还款账单编号列表（IN 查询），与 repaymentBillNo 互斥，优先使用列表
     */
    private List<String> repaymentBillNoList;

    /**
     * 分期订单号列表（IN 查询）
     */
    private List<String> stageOrderNoList;
}