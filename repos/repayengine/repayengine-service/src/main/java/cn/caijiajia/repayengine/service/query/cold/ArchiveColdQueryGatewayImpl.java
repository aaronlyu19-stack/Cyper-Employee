package cn.caijiajia.repayengine.service.query.cold;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.repository.DeductBillRepository;
import cn.caijiajia.repayengine.repository.RebateBillRepository;
import cn.caijiajia.repayengine.repository.RefundBillRepository;
import cn.caijiajia.repayengine.repository.RepayApplyRepository;
import cn.caijiajia.repayengine.repository.RepayApplyStagePlanItemRepository;
import cn.caijiajia.repayengine.repository.RepaymentStagePlanItemRepository;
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
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：按配置路由 MySQL 冷存或 StarRocks 冷存。
 */
@Service
public class ArchiveColdQueryGatewayImpl implements ArchiveColdQueryGateway {

    @Autowired
    private Configs configs;

    @Autowired
    private RepayApplyRepository repayApplyRepository;

    @Autowired
    private RepayApplyStagePlanItemRepository repayApplyStagePlanItemRepository;

    @Autowired
    private DeductBillRepository deductBillRepository;

    @Autowired
    private RepaymentStagePlanItemRepository repaymentStagePlanItemRepository;

    @Autowired
    private RefundBillRepository refundBillRepository;

    @Autowired
    private RebateBillRepository rebateBillRepository;

    @Override
    public List<TRepayApply> findRepayApplyPage(RepayApplyQuery query, int offset, int limit) {
        return findRepayApplyPage(query, offset, limit, configs.getArchiveQueryConfig());
    }

    /**
     * 按本次传入配置查询还款申请冷数据分页。
     * 显式配置用于双读性能验证等场景覆盖冷数据源类型，未改变无配置重载的默认行为。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款申请冷数据分页结果
     */
    @Override
    public List<TRepayApply> findRepayApplyPage(RepayApplyQuery query,
                                                int offset,
                                                int limit,
                                                ArchiveQueryConfig archiveQueryConfig) {
        if (matchNone(query)) {
            return Lists.newArrayList();
        }
        validateColdQueryRequired("repay_apply", query == null ? null : query.getUid(),
                query == null ? null : query.getTimeStart(), query == null ? null : query.getTimeEnd());
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return repayApplyRepository.findColdPage(query, offset, limit);
            case STARROCKS:
                return repayApplyRepository.findStarRocksPage(query, offset, limit);
            default:
                throw unsupported();
        }
    }

    @Override
    public long countRepayApply(RepayApplyQuery query) {
        return countRepayApply(query, configs.getArchiveQueryConfig());
    }

    /**
     * 按本次传入配置统计还款申请冷数据总数。
     *
     * @param query 查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 符合条件的还款申请冷数据总数
     */
    @Override
    public long countRepayApply(RepayApplyQuery query, ArchiveQueryConfig archiveQueryConfig) {
        if (matchNone(query)) {
            return 0L;
        }
        validateColdQueryRequired("repay_apply", query == null ? null : query.getUid(),
                query == null ? null : query.getTimeStart(), query == null ? null : query.getTimeEnd());
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return repayApplyRepository.countCold(query);
            case STARROCKS:
                return repayApplyRepository.countStarRocks(query);
            default:
                throw unsupported();
        }
    }

    @Override
    public List<TRepayApplyStagePlanItem> findRepayApplyStagePlanItemPage(RepayApplyStagePlanItemQuery query, int offset, int limit) {
        return findRepayApplyStagePlanItemPage(query, offset, limit, configs.getArchiveQueryConfig());
    }

    /**
     * 按本次传入配置查询还款申请期次计划明细冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款申请期次计划明细冷数据分页结果
     */
    @Override
    public List<TRepayApplyStagePlanItem> findRepayApplyStagePlanItemPage(RepayApplyStagePlanItemQuery query,
                                                                          int offset,
                                                                          int limit,
                                                                          ArchiveQueryConfig archiveQueryConfig) {
        validateColdQueryRequired("repay_apply_stage_plan_item", query == null ? null : query.getUid(),
                query == null ? null : query.getTimeStart(), query == null ? null : query.getTimeEnd());
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return repayApplyStagePlanItemRepository.findColdPage(query, offset, limit);
            case STARROCKS:
                return repayApplyStagePlanItemRepository.findStarRocksPage(query, offset, limit);
            default:
                throw unsupported();
        }
    }

    @Override
    public long countRepayApplyStagePlanItem(RepayApplyStagePlanItemQuery query) {
        return countRepayApplyStagePlanItem(query, configs.getArchiveQueryConfig());
    }

    /**
     * 按本次传入配置统计还款申请期次计划明细冷数据总数。
     *
     * @param query 查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 符合条件的还款申请期次计划明细冷数据总数
     */
    @Override
    public long countRepayApplyStagePlanItem(RepayApplyStagePlanItemQuery query, ArchiveQueryConfig archiveQueryConfig) {
        validateColdQueryRequired("repay_apply_stage_plan_item", query == null ? null : query.getUid(),
                query == null ? null : query.getTimeStart(), query == null ? null : query.getTimeEnd());
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return repayApplyStagePlanItemRepository.countCold(query);
            case STARROCKS:
                return repayApplyStagePlanItemRepository.countStarRocks(query);
            default:
                throw unsupported();
        }
    }

    @Override
    public List<TDeductBill> findDeductBillPage(DeductBillQuery query, int offset, int limit) {
        return findDeductBillPage(query, offset, limit, configs.getArchiveQueryConfig());
    }

    /**
     * 按本次传入配置查询扣款单冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 扣款单冷数据分页结果
     */
    @Override
    public List<TDeductBill> findDeductBillPage(DeductBillQuery query,
                                                int offset,
                                                int limit,
                                                ArchiveQueryConfig archiveQueryConfig) {
        validateColdQueryRequired("deduct_bill", query == null ? null : query.getUid(),
                query == null ? null : query.getTimeStart(), query == null ? null : query.getTimeEnd());
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return deductBillRepository.findColdPage(query, offset, limit);
            case STARROCKS:
                return deductBillRepository.findStarRocksPage(query, offset, limit);
            default:
                throw unsupported();
        }
    }

    @Override
    public long countDeductBill(DeductBillQuery query) {
        return countDeductBill(query, configs.getArchiveQueryConfig());
    }

    /**
     * 按本次传入配置统计扣款单冷数据总数。
     *
     * @param query 查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 符合条件的扣款单冷数据总数
     */
    @Override
    public long countDeductBill(DeductBillQuery query, ArchiveQueryConfig archiveQueryConfig) {
        validateColdQueryRequired("deduct_bill", query == null ? null : query.getUid(),
                query == null ? null : query.getTimeStart(), query == null ? null : query.getTimeEnd());
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return deductBillRepository.countCold(query);
            case STARROCKS:
                return deductBillRepository.countStarRocks(query);
            default:
                throw unsupported();
        }
    }

    @Override
    public List<TRepaymentStagePlanItem> findRepaymentStagePlanItemPage(RepaymentStagePlanItemQuery query, int offset, int limit) {
        return findRepaymentStagePlanItemPage(query, offset, limit, configs.getArchiveQueryConfig());
    }

    /**
     * 按本次传入配置查询还款计划明细冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款计划明细冷数据分页结果
     */
    @Override
    public List<TRepaymentStagePlanItem> findRepaymentStagePlanItemPage(RepaymentStagePlanItemQuery query,
                                                                        int offset,
                                                                        int limit,
                                                                        ArchiveQueryConfig archiveQueryConfig) {
        validateColdQueryRequired("repayment_stage_plan_item", query == null ? null : query.getUid(),
                query == null ? null : query.getTimeStart(), query == null ? null : query.getTimeEnd());
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return repaymentStagePlanItemRepository.findColdPage(query, offset, limit);
            case STARROCKS:
                return repaymentStagePlanItemRepository.findStarRocksPage(query, offset, limit);
            default:
                throw unsupported();
        }
    }

    @Override
    public long countRepaymentStagePlanItem(RepaymentStagePlanItemQuery query) {
        return countRepaymentStagePlanItem(query, configs.getArchiveQueryConfig());
    }

    /**
     * 按本次传入配置统计还款计划明细冷数据总数。
     *
     * @param query 查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 符合条件的还款计划明细冷数据总数
     */
    @Override
    public long countRepaymentStagePlanItem(RepaymentStagePlanItemQuery query, ArchiveQueryConfig archiveQueryConfig) {
        validateColdQueryRequired("repayment_stage_plan_item", query == null ? null : query.getUid(),
                query == null ? null : query.getTimeStart(), query == null ? null : query.getTimeEnd());
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return repaymentStagePlanItemRepository.countCold(query);
            case STARROCKS:
                return repaymentStagePlanItemRepository.countStarRocks(query);
            default:
                throw unsupported();
        }
    }

    /**
     * 按 uid、还款账单号列表和创建时间范围查询还款计划明细冷数据。
     *
     * <p>该方法仅用于扣款单结果补充 stageOrderNoList/stagePlanNoList，
     * 会根据本次传入的归档配置路由到 MySQL 冷库或 StarRocks。
     *
     * @param uid 用户 ID
     * @param repaymentBillNoList 还款账单号列表
     * @param timeStart 创建时间下界（含）
     * @param timeEnd 创建时间上界（含）
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款计划明细冷数据列表
     */
    @Override
    public List<TRepaymentStagePlanItem> findRepaymentStagePlanItemByRepaymentBillNos(String uid,
                                                                                      List<String> repaymentBillNoList,
                                                                                      Date timeStart,
                                                                                      Date timeEnd,
                                                                                      ArchiveQueryConfig archiveQueryConfig) {
        if (StringUtils.isBlank(uid) || repaymentBillNoList == null || repaymentBillNoList.isEmpty()) {
            return Lists.newArrayList();
        }
        validateColdQueryRequired("repayment_stage_plan_item", uid, timeStart, timeEnd);
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return repaymentStagePlanItemRepository.findAllFromColdByRepaymentBillNos(
                        uid, repaymentBillNoList, timeStart, timeEnd);
            case STARROCKS:
                return repaymentStagePlanItemRepository.findAllFromStarRocksByRepaymentBillNos(
                        uid, repaymentBillNoList, timeStart, timeEnd);
            default:
                throw unsupported();
        }
    }

    @Override
    public List<TRefundBill> findRefundBillPage(RefundBillQuery query, int offset, int limit) {
        return findRefundBillPage(query, offset, limit, configs.getArchiveQueryConfig());
    }

    /**
     * 按本次传入配置查询退款单冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 退款单冷数据分页结果
     */
    @Override
    public List<TRefundBill> findRefundBillPage(RefundBillQuery query,
                                                int offset,
                                                int limit,
                                                ArchiveQueryConfig archiveQueryConfig) {
        validateColdQueryRequired("refund_bill", query == null ? null : query.getUid(),
                query == null ? null : query.getTimeStart(), query == null ? null : query.getTimeEnd());
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return refundBillRepository.findColdPage(query, offset, limit);
            case STARROCKS:
                return refundBillRepository.findStarRocksPage(query, offset, limit);
            default:
                throw unsupported();
        }
    }

    @Override
    public long countRefundBill(RefundBillQuery query) {
        return countRefundBill(query, configs.getArchiveQueryConfig());
    }

    /**
     * 按本次传入配置统计退款单冷数据总数。
     *
     * @param query 查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 符合条件的退款单冷数据总数
     */
    @Override
    public long countRefundBill(RefundBillQuery query, ArchiveQueryConfig archiveQueryConfig) {
        validateColdQueryRequired("refund_bill", query == null ? null : query.getUid(),
                query == null ? null : query.getTimeStart(), query == null ? null : query.getTimeEnd());
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return refundBillRepository.countCold(query);
            case STARROCKS:
                return refundBillRepository.countStarRocks(query);
            default:
                throw unsupported();
        }
    }

    @Override
    public List<TRebateBill> findRebateBillPage(RebateBillQuery query, int offset, int limit) {
        return findRebateBillPage(query, offset, limit, configs.getArchiveQueryConfig());
    }

    /**
     * 按本次传入配置查询优惠返现单冷数据分页。
     *
     * @param query 查询条件
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 优惠返现单冷数据分页结果
     */
    @Override
    public List<TRebateBill> findRebateBillPage(RebateBillQuery query,
                                                int offset,
                                                int limit,
                                                ArchiveQueryConfig archiveQueryConfig) {
        validateColdQueryRequired("rebate_bill", query == null ? null : query.getUid(),
                query == null ? null : query.getTimeStart(), query == null ? null : query.getTimeEnd());
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return rebateBillRepository.findColdPage(query, offset, limit);
            case STARROCKS:
                return rebateBillRepository.findStarRocksPage(query, offset, limit);
            default:
                throw unsupported();
        }
    }

    @Override
    public long countRebateBill(RebateBillQuery query) {
        return countRebateBill(query, configs.getArchiveQueryConfig());
    }

    /**
     * 按本次传入配置统计优惠返现单冷数据总数。
     *
     * @param query 查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 符合条件的优惠返现单冷数据总数
     */
    @Override
    public long countRebateBill(RebateBillQuery query, ArchiveQueryConfig archiveQueryConfig) {
        validateColdQueryRequired("rebate_bill", query == null ? null : query.getUid(),
                query == null ? null : query.getTimeStart(), query == null ? null : query.getTimeEnd());
        switch (datasourceType(archiveQueryConfig)) {
            case COLD_MYSQL:
                return rebateBillRepository.countCold(query);
            case STARROCKS:
                return rebateBillRepository.countStarRocks(query);
            default:
                throw unsupported();
        }
    }

    /**
     * 根据本次查询配置解析冷数据源类型。
     * 配置为空或未配置数据源类型时默认使用 MySQL 冷存，保证原冷存链路可继续回切。
     *
     * @param archiveQueryConfig 本次查询使用的归档配置，可空
     * @return 解析后的冷数据源类型
     */
    private ArchiveDatasourceType datasourceType(ArchiveQueryConfig archiveQueryConfig) {
        String type = archiveQueryConfig == null ? null : archiveQueryConfig.getArchiveDatasourceType();
        return ArchiveDatasourceType.parse(type == null ? ArchiveDatasourceType.COLD_MYSQL.name() : type);
    }

    /**
     * 校验冷存查询必填条件。
     * MySQL 冷存和 StarRocks 使用同一套限制：必须同时携带 uid、开始时间和结束时间，
     * 防止缺少用户或时间分区条件时对冷存发起大范围扫描。
     *
     * @param tableName 当前冷存表名，用于错误提示
     * @param uid 用户 ID
     * @param timeStart 查询开始时间
     * @param timeEnd 查询结束时间
     */
    private void validateColdQueryRequired(String tableName, String uid, Date timeStart, Date timeEnd) {
        if (StringUtils.isBlank(uid) || timeStart == null || timeEnd == null) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR,
                    tableName + " 冷存查询必须同时传入 uid、开始时间和结束时间");
        }
    }

    /**
     * 判断还款申请查询是否已被上游标记为“必然无结果”。
     * 该标记来自还款申请编号反查阶段，用于避免继续访问冷数据源。
     *
     * @param query 还款申请查询条件，可空
     * @return true 表示该查询无需访问冷数据源，直接返回空结果
     */
    private boolean matchNone(RepayApplyQuery query) {
        return query != null && Boolean.TRUE.equals(query.getMatchNone());
    }

    /**
     * 构造不支持的数据源类型异常。
     * switch 理论上已覆盖当前枚举值，该方法作为未来新增枚举未适配时的兜底。
     *
     * @return 不支持数据源类型的异常
     */
    private IllegalStateException unsupported() {
        return new IllegalStateException("不支持的归档冷数据源类型");
    }
}
