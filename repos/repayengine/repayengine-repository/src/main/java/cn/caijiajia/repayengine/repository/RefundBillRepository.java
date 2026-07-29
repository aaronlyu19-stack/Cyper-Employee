package cn.caijiajia.repayengine.repository;

import cn.caijiajia.repayengine.repository.dto.TRefundBill;
import cn.caijiajia.repayengine.repository.query.RefundBillQuery;

import java.util.List;

/**
 * REQ-34526 RE大表治理：提前结清返现单归档查询 Repository。
 *
 * <p>冷热分离设计：热库存放近期数据，冷库存放归档历史数据。
 * 上层 ArchiveQueryService 只感知业务查询语义，不感知数据源分布。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
public interface RefundBillRepository {

    /**
     * 热库分页查询提前结清返现单。
     *
     * @param query  查询条件（repayApplyNo、时间范围等）
     * @param offset 分页偏移量，从 0 开始
     * @param limit  每页条数
     * @return 提前结清返现单列表，无数据时返回空集合
     */
    List<TRefundBill> findHotPage(RefundBillQuery query, int offset, int limit);

    /**
     * 热库统计满足条件的提前结清返现单总数，用于分页总条数计算。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    long countHot(RefundBillQuery query);

    /**
     * 冷库分页查询提前结清返现单。
     *
     * @param query  查询条件（repayApplyNo、时间范围等）
     * @param offset 分页偏移量，从 0 开始
     * @param limit  每页条数
     * @return 提前结清返现单列表，无数据时返回空集合
     */
    List<TRefundBill> findColdPage(RefundBillQuery query, int offset, int limit);

    /**
     * 冷库统计满足条件的提前结清返现单总数，用于分页总条数计算。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    long countCold(RefundBillQuery query);

    /**
     * StarRocks 冷数据分页查询提前结清返现单。
     *
     * @param query  查询条件（uid、时间范围、repayApplyNo 等）
     * @param offset 分页偏移量，从 0 开始
     * @param limit  每页条数
     * @return 提前结清返现单列表，无数据时返回空集合
     */
    List<TRefundBill> findStarRocksPage(RefundBillQuery query, int offset, int limit);

    /**
     * StarRocks 冷数据统计满足条件的提前结清返现单总数。
     *
     * @param query 查询条件（uid、时间范围、repayApplyNo 等）
     * @return 记录总数
     */
    long countStarRocks(RefundBillQuery query);
}
