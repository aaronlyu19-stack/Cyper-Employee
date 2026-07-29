package cn.caijiajia.repayengine.repository.query;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：分期计划项归档查询 Repository 入参 DTO。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
@Getter
@Setter
public class RepaymentStagePlanItemQuery {

    /** 用户 ID，冷存查询必填，用于约束 MySQL 冷存和 StarRocks 的用户范围。 */
    private String uid;

    /** 创建时间下界（含），冷存查询必填。 */
    private Date timeStart;

    /** 创建时间上界（含），冷存查询必填。 */
    private Date timeEnd;

    /** 还款账单编号（精确匹配），为 null 时不限制。 */
    private String repaymentBillNo;

    /** 还款账单编号列表（IN 查询），非空时 repaymentBillNo 被忽略。 */
    private List<String> repaymentBillNoList;

    /** 分期订单号列表（IN 查询），用于反查 repaymentBillNo。 */
    private List<String> stageOrderNoList;
}
