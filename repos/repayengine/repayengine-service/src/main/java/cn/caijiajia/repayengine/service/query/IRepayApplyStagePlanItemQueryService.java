package cn.caijiajia.repayengine.service.query;

import cn.caijiajia.repayengine.common.vo.RepayApplyStagePlanItemVo;
import cn.caijiajia.repayengine.domain.base.QueryStagePlanItemDef;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

import java.util.List;

/**
 * REQ-34526 RE大表治理：还款申请分期计划项归档查询 Service。
 *
 * <p>自动路由冷热数据源：
 * <ul>
 *   <li>热数据（HOT_ONLY）：仅查活跃库</li>
 *   <li>冷数据（COLD_ONLY）：仅查归档库</li>
 *   <li>合并（MERGED）：并行查询冷热库，按 createAt 降序合并后分页</li>
 * </ul>
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
public interface IRepayApplyStagePlanItemQueryService {

    /**
     * 按条件分页查询还款申请分期计划项，自动路由冷热数据源。
     *
     * @param def 查询条件，包含 repayApplyNo / repayApplyNoList / stageOrderNoList、时间范围、归档策略、分页参数
     * @return 分页结果，含 {@link RepayApplyStagePlanItemVo} 列表及总条数
     */
    PagingResult<RepayApplyStagePlanItemVo> findByDef(QueryStagePlanItemDef def);

    /**
     * 按条件分页查询还款申请分期计划项，使用指定归档配置路由冷热数据源。
     *
     * @param def 查询条件，包含 repayApplyNo / repayApplyNoList / stageOrderNoList、时间范围、归档策略、分页参数
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 分页结果，含 {@link RepayApplyStagePlanItemVo} 列表及总条数
     */
    PagingResult<RepayApplyStagePlanItemVo> findByDef(QueryStagePlanItemDef def, ArchiveQueryConfig archiveQueryConfig);

    /**
     * 按条件查询全量还款申请分期计划项（不分页），自动路由冷热数据源。
     *
     * <p>适用于需要全量数据的场景，如通过 stageOrderNoList 反查 repayApplyNo 列表。
     * 调用方需注意数据量，避免一次性拉取过多记录。
     *
     * @param def 查询条件，包含 repayApplyNo / repayApplyNoList / stageOrderNoList、时间范围、归档策略
     * @return 全量分期计划项列表，无结果时返回空列表
     */
    List<RepayApplyStagePlanItemVo> findAllByDef(QueryStagePlanItemDef def);

    /**
     * 按条件查询全量还款申请分期计划项，使用指定归档配置路由冷热数据源。
     *
     * @param def 查询条件，包含 repayApplyNo / repayApplyNoList / stageOrderNoList、时间范围、归档策略
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 全量分期计划项列表，无结果时返回空列表
     */
    List<RepayApplyStagePlanItemVo> findAllByDef(QueryStagePlanItemDef def, ArchiveQueryConfig archiveQueryConfig);
}
