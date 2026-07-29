package cn.caijiajia.repayengine.domain.base;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * REQ-34526 RE大表治理：分期计划项归档查询 Def。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class QueryStagePlanItemDef extends BaseArchiveQueryDef {

    /**
     * 还款申请编号（精确匹配）
     */
    private String repayApplyNo;

    /**
     * 还款申请编号列表（IN 查询），与 repayApplyNo 互斥，优先使用列表
     */
    private List<String> repayApplyNoList;

    /**
     * 分期订单号列表（IN 查询），用于反查 repayApplyNo
     */
    private List<String> stageOrderNoList;
}