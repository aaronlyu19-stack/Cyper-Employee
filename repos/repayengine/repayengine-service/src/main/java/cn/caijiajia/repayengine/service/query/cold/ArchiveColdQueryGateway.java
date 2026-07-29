package cn.caijiajia.repayengine.service.query.cold;

import cn.caijiajia.repayengine.repository.dto.TDeductBill;
import cn.caijiajia.repayengine.repository.dto.TRebateBill;
import cn.caijiajia.repayengine.repository.dto.TRefundBill;
import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.query.DeductBillQuery;
import cn.caijiajia.repayengine.repository.query.RebateBillQuery;
import cn.caijiajia.repayengine.repository.query.RefundBillQuery;
import cn.caijiajia.repayengine.repository.query.RepayApplyQuery;
import cn.caijiajia.repayengine.repository.query.RepayApplyStagePlanItemQuery;
import cn.caijiajia.repayengine.repository.query.RepaymentStagePlanItemQuery;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;

import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：冷数据查询统一入口。
 */
public interface ArchiveColdQueryGateway {

    /**
     * 使用默认归档配置查询还款申请冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @return 还款申请冷数据分页结果
     */
    List<TRepayApply> findRepayApplyPage(RepayApplyQuery query, int offset, int limit);

    /**
     * 按指定归档配置查询还款申请冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款申请冷数据分页结果
     */
    List<TRepayApply> findRepayApplyPage(RepayApplyQuery query, int offset, int limit, ArchiveQueryConfig archiveQueryConfig);

    /**
     * 使用默认归档配置统计还款申请冷数据总数。
     *
     * @param query 查询条件
     * @return 符合条件的还款申请冷数据总数
     */
    long countRepayApply(RepayApplyQuery query);

    /**
     * 按指定归档配置统计还款申请冷数据总数。
     *
     * @param query 查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 符合条件的还款申请冷数据总数
     */
    long countRepayApply(RepayApplyQuery query, ArchiveQueryConfig archiveQueryConfig);

    /**
     * 使用默认归档配置查询还款申请期次计划明细冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @return 还款申请期次计划明细冷数据分页结果
     */
    List<TRepayApplyStagePlanItem> findRepayApplyStagePlanItemPage(RepayApplyStagePlanItemQuery query, int offset, int limit);

    /**
     * 按指定归档配置查询还款申请期次计划明细冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款申请期次计划明细冷数据分页结果
     */
    List<TRepayApplyStagePlanItem> findRepayApplyStagePlanItemPage(RepayApplyStagePlanItemQuery query,
                                                                   int offset,
                                                                   int limit,
                                                                   ArchiveQueryConfig archiveQueryConfig);

    /**
     * 使用默认归档配置统计还款申请期次计划明细冷数据总数。
     *
     * @param query 查询条件
     * @return 符合条件的还款申请期次计划明细冷数据总数
     */
    long countRepayApplyStagePlanItem(RepayApplyStagePlanItemQuery query);

    /**
     * 按指定归档配置统计还款申请期次计划明细冷数据总数。
     *
     * @param query 查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 符合条件的还款申请期次计划明细冷数据总数
     */
    long countRepayApplyStagePlanItem(RepayApplyStagePlanItemQuery query, ArchiveQueryConfig archiveQueryConfig);

    /**
     * 使用默认归档配置查询扣款单冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @return 扣款单冷数据分页结果
     */
    List<TDeductBill> findDeductBillPage(DeductBillQuery query, int offset, int limit);

    /**
     * 按指定归档配置查询扣款单冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 扣款单冷数据分页结果
     */
    List<TDeductBill> findDeductBillPage(DeductBillQuery query, int offset, int limit, ArchiveQueryConfig archiveQueryConfig);

    /**
     * 使用默认归档配置统计扣款单冷数据总数。
     *
     * @param query 查询条件
     * @return 符合条件的扣款单冷数据总数
     */
    long countDeductBill(DeductBillQuery query);

    /**
     * 按指定归档配置统计扣款单冷数据总数。
     *
     * @param query 查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 符合条件的扣款单冷数据总数
     */
    long countDeductBill(DeductBillQuery query, ArchiveQueryConfig archiveQueryConfig);

    /**
     * 使用默认归档配置查询还款计划明细冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @return 还款计划明细冷数据分页结果
     */
    List<TRepaymentStagePlanItem> findRepaymentStagePlanItemPage(RepaymentStagePlanItemQuery query, int offset, int limit);

    /**
     * 按指定归档配置查询还款计划明细冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款计划明细冷数据分页结果
     */
    List<TRepaymentStagePlanItem> findRepaymentStagePlanItemPage(RepaymentStagePlanItemQuery query,
                                                                 int offset,
                                                                 int limit,
                                                                 ArchiveQueryConfig archiveQueryConfig);

    /**
     * 使用默认归档配置统计还款计划明细冷数据总数。
     *
     * @param query 查询条件
     * @return 符合条件的还款计划明细冷数据总数
     */
    long countRepaymentStagePlanItem(RepaymentStagePlanItemQuery query);

    /**
     * 按指定归档配置统计还款计划明细冷数据总数。
     *
     * @param query 查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 符合条件的还款计划明细冷数据总数
     */
    long countRepaymentStagePlanItem(RepaymentStagePlanItemQuery query, ArchiveQueryConfig archiveQueryConfig);

    /**
     * 按 uid + repaymentBillNo 列表 + create_at 范围精确查询还款计划明细冷数据。
     * 仅用于扣款单结果补充字段，不能替代通用分页查询。
     *
     * @param uid 用户 ID
     * @param repaymentBillNoList 还款账单号列表
     * @param timeStart 创建时间下界（含）
     * @param timeEnd 创建时间上界（含）
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款计划明细冷数据
     */
    List<TRepaymentStagePlanItem> findRepaymentStagePlanItemByRepaymentBillNos(String uid,
                                                                               List<String> repaymentBillNoList,
                                                                               Date timeStart,
                                                                               Date timeEnd,
                                                                               ArchiveQueryConfig archiveQueryConfig);

    /**
     * 使用默认归档配置查询退款单冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @return 退款单冷数据分页结果
     */
    List<TRefundBill> findRefundBillPage(RefundBillQuery query, int offset, int limit);

    /**
     * 按指定归档配置查询退款单冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 退款单冷数据分页结果
     */
    List<TRefundBill> findRefundBillPage(RefundBillQuery query, int offset, int limit, ArchiveQueryConfig archiveQueryConfig);

    /**
     * 使用默认归档配置统计退款单冷数据总数。
     *
     * @param query 查询条件
     * @return 符合条件的退款单冷数据总数
     */
    long countRefundBill(RefundBillQuery query);

    /**
     * 按指定归档配置统计退款单冷数据总数。
     *
     * @param query 查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 符合条件的退款单冷数据总数
     */
    long countRefundBill(RefundBillQuery query, ArchiveQueryConfig archiveQueryConfig);

    /**
     * 使用默认归档配置查询优惠返现单冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @return 优惠返现单冷数据分页结果
     */
    List<TRebateBill> findRebateBillPage(RebateBillQuery query, int offset, int limit);

    /**
     * 按指定归档配置查询优惠返现单冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 优惠返现单冷数据分页结果
     */
    List<TRebateBill> findRebateBillPage(RebateBillQuery query, int offset, int limit, ArchiveQueryConfig archiveQueryConfig);

    /**
     * 使用默认归档配置统计优惠返现单冷数据总数。
     *
     * @param query 查询条件
     * @return 符合条件的优惠返现单冷数据总数
     */
    long countRebateBill(RebateBillQuery query);

    /**
     * 按指定归档配置统计优惠返现单冷数据总数。
     *
     * @param query 查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 符合条件的优惠返现单冷数据总数
     */
    long countRebateBill(RebateBillQuery query, ArchiveQueryConfig archiveQueryConfig);
}
