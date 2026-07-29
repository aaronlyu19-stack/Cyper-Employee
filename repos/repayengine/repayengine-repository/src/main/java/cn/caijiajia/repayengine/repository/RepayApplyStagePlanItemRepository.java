package cn.caijiajia.repayengine.repository;

import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengine.repository.query.RepayApplyStagePlanItemQuery;

import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：分期计划项归档查询 Repository。
 *
 * <p>冷热分离设计：热库存放近期数据，冷库存放归档历史数据。
 * 合并原 stageOrderNo 反查能力与分页查询能力为统一接口，
 * 上层 Service 根据查询时间范围决策路由策略（热库/冷库/合并）。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
public interface RepayApplyStagePlanItemRepository {

    /**
     * 热库分页查询分期计划项。
     *
     * @param query  查询条件（repayApplyNo、时间范围等）
     * @param offset 分页偏移量，从 0 开始
     * @param limit  每页条数
     * @return 分期计划项列表，无数据时返回空集合
     */
    List<TRepayApplyStagePlanItem> findHotPage(RepayApplyStagePlanItemQuery query, int offset, int limit);

    /**
     * 热库统计满足条件的分期计划项总数，用于分页总条数计算。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    long countHot(RepayApplyStagePlanItemQuery query);

    /**
     * 冷库分页查询分期计划项。
     *
     * @param query  查询条件（repayApplyNo、时间范围等）
     * @param offset 分页偏移量，从 0 开始
     * @param limit  每页条数
     * @return 分期计划项列表，无数据时返回空集合
     */
    List<TRepayApplyStagePlanItem> findColdPage(RepayApplyStagePlanItemQuery query, int offset, int limit);

    /**
     * 冷库统计满足条件的分期计划项总数，用于分页总条数计算。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    long countCold(RepayApplyStagePlanItemQuery query);

    /**
     * StarRocks 冷数据分页查询分期计划项。
     *
     * @param query  查询条件（uid、时间范围、repayApplyNo 等）
     * @param offset 分页偏移量，从 0 开始
     * @param limit  每页条数
     * @return 分期计划项列表，无数据时返回空集合
     */
    List<TRepayApplyStagePlanItem> findStarRocksPage(RepayApplyStagePlanItemQuery query, int offset, int limit);

    /**
     * StarRocks 冷数据统计满足条件的分期计划项总数。
     *
     * @param query 查询条件（uid、时间范围、repayApplyNo 等）
     * @return 记录总数
     */
    long countStarRocks(RepayApplyStagePlanItemQuery query);

    /**
     * 热库按 stageOrderNo 反查 repayApplyNo 列表（去重）。
     *
     * <p>用于以分期订单号为入参的反向关联查询，时间范围用于缩小扫描范围、提升查询效率。
     *
     * @param stageOrderNoList 分期订单号列表，不可为空
     * @param timeStart        创建时间下界（含）
     * @param timeEnd          创建时间上界（含）
     * @return 去重后的还款申请号列表
     */
    List<String> findRepayApplyNosFromHot(List<String> stageOrderNoList, Date timeStart, Date timeEnd);

    /**
     * 冷库按 stageOrderNo 反查 repayApplyNo 列表（去重）。
     *
     * <p>用于以分期订单号为入参的反向关联查询，时间范围用于缩小扫描范围、提升查询效率。
     *
     * @param stageOrderNoList 分期订单号列表，不可为空
     * @param uid              用户 ID，不可为空
     * @param timeStart        创建时间下界（含）
     * @param timeEnd          创建时间上界（含）
     * @return 去重后的还款申请号列表
     */
    List<String> findRepayApplyNosFromCold(List<String> stageOrderNoList, String uid, Date timeStart, Date timeEnd);
}
