package cn.caijiajia.repayengine.repository.impl;

import cn.caijiajia.repayengine.repository.RepayApplyRepository;
import cn.caijiajia.repayengine.repository.cold.mapper.TRepayApplyColdMapper;
import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyExample;
import cn.caijiajia.repayengine.repository.query.RepayApplyQuery;
import cn.caijiajia.repayengine.repository.slaveMapper.TRepayApplySlaveMapper;
import cn.caijiajia.repayengine.repository.starrocks.mapper.TRepayApplyStarRocksMapper;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

/**
 * REQ-34526 RE大表治理:还款申请记录归档查询 Repository 实现。
 * <p>
 * 热库走从库 Mapper(TRepayApplySlaveMapper,XML Example 模式),
 * 冷库走冷 MySQL Mapper(TRepayApplyColdMapper,注解式 SQL)。
 * <p>
 * 查询条件与 RepayApplyServiceImpl.getByDef 对齐(不含 HBase 分支),
 * blearMatch、stageOrderNo 反查等语义由上层 Service 处理后通过
 * {@link RepayApplyQuery} 传入。各字段均"有则查、无则跳过"。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Slf4j
@Repository
public class RepayApplyRepositoryImpl implements RepayApplyRepository {

    @Autowired
    private TRepayApplySlaveMapper hotMapper;

    @Autowired
    @Qualifier("TRepayApplyColdMapper")
    private TRepayApplyColdMapper coldMapper;

    /**
     * StarRocks 还款申请冷数据 Mapper。
     * 使用 required=false 是为了允许未装配 StarRocks 数据源的环境正常启动；
     * 真正切到 StarRocks 查询时，会通过 StarRocksMapperAssert 主动校验并报出明确表名。
     */
    @Autowired(required = false)
    private TRepayApplyStarRocksMapper starRocksMapper;

    @Override
    public List<TRepayApply> findHotPage(RepayApplyQuery query, int offset, int limit) {
        if (matchNone(query)) {
            return Collections.emptyList();
        }
        TRepayApplyExample example = buildHotExample(query);
        example.setOrderByClause("create_at DESC");
        int pageNum = (limit <= 0) ? 1 : (offset / limit) + 1;
        PageHelper.startPage(pageNum, Math.max(limit, 1), false);
        return hotMapper.selectByExample(example);
    }

    @Override
    public long countHot(RepayApplyQuery query) {
        if (matchNone(query)) {
            return 0L;
        }
        return hotMapper.countByExample(buildHotExample(query));
    }

    @Override
    public List<TRepayApply> findColdPage(RepayApplyQuery query, int offset, int limit) {
        if (matchNone(query)) {
            return Collections.emptyList();
        }
        return coldMapper.selectPageByCondition(query, offset, limit);
    }

    @Override
    public long countCold(RepayApplyQuery query) {
        if (matchNone(query)) {
            return 0L;
        }
        return coldMapper.countByCondition(query);
    }

    /**
     * StarRocks 冷数据分页查询还款申请记录。
     *
     * @param query  查询条件
     * @param offset 分页偏移量
     * @param limit  分页大小
     * @return 还款申请记录列表
     */
    @Override
    public List<TRepayApply> findStarRocksPage(RepayApplyQuery query, int offset, int limit) {
        if (matchNone(query)) {
            return Collections.emptyList();
        }
        return StarRocksMapperAssert.required(starRocksMapper, "repay_apply")
                .selectPageByCondition(query, offset, limit);
    }

    /**
     * StarRocks 冷数据统计还款申请记录总数。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    @Override
    public long countStarRocks(RepayApplyQuery query) {
        if (matchNone(query)) {
            return 0L;
        }
        return StarRocksMapperAssert.required(starRocksMapper, "repay_apply").countByCondition(query);
    }

    private boolean matchNone(RepayApplyQuery query) {
        return query != null && Boolean.TRUE.equals(query.getMatchNone());
    }

    private TRepayApplyExample buildHotExample(RepayApplyQuery query) {
        TRepayApplyExample example = new TRepayApplyExample();
        TRepayApplyExample.Criteria c = example.createCriteria().andUidEqualTo(query.getUid());
        if (query.getLastId() != null && query.getLastId() > 0) {
            c.andIdLessThan(query.getLastId());
        }
        if (query.getTimeStart() != null && query.getTimeEnd() != null) {
            c.andCreateAtBetween(query.getTimeStart(), query.getTimeEnd());
        }
        if (CollectionUtils.isNotEmpty(query.getRepayTypeList())) {
            c.andRepayTypeIn(query.getRepayTypeList());
        }
        if (CollectionUtils.isNotEmpty(query.getRepayStatusList())) {
            c.andRepayStatusIn(query.getRepayStatusList());
        }
        if (CollectionUtils.isNotEmpty(query.getRepayWayList())) {
            c.andRepayWayIn(query.getRepayWayList());
        }
        if (CollectionUtils.isNotEmpty(query.getRequestSourceList())) {
            c.andRequestSourceIn(query.getRequestSourceList());
        }
        if (CollectionUtils.isNotEmpty(query.getUnRequestSourceList())) {
            c.andRequestSourceNotIn(query.getUnRequestSourceList());
        }
        if (CollectionUtils.isNotEmpty(query.getRepayApplyNoList())) {
            c.andRepayApplyNoIn(query.getRepayApplyNoList());
        }
        return example;
    }
}
