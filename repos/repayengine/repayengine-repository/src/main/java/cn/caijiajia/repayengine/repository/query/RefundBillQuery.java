package cn.caijiajia.repayengine.repository.query;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：提前结清返现单归档查询 Repository 入参 DTO。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
@Getter
@Setter
public class RefundBillQuery {

    /** 用户 ID，冷存查询必填。 */
    private String uid;

    /** 创建时间下界（含），冷存查询必填。 */
    private Date timeStart;

    /** 创建时间上界（含），冷存查询必填。 */
    private Date timeEnd;

    /** 退款提交时间下界（含），为空时不作为过滤条件。 */
    private Date refundSubmitDatetimeStart;

    /** 退款提交时间上界（含），为空时不作为过滤条件。 */
    private Date refundSubmitDatetimeEnd;

    /**
     * 分期订单号，非 t_refund_bill 字段，需由上层通过
     * RepayApplyStagePlanItemArchiveRepository 反查 repayApplyNo 后转换传入。
     */
    private String stageOrderNo;

    /** 还款申请号精确匹配，�� null 时不作为过滤条件。 */
    private String repayApplyNo;

    /** 还款申请号列表（IN 查询），为空时不作为过滤条件。 */
    private List<String> repayApplyNoList;

    /** 返现状态，为 null 时不作为过滤条件。 */
    private String refundStatus;

    /** 返现单号精确匹配，为 null 时不作为过滤条件。 */
    private String refundBillNo;

    /** 返现类型，为 null 时不作为过滤条件。 */
    private String refundType;
}
