package cn.caijiajia.repayengine.repository.impl;

import cn.caijiajia.repayengine.repository.RepayApplyStagePlanItemRepository;
import cn.caijiajia.repayengine.repository.cold.mapper.TRepayApplyStagePlanItemColdMapper;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItemExample;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyStagePlanItemMapper;
import cn.caijiajia.repayengine.repository.query.RepayApplyStagePlanItemQuery;
import cn.caijiajia.repayengine.repository.starrocks.mapper.TRepayApplyStagePlanItemStarRocksMapper;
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
import java.util.stream.Collectors;

/**
 * REQ-34526 RE大表治理：分期计划项归档查询 Repository 实现。
 *
 * 热库走主库 Mapper(TRepayApplyStagePlanItemMapper, XML Example 模式),
 * 冷库走冷 MySQL Mapper(TRepayApplyStagePlanItemColdMapper, 注解式 SQL)。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Slf4j
@Repository
public class RepayApplyStagePlanItemRepositoryImpl implements RepayApplyStagePlanItemRepository {

    @Autowired
    private TRepayApplyStagePlanItemMapper hotMapper;

    @Autowired
    @Qualifier("TRepayApplyStagePlanItemColdMapper")
    private TRepayApplyStagePlanItemColdMapper coldMapper;

    /**
     * StarRocks 还款申请期次计划明细冷数据 Mapper。
     * 使用 required=false 是为了允许未装配 StarRocks 数据源的环境正常启动；
     * 真正切到 StarRocks 查询时，会通过 StarRocksMapperAssert 主动校验并报出明确表名。
     */
    @Autowired(required = false)
    private TRepayApplyStagePlanItemStarRocksMapper starRocksMapper;

    @Override
    public List<TRepayApplyStagePlanItem> findHotPage(RepayApplyStagePlanItemQuery query, int offset, int limit) {
        TRepayApplyStagePlanItemExample example = buildHotExample(query);
        example.setOrderByClause("create_at DESC");
        int pageNum = (limit <= 0) ? 1 : (offset / limit) + 1;
        PageHelper.startPage(pageNum, Math.max(limit, 1), false);
        return hotMapper.selectByExample(example);
    }

    @Override
    public long countHot(RepayApplyStagePlanItemQuery query) {
        return hotMapper.countByExample(buildHotExample(query));
    }

    @Override
    public List<TRepayApplyStagePlanItem> findColdPage(RepayApplyStagePlanItemQuery query, int offset, int limit) {
        return coldMapper.selectPageByCondition(query, offset, limit);
    }

    @Override
    public long countCold(RepayApplyStagePlanItemQuery query) {
        return coldMapper.countByCondition(query);
    }

    /**
     * StarRocks 冷数据分页查询还款申请期次计划明细。
     *
     * @param query  查询条件
     * @param offset 分页偏移量
     * @param limit  分页大小
     * @return 还款申请期次计划明细列表
     */
    @Override
    public List<TRepayApplyStagePlanItem> findStarRocksPage(RepayApplyStagePlanItemQuery query, int offset, int limit) {
        return StarRocksMapperAssert.required(starRocksMapper, "repay_apply_stage_plan_item")
                .selectPageByCondition(query, offset, limit);
    }

    /**
     * StarRocks 冷数据统计还款申请期次计划明细总数。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    @Override
    public long countStarRocks(RepayApplyStagePlanItemQuery query) {
        return StarRocksMapperAssert.required(starRocksMapper, "repay_apply_stage_plan_item")
                .countByCondition(query);
    }

    private TRepayApplyStagePlanItemExample buildHotExample(RepayApplyStagePlanItemQuery query) {
        TRepayApplyStagePlanItemExample example = new TRepayApplyStagePlanItemExample();
        TRepayApplyStagePlanItemExample.Criteria c = example.createCriteria();
        if (query.getRepayApplyNo() != null) {
            c.andRepayApplyNoEqualTo(query.getRepayApplyNo());
        }
        if (CollectionUtils.isNotEmpty(query.getRepayApplyNoList())) {
            c.andRepayApplyNoIn(query.getRepayApplyNoList());
        }
        if (CollectionUtils.isNotEmpty(query.getStageOrderNoList())) {
            c.andStageOrderNoIn(query.getStageOrderNoList());
        }
        if (StringUtils.isNotBlank(query.getUid())) {
            c.andUidEqualTo(query.getUid());
        }
        if (query.getTimeStart() != null) {
            c.andCreateAtGreaterThanOrEqualTo(query.getTimeStart());
        }
        if (query.getTimeEnd() != null) {
            c.andCreateAtLessThanOrEqualTo(query.getTimeEnd());
        }
        return example;
    }

    @Override
    public List<String> findRepayApplyNosFromHot(List<String> stageOrderNoList, Date timeStart, Date timeEnd) {
        if (CollectionUtils.isEmpty(stageOrderNoList)) {
            return java.util.Collections.emptyList();
        }
        TRepayApplyStagePlanItemExample example = new TRepayApplyStagePlanItemExample();
        TRepayApplyStagePlanItemExample.Criteria c = example.createCriteria()
                .andStageOrderNoIn(stageOrderNoList);
        if (timeStart != null) {
            c.andCreateAtGreaterThanOrEqualTo(timeStart);
        }
        if (timeEnd != null) {
            c.andCreateAtLessThanOrEqualTo(timeEnd);
        }
        return hotMapper.selectByExample(example).stream()
                .map(TRepayApplyStagePlanItem::getRepayApplyNo)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<String> findRepayApplyNosFromCold(List<String> stageOrderNoList, String uid, Date timeStart, Date timeEnd) {
        if (CollectionUtils.isEmpty(stageOrderNoList)) {
            return java.util.Collections.emptyList();
        }
        return coldMapper.findRepayApplyNosByStageOrderNo(stageOrderNoList, uid, timeStart, timeEnd);
    }
}
