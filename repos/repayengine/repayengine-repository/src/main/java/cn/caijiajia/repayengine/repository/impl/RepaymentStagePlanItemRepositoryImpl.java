package cn.caijiajia.repayengine.repository.impl;

import cn.caijiajia.repayengine.repository.RepaymentStagePlanItemRepository;
import cn.caijiajia.repayengine.repository.cold.mapper.TRepaymentStagePlanItemColdMapper;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItemExample;
import cn.caijiajia.repayengine.repository.query.RepaymentStagePlanItemQuery;
import cn.caijiajia.repayengine.repository.slaveMapper.TRepaymentStagePlanItemSlaveMapper;
import cn.caijiajia.repayengine.repository.starrocks.mapper.TRepaymentStagePlanItemStarRocksMapper;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：分期计划项归档查询 Repository 实现。
 *
 * 热库走应用从库 Mapper(TRepaymentStagePlanItemSlaveMapper, XML Example 模式),
 * 冷库走冷 MySQL Mapper(TRepaymentStagePlanItemColdMapper, 注解式 SQL)。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
@Slf4j
@Repository
public class RepaymentStagePlanItemRepositoryImpl implements RepaymentStagePlanItemRepository {

    @Autowired
    private TRepaymentStagePlanItemSlaveMapper hotMapper;

    @Autowired
    @Qualifier("TRepaymentStagePlanItemColdMapper")
    private TRepaymentStagePlanItemColdMapper coldMapper;

    /**
     * StarRocks 还款计划明细冷数据 Mapper。
     * 使用 required=false 是为了允许未装配 StarRocks 数据源的环境正常启动；
     * 真正切到 StarRocks 查询时，会通过 StarRocksMapperAssert 主动校验并报出明确表名。
     */
    @Autowired(required = false)
    private TRepaymentStagePlanItemStarRocksMapper starRocksMapper;

    @Override
    public List<TRepaymentStagePlanItem> findHotPage(RepaymentStagePlanItemQuery query, int offset, int limit) {
        TRepaymentStagePlanItemExample example = buildHotExample(query);
        example.setOrderByClause("create_at DESC");
        int pageNum = (limit <= 0) ? 1 : (offset / limit) + 1;
        PageHelper.startPage(pageNum, Math.max(limit, 1), false);
        return hotMapper.selectByExample(example);
    }

    @Override
    public long countHot(RepaymentStagePlanItemQuery query) {
        return hotMapper.countByExample(buildHotExample(query));
    }

    @Override
    public List<TRepaymentStagePlanItem> findColdPage(RepaymentStagePlanItemQuery query, int offset, int limit) {
        return coldMapper.selectPageByCondition(query, offset, limit);
    }

    @Override
    public long countCold(RepaymentStagePlanItemQuery query) {
        return coldMapper.countByCondition(query);
    }

    /**
     * StarRocks 冷数据分页查询还款计划明细。
     *
     * @param query  查询条件
     * @param offset 分页偏移量
     * @param limit  分页大小
     * @return 还款计划明细列表
     */
    @Override
    public List<TRepaymentStagePlanItem> findStarRocksPage(RepaymentStagePlanItemQuery query, int offset, int limit) {
        return StarRocksMapperAssert.required(starRocksMapper, "repayment_stage_plan_item")
                .selectPageByCondition(query, offset, limit);
    }

    /**
     * StarRocks 冷数据统计还款计划明细总数。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    @Override
    public long countStarRocks(RepaymentStagePlanItemQuery query) {
        return StarRocksMapperAssert.required(starRocksMapper, "repayment_stage_plan_item")
                .countByCondition(query);
    }

    @Override
    public List<TRepaymentStagePlanItem> findAllFromHot(List<String> repaymentBillNoList, Date timeStart, Date timeEnd) {
        if (CollectionUtils.isEmpty(repaymentBillNoList)) {
            return Collections.emptyList();
        }
        TRepaymentStagePlanItemExample example = new TRepaymentStagePlanItemExample();
        TRepaymentStagePlanItemExample.Criteria c = example.createCriteria()
                .andRepaymentBillNoIn(repaymentBillNoList);
        if (timeStart != null) {
            c.andCreateAtGreaterThanOrEqualTo(timeStart);
        }
        if (timeEnd != null) {
            c.andCreateAtLessThanOrEqualTo(timeEnd);
        }
        return hotMapper.selectByExample(example);
    }

    /**
     * 热库按 uid 和还款账单号列表查询还款计划明细。
     *
     * @param uid 用户 ID
     * @param repaymentBillNoList 还款账单号列表
     * @return 匹配的还款计划明细列表
     */
    @Override
    public List<TRepaymentStagePlanItem> findAllFromHotByRepaymentBillNos(String uid, List<String> repaymentBillNoList) {
        if (StringUtils.isBlank(uid) || CollectionUtils.isEmpty(repaymentBillNoList)) {
            return Collections.emptyList();
        }
        TRepaymentStagePlanItemExample example = new TRepaymentStagePlanItemExample();
        example.createCriteria()
                .andUidEqualTo(uid)
                .andRepaymentBillNoIn(repaymentBillNoList);
        example.setOrderByClause("create_at DESC");
        return hotMapper.selectByExample(example);
    }

    @Override
    public List<TRepaymentStagePlanItem> findAllFromCold(List<String> repaymentBillNoList, String uid, Date timeStart, Date timeEnd) {
        if (CollectionUtils.isEmpty(repaymentBillNoList)) {
            return Collections.emptyList();
        }
        return coldMapper.selectAllByRepaymentBillNos(repaymentBillNoList, uid, timeStart, timeEnd);
    }

    /**
     * 冷库按 uid、还款账单号列表和创建时间范围查询还款计划明细。
     *
     * @param uid 用户 ID
     * @param repaymentBillNoList 还款账单号列表
     * @param timeStart 创建时间下界（含）
     * @param timeEnd 创建时间上界（含）
     * @return 匹配的还款计划明细列表
     */
    @Override
    public List<TRepaymentStagePlanItem> findAllFromColdByRepaymentBillNos(String uid,
                                                                           List<String> repaymentBillNoList,
                                                                           Date timeStart,
                                                                           Date timeEnd) {
        if (CollectionUtils.isEmpty(repaymentBillNoList)) {
            return Collections.emptyList();
        }
        return coldMapper.selectAllByRepaymentBillNosForEnrich(repaymentBillNoList, uid, timeStart, timeEnd);
    }

    /**
     * StarRocks 按 uid、还款账单号列表和创建时间范围查询还款计划明细。
     *
     * @param uid 用户 ID
     * @param repaymentBillNoList 还款账单号列表
     * @param timeStart 创建时间下界（含）
     * @param timeEnd 创建时间上界（含）
     * @return 匹配的还款计划明细列表
     */
    @Override
    public List<TRepaymentStagePlanItem> findAllFromStarRocksByRepaymentBillNos(String uid,
                                                                                List<String> repaymentBillNoList,
                                                                                Date timeStart,
                                                                                Date timeEnd) {
        if (CollectionUtils.isEmpty(repaymentBillNoList)) {
            return Collections.emptyList();
        }
        return StarRocksMapperAssert.required(starRocksMapper, "repayment_stage_plan_item")
                .selectAllByRepaymentBillNosForEnrich(repaymentBillNoList, uid, timeStart, timeEnd);
    }

    private TRepaymentStagePlanItemExample buildHotExample(RepaymentStagePlanItemQuery query) {
        TRepaymentStagePlanItemExample example = new TRepaymentStagePlanItemExample();
        TRepaymentStagePlanItemExample.Criteria c = example.createCriteria();
        if (query.getRepaymentBillNo() != null) {
            c.andRepaymentBillNoEqualTo(query.getRepaymentBillNo());
        }
        if (CollectionUtils.isNotEmpty(query.getRepaymentBillNoList())) {
            c.andRepaymentBillNoIn(query.getRepaymentBillNoList());
        }
        if (CollectionUtils.isNotEmpty(query.getStageOrderNoList())) {
            c.andStageOrderNoIn(query.getStageOrderNoList());
        }
        if (query.getTimeStart() != null) {
            c.andCreateAtGreaterThanOrEqualTo(query.getTimeStart());
        }
        if (query.getTimeEnd() != null) {
            c.andCreateAtLessThanOrEqualTo(query.getTimeEnd());
        }
        return example;
    }
}
