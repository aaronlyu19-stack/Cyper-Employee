package cn.caijiajia.repayengine.service.query.impl;

import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.repayengine.common.vo.RepaymentStagePlanItemArchiveVo;
import cn.caijiajia.repayengine.domain.base.QueryDeductBillDef;
import cn.caijiajia.repayengine.repository.DeductBillRepository;
import cn.caijiajia.repayengine.repository.dto.*;
import cn.caijiajia.repayengine.repository.query.DeductBillQuery;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.repayengine.service.query.IDeductBillQueryService;
import cn.caijiajia.repayengine.service.query.IRepaymentStagePlanItemQueryService;
import cn.caijiajia.repayengine.service.query.cold.ArchiveColdQueryGateway;
import cn.caijiajia.repayengine.service.query.mapper.DeductBillQueryMapper;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tnq.LoanOrderItemFeign;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REQ-34526 RE大表治理：扣款单归档查询 Service 实现。
 *
 * 对齐原始热数据路径（DeductBillServiceImpl#getByDef + DataManageServiceImpl#queryDeductBill）：
 * 1. 冷热数据分发查询（AbstractArchiveQueryService 骨架）
 * 2. TDeductBill → DeductBillVo 映射 + extInfo 字段解构
 * 3. RECORD_SUCCESS + 重资产 + repayDetailList 为空时，批量查 loancore 补充还款明细
 * 4. 按 repaymentBillNo 批量查 StagePlanItem，回填 stageOrderNoList / stagePlanNoList
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Slf4j
@Service
public class DeductBillQueryServiceImpl
        extends AbstractArchiveQueryService<QueryDeductBillDef, TDeductBill>
        implements IDeductBillQueryService {

    @Autowired
    private DeductBillRepository repository;

    @Autowired
    private ArchiveColdQueryGateway archiveColdQueryGateway;

    @Autowired
    private LoanCoreQueryService loanCoreQueryService;

    @Autowired
    private IRepaymentStagePlanItemQueryService stagePlanItemQueryService;

    @Override
    public PagingResult<DeductBillVo> findByDef(QueryDeductBillDef def) {
        return findByDef(def, configs.getArchiveQueryConfig());
    }

    /**
     * 按指定归档配置查询扣款单记录。
     * 显式配置不仅用于扣款单主查询，也会传给还款计划明细富化查询，保证主记录和补充字段使用同一冷数据源。
     *
     * @param def 扣款单查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 扣款单分页结果
     */
    @Override
    public PagingResult<DeductBillVo> findByDef(QueryDeductBillDef def, ArchiveQueryConfig archiveQueryConfig) {
        PagingResult<TDeductBill> raw = query(def, archiveQueryConfig);
        PagingResult<DeductBillVo> result = PagingUtils.typedQueryResult(raw, DeductBillQueryMapper.INSTANCE::toVo);
        enrichStagePlanItems(result, def, archiveQueryConfig);
        enrichLoanCoreRepayDetail(result);
        return result;
    }

    /**
     * 对 RECORD_SUCCESS + 重资产 + repayDetailList 为空的扣款单查询 loancore 补充还款明细。
     * 对齐老链路 DeductBillServiceImpl#getByDef：按 repayApplyNo 查询 loancore，
     * 再按 exBizOrderId（即 deductBillNo）分组回填，避免依赖本库 repayment_stage_plan_item 是否能查到。
     */
    private void enrichLoanCoreRepayDetail(PagingResult<DeductBillVo> result) {
        if (result == null || CollectionUtils.isEmpty(result.getRecords())) {
            return;
        }
        List<DeductBillVo> candidates = result.getRecords().stream()
                .filter(vo -> DeductStatus.RECORD_SUCCESS == vo.getDeductStatus()
                        && CollectionUtils.isEmpty(vo.getRepayDetailList())
                        && Constant.HEAVY_ASSET.equals(vo.getAssetType()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(candidates)) {
            return;
        }

        Map<String, List<DeductBillVo>> candidatesByRepayApplyNo = candidates.stream()
                .filter(vo -> StringUtils.isNotBlank(vo.getRepayApplyNo()))
                .collect(Collectors.groupingBy(DeductBillVo::getRepayApplyNo));
        candidatesByRepayApplyNo.forEach((repayApplyNo, deductBillList) -> {
            List<LoanOrderItemFeign> orderIncomeList = loanCoreQueryService.findRepayDetail(repayApplyNo);
            if (CollectionUtils.isEmpty(orderIncomeList)) {
                return;
            }

            Map<String, List<LoanOrderItemFeign>> byDeductBillNo = orderIncomeList.stream()
                    .filter(item -> StringUtils.isNotBlank(item.getRepayInfo()))
                    .collect(Collectors.groupingBy(LoanOrderItemFeign::getExBizOrderId));

            deductBillList.forEach(vo -> {
                List<LoanOrderItemFeign> matched = byDeductBillNo.getOrDefault(vo.getDeductBillNo(), Collections.emptyList());
                if (CollectionUtils.isEmpty(matched)) {
                    return;
                }
                List<RepayDetailBo.RepayDetailPlan> repayDetailList = matched.stream()
                        .map(item -> JSON.parseObject(item.getRepayInfo(), IncomeOrderTrialFeign.class))
                        .filter(order -> order != null && CollectionUtils.isNotEmpty(order.getIncomePlanTrialList()))
                        .flatMap(order -> order.getIncomePlanTrialList().stream()
                                .filter(plan -> MapUtils.isNotEmpty(plan.getAdjustAmountInfoMap()))
                                .map(plan -> {
                                    RepayDetailBo.RepayDetailPlan p = DeductBillQueryMapper.INSTANCE.toRepayDetailPlan(order, plan);
                                    p.setUid(vo.getUid());
                                    return p;
                                }))
                        .collect(Collectors.toList());
                vo.setRepayDetailList(repayDetailList);
            });
        });
    }

    /**
     * 按 repaymentBillNo 批量查 StagePlanItem，回填 stageOrderNoList / stagePlanNoList。
     * 收集所有非空 repaymentBillNo，一次批量查询后按 repaymentBillNo 分组回填。
     *
     * @param result 扣款单分页结果，方法会直接回填其中每条记录的 stageOrderNoList/stagePlanNoList
     * @param def 扣款单原始查询条件，用于向明细查询透传时间范围、uid 和 queryArchivedData
     * @param archiveQueryConfig 本次查询使用的归档配置，保证明细富化查询和扣款单主查询路由一致
     */
    private void enrichStagePlanItems(PagingResult<DeductBillVo> result,
                                      QueryDeductBillDef def,
                                      ArchiveQueryConfig archiveQueryConfig) {
        if (result == null || CollectionUtils.isEmpty(result.getRecords())) {
            return;
        }
        List<String> repaymentBillNos = result.getRecords().stream()
                .map(DeductBillVo::getRepaymentBillNo)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, List<RepaymentStagePlanItemArchiveVo>> stageItemsByBillNo = Collections.emptyMap();
        if (CollectionUtils.isNotEmpty(repaymentBillNos)) {
            List<RepaymentStagePlanItemArchiveVo> allItems = stagePlanItemQueryService.findByRepaymentBillNosForEnrich(
                    def.getUid(), repaymentBillNos, def.getQueryArchivedData(), archiveQueryConfig);
            if (CollectionUtils.isNotEmpty(allItems)) {
                stageItemsByBillNo = allItems.stream()
                        .collect(Collectors.groupingBy(RepaymentStagePlanItemArchiveVo::getRepaymentBillNo));
            }
        }
        final Map<String, List<RepaymentStagePlanItemArchiveVo>> byBillNo = stageItemsByBillNo;

        result.getRecords().forEach(vo -> {
            List<RepaymentStagePlanItemArchiveVo> items = byBillNo.getOrDefault(vo.getRepaymentBillNo(), Collections.emptyList());
            vo.setStageOrderNoList(items.stream()
                    .map(RepaymentStagePlanItemArchiveVo::getStageOrderNo)
                    .filter(StringUtils::isNotBlank)
                    .distinct()
                    .collect(Collectors.toList()));
            vo.setStagePlanNoList(items.stream()
                    .map(RepaymentStagePlanItemArchiveVo::getStagePlanNo)
                    .filter(StringUtils::isNotBlank)
                    .distinct()
                    .collect(Collectors.toList()));
        });
    }

    @Override
    protected Comparator<TDeductBill> sortComparator() {
        return Comparator.comparing(TDeductBill::getCreateAt, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(TDeductBill::getId, Comparator.nullsLast(Comparator.reverseOrder()));
    }

    /**
     * 获取扣款单冷数据缓存反序列化类型。
     *
     * @return 扣款单持久化对象类型
     */
    @Override
    protected Class<TDeductBill> elementClass() {
        return TDeductBill.class;
    }

    /**
     * 获取扣款单冷热合并去重 key。
     *
     * @param record 扣款单记录
     * @return 扣款单主键 id
     */
    @Override
    protected Object deduplicateKey(TDeductBill record) {
        return record == null ? null : record.getId();
    }

    @Override
    protected QueryContext extractContext(QueryDeductBillDef def) {
        return QueryContext.of(def.getUid(), def.getTimeStart(), def.getTimeEnd(),
                def.getQueryArchivedData(), def.getPageNum(), def.getPageSize());
    }

    @Override
    protected String requestTrace(QueryDeductBillDef def) {
        if (def == null) {
            return super.requestTrace(null);
        }
        return "repayApplyNo=" + traceValue(def.getRepayApplyNo())
                + ",repayApplyNoList=" + traceValue(def.getRepayApplyNoList());
    }

    @Override
    protected void applyTimeRange(QueryDeductBillDef def, Date timeStart, Date timeEnd) {
        def.setTimeStart(timeStart);
        def.setTimeEnd(timeEnd);
    }

    /**
     * 构建扣款单冷热查询加载器。
     * 热库使用 DeductBillRepository，冷库通过 ArchiveColdQueryGateway 按 archiveQueryConfig
     * 在 MySQL 冷存和 StarRocks 之间路由。
     *
     * @param def 扣款单查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 绑定好查询条件的冷热分页和计数加载器
     */
    @Override
    protected PageLoaders<TDeductBill> buildLoaders(QueryDeductBillDef def, ArchiveQueryConfig archiveQueryConfig) {
        DeductBillQuery query = new DeductBillQuery();
        query.setUid(def.getUid());
        query.setTimeStart(def.getTimeStart());
        query.setTimeEnd(def.getTimeEnd());
        query.setRepayApplyNo(def.getRepayApplyNo());
        query.setRepayApplyNoList(def.getRepayApplyNoList());
        // deductStatus 等扩展过滤条件未在 QueryDeductBillDef 中定义，当前仅支持 uid + 时间范围 + 还款申请号过滤
        return PageLoaders.of(
                (offset, limit) -> repository.findHotPage(query, offset, limit),
                () -> repository.countHot(query),
                (offset, limit) -> archiveColdQueryGateway.findDeductBillPage(query, offset, limit, archiveQueryConfig),
                () -> archiveColdQueryGateway.countDeductBill(query, archiveQueryConfig));
    }
}
