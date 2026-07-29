package cn.caijiajia.repayengine.repository;

import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.query.RepayApplyQuery;

import java.util.List;

/**
 * REQ-34526 RE大表治理：还款申请记录归档查询 Repository。
 *
 * <p>封装热库（MySQL 从库）与冷库（MySQL）的数据访问路由，
 * 上层 ArchiveQueryService 只感知业务查询语义，不感知数据源分布。
 *
 * <p>查询条件与原 RepayApplyServiceImpl.getByDef 对齐（不含 HBase 分支）。
 * stageOrderNo/stageOrderNoList 非 t_repay_apply 字段，由上层通过
 * RepayApplyStagePlanItemArchiveRepository 冷热合并反查后，
 * 写入 {@link RepayApplyQuery#getRepayApplyNoList()} 再传入本 Repository。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
public interface RepayApplyRepository {

    /**
     * 热库分页查询还款申请记录。
     *
     * @param query  查询条件（repayApplyNo、bizType、时间范围等）
     * @param offset 分页偏移量，从 0 开始
     * @param limit  每页条数
     * @return 还款申请列表，无数据时返回空集合
     */
    List<TRepayApply> findHotPage(RepayApplyQuery query, int offset, int limit);

    /**
     * 热库统计满足条件的还款申请总数，用于分页总条数计算。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    long countHot(RepayApplyQuery query);

    /**
     * 冷库分页查询还款申请记录。
     *
     * @param query  查询条件（repayApplyNo、bizType、时间范围等）
     * @param offset 分页偏移量，从 0 开始
     * @param limit  每页条数
     * @return 还款申请列表，无数据时返回空集合
     */
    List<TRepayApply> findColdPage(RepayApplyQuery query, int offset, int limit);

    /**
     * 冷库统计满足条件的还款申请总数，用于分页总条数计算。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    long countCold(RepayApplyQuery query);

    /**
     * StarRocks 冷数据分页查询还款申请记录。
     *
     * @param query  查询条件（uid、时间范围、repayApplyNo 等）
     * @param offset 分页偏移量，从 0 开始
     * @param limit  每页条数
     * @return 还款申请列表，无数据时返回空集合
     */
    List<TRepayApply> findStarRocksPage(RepayApplyQuery query, int offset, int limit);

    /**
     * StarRocks 冷数据统计满足条件的还款申请总数。
     *
     * @param query 查询条件（uid、时间范围、repayApplyNo 等）
     * @return 记录总数
     */
    long countStarRocks(RepayApplyQuery query);
}
