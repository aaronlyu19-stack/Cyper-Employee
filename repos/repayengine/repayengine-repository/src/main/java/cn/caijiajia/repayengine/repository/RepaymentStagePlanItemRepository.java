package cn.caijiajia.repayengine.repository;

import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.query.RepaymentStagePlanItemQuery;

import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：分期计划项归档查询 Repository。
 *
 * <p>冷热分离设计：热库存放近期数据，冷库存放归档历史数据。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
public interface RepaymentStagePlanItemRepository {

    /**
     * 热库分页查询分期计划项。
     *
     * @param query  查询条件
     * @param offset 分页偏移量，从 0 开始
     * @param limit  每页条数
     * @return 分期计划项列表，无数据时返回空集合
     */
    List<TRepaymentStagePlanItem> findHotPage(RepaymentStagePlanItemQuery query, int offset, int limit);

    /**
     * 热库统计满足条件的分期计划项总数。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    long countHot(RepaymentStagePlanItemQuery query);

    /**
     * 冷库分页查询分期计划项。
     *
     * @param query  查询条件
     * @param offset 分页偏移量，从 0 开始
     * @param limit  每页条数
     * @return 分期计划项列表，无数据时返回空集合
     */
    List<TRepaymentStagePlanItem> findColdPage(RepaymentStagePlanItemQuery query, int offset, int limit);

    /**
     * 冷库统计满足条件的分期计划项总数。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    long countCold(RepaymentStagePlanItemQuery query);

    /**
     * StarRocks 冷数据分页查询分期计划项。
     *
     * @param query  查询条件（uid、时间范围、repaymentBillNo 等）
     * @param offset 分页偏移量，从 0 开始
     * @param limit  每页条数
     * @return 分期计划项列表，无数据时返回空集合
     */
    List<TRepaymentStagePlanItem> findStarRocksPage(RepaymentStagePlanItemQuery query, int offset, int limit);

    /**
     * StarRocks 冷数据统计满足条件的分期计划项总数。
     *
     * @param query 查询条件（uid、时间范围、repaymentBillNo 等）
     * @return 记录总数
     */
    long countStarRocks(RepaymentStagePlanItemQuery query);

    /**
     * 热库按 repaymentBillNo 列表全量查询（不分页）。
     *
     * @param repaymentBillNoList 还款账单号列表，不可为空
     * @param timeStart           创建时间下界（含）
     * @param timeEnd             创建时间上界（含）
     * @return 匹配的分期计划项列表
     */
    List<TRepaymentStagePlanItem> findAllFromHot(List<String> repaymentBillNoList, Date timeStart, Date timeEnd);

    /**
     * 热库按 uid + repaymentBillNo 列表精确查询（不按 create_at 过滤）。
     *
     * @param uid                 用户 ID
     * @param repaymentBillNoList 还款账单号列表，不可为空
     * @return 匹配的分期计划项列表
     */
    List<TRepaymentStagePlanItem> findAllFromHotByRepaymentBillNos(String uid, List<String> repaymentBillNoList);

    /**
     * 冷库按 repaymentBillNo 列表全量查询（不分页）。
     *
     * @param repaymentBillNoList 还款账单号列表，不可为空
     * @param uid                 用户 ID，不可为空
     * @param timeStart           创建时间下界（含）
     * @param timeEnd             创建时间上界（含）
     * @return 匹配的分期计划项列表
     */
    List<TRepaymentStagePlanItem> findAllFromCold(List<String> repaymentBillNoList, String uid, Date timeStart, Date timeEnd);

    /**
     * 冷库按 uid + repaymentBillNo 列表 + create_at 范围精确查询。
     *
     * @param uid                 用户 ID，不可为空
     * @param repaymentBillNoList 还款账单号列表，不可为空
     * @param timeStart           创建时间下界（含），不可为空
     * @param timeEnd             创建时间上界（含），不可为空
     * @return 匹配的分期计划项列表
     */
    List<TRepaymentStagePlanItem> findAllFromColdByRepaymentBillNos(String uid,
                                                                    List<String> repaymentBillNoList,
                                                                    Date timeStart,
                                                                    Date timeEnd);

    /**
     * StarRocks 按 uid + repaymentBillNo 列表 + create_at 范围精确查询。
     *
     * @param uid                 用户 ID，不可为空
     * @param repaymentBillNoList 还款账单号列表，不可为空
     * @param timeStart           创建时间下界（含），不可为空
     * @param timeEnd             创建时间上界（含），不可为空
     * @return 匹配的分期计划项列表
     */
    List<TRepaymentStagePlanItem> findAllFromStarRocksByRepaymentBillNos(String uid,
                                                                         List<String> repaymentBillNoList,
                                                                         Date timeStart,
                                                                         Date timeEnd);
}
