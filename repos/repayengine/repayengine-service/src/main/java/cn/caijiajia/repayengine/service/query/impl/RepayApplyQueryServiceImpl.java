package cn.caijiajia.repayengine.service.query.impl;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.vo.RepayApplyStagePlanItemVo;
import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import cn.caijiajia.repayengine.common.vo.StagePlanItemVo;
import cn.caijiajia.repayengine.domain.base.QueryRepayApplyDef;
import cn.caijiajia.repayengine.domain.base.QueryStagePlanItemDef;
import cn.caijiajia.repayengine.repository.RepayApplyRepository;
import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.query.RepayApplyQuery;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.repayengine.service.query.IRepayApplyQueryService;
import cn.caijiajia.repayengine.service.query.IRepayApplyStagePlanItemQueryService;
import cn.caijiajia.repayengine.service.query.cold.ArchiveColdQueryGateway;
import cn.caijiajia.repayengine.service.query.mapper.RepayApplyQueryMapper;
import cn.caijiajia.repayengine.service.util.RepayCategoryConverter;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REQ-34526 RE大表治理:还款申请记录归档查询 Service 实现。
 *
 * 职责:
 * 1. 将 {@link QueryRepayApplyDef} 转换为 {@link RepayApplyQuery}(枚举→字符串、blearMatch 展开、RepayCategory 转换)
 * 2. 处理 stageOrderNo/stageOrderNoList 冷热并行反查 repayApplyNo 并合并
 * 3. 委托 {@link AbstractArchiveQueryService} 完成 HOT_ONLY / COLD_ONLY / MERGED 分发
 *
 * 与 RepayApplyServiceImpl.getByDef 查询条件保持对齐(不含 HBase 分支)。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Slf4j
@Service
public class RepayApplyQueryServiceImpl
        extends AbstractArchiveQueryService<QueryRepayApplyDef, TRepayApply>
        implements IRepayApplyQueryService {

    @Autowired
    private RepayApplyRepository repository;

    @Autowired
    private ArchiveColdQueryGateway archiveColdQueryGateway;

    @Autowired
    private IRepayApplyStagePlanItemQueryService stagePlanItemArchiveQueryService;

    @Override
    public PagingResult<RepayApplyVo> findByDef(QueryRepayApplyDef def) {
        return findByDef(def, configs.getArchiveQueryConfig());
    }

    /**
     * 按指定归档配置查询还款申请记录。
     * 显式配置会贯穿场景决策、冷数据源选择和冷数据缓存策略，供双读校验或后续调用方指定配置使用。
     *
     * @param def 还款申请查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款申请分页结果
     */
    @Override
    public PagingResult<RepayApplyVo> findByDef(QueryRepayApplyDef def, ArchiveQueryConfig archiveQueryConfig) {
        final PagingResult<TRepayApply> rawResult = query(def, archiveQueryConfig);
        return PagingUtils.typedQueryResult(rawResult, RepayApplyQueryMapper.INSTANCE::toVo);
    }

    @Override
    protected Comparator<TRepayApply> sortComparator() {
        return Comparator.comparing(TRepayApply::getCreateAt, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(TRepayApply::getId, Comparator.nullsLast(Comparator.reverseOrder()));
    }

    /**
     * 获取还款申请冷数据缓存反序列化类型。
     *
     * @return 还款申请持久化对象类型
     */
    @Override
    protected Class<TRepayApply> elementClass() {
        return TRepayApply.class;
    }

    /**
     * 获取还款申请冷热合并去重 key。
     *
     * @param record 还款申请记录
     * @return 还款申请主键 id
     */
    @Override
    protected Object deduplicateKey(TRepayApply record) {
        return record == null ? null : record.getId();
    }

    @Override
    protected QueryContext extractContext(QueryRepayApplyDef def) {
        return QueryContext.of(def.getUid(), def.getTimeStart(), def.getTimeEnd(),
                def.getQueryArchivedData(), def.getPageNum(), def.getPageSize());
    }

    @Override
    protected String requestTrace(QueryRepayApplyDef def) {
        if (def == null) {
            return super.requestTrace(null);
        }
        return "stageOrderNo=" + traceValue(def.getStageOrderNo())
                + ",stageOrderNoList=" + traceValue(def.getStageOrderNoList())
                + ",lastId=" + traceValue(def.getLastId());
    }

    @Override
    protected void applyTimeRange(QueryRepayApplyDef def, Date timeStart, Date timeEnd) {
        def.setTimeStart(timeStart);
        def.setTimeEnd(timeEnd);
    }

    /**
     * 构建还款申请冷热查询加载器。
     * 热库始终走原 Repository 热表查询；冷库通过 ArchiveColdQueryGateway 按 archiveQueryConfig
     * 在 MySQL 冷存和 StarRocks 之间路由。
     *
     * @param def 还款申请查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 绑定好查询条件的冷热分页和计数加载器
     */
    @Override
    protected PageLoaders<TRepayApply> buildLoaders(QueryRepayApplyDef def, ArchiveQueryConfig archiveQueryConfig) {
        RepayApplyQuery query = toQuery(def, archiveQueryConfig);
        return PageLoaders.of(
                (offset, limit) -> repository.findHotPage(query, offset, limit),
                () -> repository.countHot(query),
                (offset, limit) -> archiveColdQueryGateway.findRepayApplyPage(query, offset, limit, archiveQueryConfig),
                () -> archiveColdQueryGateway.countRepayApply(query, archiveQueryConfig));
    }

    /**
     * Def → Query DTO(原 getByDef 条件映射)。
     * 当请求带 stageOrderNo/stageOrderNoList 时，需要先按同一归档配置反查 repayApplyNo，
     * 避免主查询和反查使用不同冷数据源造成结果口径不一致。
     *
     * @param def 还款申请查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return Repository 可直接使用的还款申请查询 DTO
     */
    private RepayApplyQuery toQuery(QueryRepayApplyDef def, ArchiveQueryConfig archiveQueryConfig) {
        RepayApplyQuery q = new RepayApplyQuery();
        q.setUid(def.getUid());
        q.setTimeStart(def.getTimeStart());
        q.setTimeEnd(def.getTimeEnd());
        q.setLastId(def.getLastId());
        q.setRepayTypeList(resolveRepayTypeList(def));
        q.setRepayStatusList(resolveRepayStatusList(def));
        q.setRepayWayList(resolveRepayWayList(def));
        q.setRequestSourceList(def.getRequestSourceList());
        q.setUnRequestSourceList(def.getUnRequestSourceList());
        List<String> repayApplyNoList = resolveRepayApplyNoList(def, archiveQueryConfig);
        if (hasStageOrderNoCondition(def) && CollectionUtils.isEmpty(repayApplyNoList)) {
            q.setMatchNone(true);
        } else {
            q.setRepayApplyNoList(repayApplyNoList);
        }
        return q;
    }

    /** repayCategoryList / repayType → repayType 字符串列表(与 getByDef 语义对齐)。 */
    private List<String> resolveRepayTypeList(QueryRepayApplyDef def) {
        if (CollectionUtils.isNotEmpty(def.getRepayCategoryList())) {
            return RepayCategoryConverter.repayTypeStringList(def.getRepayCategoryList());
        }
        if (def.getRepayType() != null) {
            return RepayCategoryConverter.repayTypeStringList(def.getRepayType());
        }
        return null;
    }

    /** repayStatus(blearMatch 展开)或 repayStatusList → repayStatus 字符串列表。 */
    private List<String> resolveRepayStatusList(QueryRepayApplyDef def) {
        if (def.getRepayStatus() != null) {
            return blearMatchStatus(def.getRepayStatus()).stream()
                    .map(RepayStatus::name).collect(Collectors.toList());
        }
        if (CollectionUtils.isNotEmpty(def.getRepayStatusList())) {
            return def.getRepayStatusList().stream()
                    .map(RepayStatus::name).collect(Collectors.toList());
        }
        return null;
    }

    private List<String> resolveRepayWayList(QueryRepayApplyDef def) {
        if (CollectionUtils.isEmpty(def.getRepayWayList())) {
            return null;
        }
        return def.getRepayWayList().stream().map(RepayWay::name).collect(Collectors.toList());
    }

    /**
     * 是否启用了 stageOrderNo 派生过滤条件。
     *
     * <p>启用后如果反查 repayApplyNo 为空，业务语义是"无匹配结果"，
     * 不能退化成不追加 repayApplyNo 条件。
     *
     * @param def 还款申请查询条件
     * @return true 表示请求中包含 stageOrderNo 或 stageOrderNoList 过滤条件
     */
    private boolean hasStageOrderNoCondition(QueryRepayApplyDef def) {
        return StringUtils.isNotBlank(def.getStageOrderNo())
                || CollectionUtils.isNotEmpty(def.getStageOrderNoList());
    }

    /**
     * stageOrderNo/stageOrderNoList 冷热并行反查 repayApplyNo 并合并去重。
     * 未启用 stageOrderNo 过滤时返回 null(Repository 不追加条件)。
     * 反查 stage plan item 时必须透传同一份 ArchiveQueryConfig，
     * 避免主查询走 StarRocks 而反查仍走 MySQL 冷存，或双读校验场景下配置口径不一致。
     *
     * @param def 还款申请查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 反查得到的 repayApplyNo 列表；未启用 stageOrderNo 条件时返回 null；启用但无匹配时返回空列表
     */
    private List<String> resolveRepayApplyNoList(QueryRepayApplyDef def, ArchiveQueryConfig archiveQueryConfig) {
        if (!hasStageOrderNoCondition(def)) {
            return null;
        }
        List<String> stageOrderNoList = Lists.newArrayList();
        if (StringUtils.isNotBlank(def.getStageOrderNo())) {
            stageOrderNoList.add(def.getStageOrderNo());
        } else {
            stageOrderNoList.addAll(def.getStageOrderNoList());
        }
        QueryStagePlanItemDef stageDef = new QueryStagePlanItemDef();
        stageDef.setStageOrderNoList(stageOrderNoList);
        stageDef.setTimeStart(def.getTimeStart());
        stageDef.setTimeEnd(def.getTimeEnd());
        stageDef.setQueryArchivedData(def.getQueryArchivedData());
        stageDef.setUid(def.getUid());
        final List<RepayApplyStagePlanItemVo> stagePlanItemList =
                stagePlanItemArchiveQueryService.findAllByDef(stageDef, archiveQueryConfig);
        if (CollectionUtils.isEmpty(stagePlanItemList)) {
            return Lists.newArrayList();
        }
        return stagePlanItemList.stream()
                .map(RepayApplyStagePlanItemVo::getRepayApplyNo)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
    }

    /** 仅用于客服管理页面状态模糊匹配(与 RepayApplyServiceImpl.blearMatchStatus 对齐)。 */
    private List<RepayStatus> blearMatchStatus(RepayStatus repayStatus) {
        if (repayStatus == RepayStatus.FAILURE) {
            return Lists.newArrayList(RepayStatus.FAILURE, RepayStatus.INIT_ABORT);
        }
        if (repayStatus == RepayStatus.SUCCESS) {
            return Lists.newArrayList(RepayStatus.SUCCESS, RepayStatus.PART_SUCCESS);
        }
        return EnumUtils.getEnumList(RepayStatus.class).stream()
                .filter(item -> item != RepayStatus.FAILURE
                        && item != RepayStatus.INIT_ABORT
                        && item != RepayStatus.SUCCESS
                        && item != RepayStatus.PART_SUCCESS)
                .collect(Collectors.toList());
    }
}
