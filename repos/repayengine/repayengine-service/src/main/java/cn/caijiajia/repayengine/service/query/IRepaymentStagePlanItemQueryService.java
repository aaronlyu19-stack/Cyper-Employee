package cn.caijiajia.repayengine.service.query;

import cn.caijiajia.repayengine.common.vo.RepaymentStagePlanItemArchiveVo;
import cn.caijiajia.repayengine.domain.base.QueryRepaymentStagePlanItemDef;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

import java.util.List;

/**
 * REQ-34526 RE大表治理：分期计划项归档查询 Service。
 *
 * <p>负责：
 * <ol>
 *   <li>调用 ArchiveQueryScenarioDecider 决策 hot/cold/merged</li>
 *   <li>并行/串行查询 Repository，按场景合并冷热结果</li>
 *   <li>TRepaymentStagePlanItem → StagePlanItemArchiveVo 映射后返回分页结果</li>
 * </ol>
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
public interface IRepaymentStagePlanItemQueryService {

    /**
     * 按查询条件分页查询分期计划项，自动路由冷热数据源，返回 Vo 分页结果。
     *
     * @param def 查询条件，包含 repaymentBillNo、时间范围、归档策略、分页参数等
     * @return 分页结果，含 {@link RepaymentStagePlanItemArchiveVo} 列表及总条数
     */
    PagingResult<RepaymentStagePlanItemArchiveVo> findByDef(QueryRepaymentStagePlanItemDef def);

    /**
     * 按查询条件分页查询分期计划项，使用指定归档配置路由冷热数据源。
     *
     * @param def 查询条件，包含 repaymentBillNo、时间范围、归档策略、分页参数等
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 分页结果，含 {@link RepaymentStagePlanItemArchiveVo} 列表及总条数
     */
    PagingResult<RepaymentStagePlanItemArchiveVo> findByDef(QueryRepaymentStagePlanItemDef def, ArchiveQueryConfig archiveQueryConfig);

    /**
     * 按 repaymentBillNo 列表冷热并行全量查询分期计划项，合并去重后返回。
     *
     * @param def 查询条件，包含 repaymentBillNo、时间范围、归档策略、分页参数等
     * @return 合并去重后的分期计划项视图对象列表
     */
    List<RepaymentStagePlanItemArchiveVo> findAllByDef(QueryRepaymentStagePlanItemDef def);

    /**
     * 按 repaymentBillNo 列表冷热并行全量查询分期计划项，使用指定归档配置路由冷热数据源。
     *
     * @param def 查询条件，包含 repaymentBillNo、时间范围、归档策略、分页参数等
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 合并去重后的分期计划项视图对象列表
     */
    List<RepaymentStagePlanItemArchiveVo> findAllByDef(QueryRepaymentStagePlanItemDef def,
                                                       ArchiveQueryConfig archiveQueryConfig);

    /**
     * 按 uid + repaymentBillNo 列表精确查询分期计划项，用于扣款单返回字段补充。
     * 该方法不使用主单 timeStart/timeEnd 过滤明细表 create_at。
     *
     * @param uid 用户 ID
     * @param repaymentBillNoList 还款账单号列表
     * @param queryArchivedData 是否需要查询归档数据
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 合并去重后的分期计划项视图对象列表
     */
    List<RepaymentStagePlanItemArchiveVo> findByRepaymentBillNosForEnrich(String uid,
                                                                          List<String> repaymentBillNoList,
                                                                          Boolean queryArchivedData,
                                                                          ArchiveQueryConfig archiveQueryConfig);
}
