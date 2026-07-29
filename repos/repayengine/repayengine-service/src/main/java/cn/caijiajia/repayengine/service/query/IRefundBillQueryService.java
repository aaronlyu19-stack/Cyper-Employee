package cn.caijiajia.repayengine.service.query;

import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import cn.caijiajia.repayengine.domain.base.QueryRefundBillDef;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

/**
 * REQ-34526 RE大表治理：提前结清返现单归档查询 Service。
 *
 * <p>负责：
 * <ol>
 *   <li>调用 ArchiveQueryScenarioDecider 决策 hot/cold/merged</li>
 *   <li>并行/串行查询 Repository，按场景合并冷热结果</li>
 *   <li>TRefundBill → RefundBillVo 映射后返回分页结果</li>
 * </ol>
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
public interface IRefundBillQueryService {

    /**
     * 按查询条件分页查询提前结清返现单，自动路由冷热数据源，返回 Vo 分页结果。
     *
     * @param def 查询条件，包含 uid、时间范围、归档策略、分页参数等
     * @return 分页结果，含 {@link RefundBillVo} 列表及总条数
     */
    PagingResult<RefundBillVo> findByDef(QueryRefundBillDef def);

    /**
     * 按查询条件分页查询提前结清返现单，使用指定归档配置路由冷热数据源。
     *
     * @param def 查询条件，包含 uid、时间范围、归档策略、分页参数等
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 分页结果，含 {@link RefundBillVo} 列表及总条数
     */
    PagingResult<RefundBillVo> findByDef(QueryRefundBillDef def, ArchiveQueryConfig archiveQueryConfig);
}
