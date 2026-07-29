package cn.caijiajia.repayengine.repository.impl;

import cn.caijiajia.repayengine.repository.RebateBillRepository;
import cn.caijiajia.repayengine.repository.cold.mapper.TRebateBillColdMapper;
import cn.caijiajia.repayengine.repository.dto.TRebateBill;
import cn.caijiajia.repayengine.repository.dto.TRebateBillExample;
import cn.caijiajia.repayengine.repository.query.RebateBillQuery;
import cn.caijiajia.repayengine.repository.slaveMapper.TRebateBillSlaveMapper;
import cn.caijiajia.repayengine.repository.starrocks.mapper.TRebateBillStarRocksMapper;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * REQ-34526 RE大表治理：优惠券返现单归档查询 Repository 实现。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Slf4j
@Repository
public class RebateBillRepositoryImpl implements RebateBillRepository {

    @Autowired
    private TRebateBillSlaveMapper hotMapper;

    @Autowired
    @Qualifier("TRebateBillColdMapper")
    private TRebateBillColdMapper coldMapper;

    /**
     * StarRocks 优惠返现单冷数据 Mapper。
     * 使用 required=false 是为了允许未装配 StarRocks 数据源的环境正常启动；
     * 真正切到 StarRocks 查询时，会通过 StarRocksMapperAssert 主动校验并报出明确表名。
     */
    @Autowired(required = false)
    private TRebateBillStarRocksMapper starRocksMapper;

    @Override
    public List<TRebateBill> findHotPage(RebateBillQuery query, int offset, int limit) {
        TRebateBillExample example = buildHotExample(query);
        example.setOrderByClause("created_at DESC");
        int pageNum = (limit <= 0) ? 1 : (offset / limit) + 1;
        PageHelper.startPage(pageNum, Math.max(limit, 1), false);
        return hotMapper.selectByExample(example);
    }

    @Override
    public long countHot(RebateBillQuery query) {
        return hotMapper.countByExample(buildHotExample(query));
    }

    @Override
    public List<TRebateBill> findColdPage(RebateBillQuery query, int offset, int limit) {
        return coldMapper.selectPageByCondition(query, offset, limit);
    }

    @Override
    public long countCold(RebateBillQuery query) {
        return coldMapper.countByCondition(query);
    }

    /**
     * StarRocks 冷数据分页查询优惠返现单。
     *
     * @param query  查询条件
     * @param offset 分页偏移量
     * @param limit  分页大小
     * @return 优惠返现单列表
     */
    @Override
    public List<TRebateBill> findStarRocksPage(RebateBillQuery query, int offset, int limit) {
        return StarRocksMapperAssert.required(starRocksMapper, "rebate_bill")
                .selectPageByCondition(query, offset, limit);
    }

    /**
     * StarRocks 冷数据统计优惠返现单总数。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    @Override
    public long countStarRocks(RebateBillQuery query) {
        return StarRocksMapperAssert.required(starRocksMapper, "rebate_bill").countByCondition(query);
    }

    private TRebateBillExample buildHotExample(RebateBillQuery query) {
        TRebateBillExample example = new TRebateBillExample();
        TRebateBillExample.Criteria c = example.createCriteria();
        c.andUidEqualTo(query.getUid());
        if (query.getTimeStart() != null) {
            c.andCreatedAtGreaterThanOrEqualTo(query.getTimeStart());
        }
        if (query.getTimeEnd() != null) {
            c.andCreatedAtLessThanOrEqualTo(query.getTimeEnd());
        }
        if (StringUtils.isNotBlank(query.getStageOrderNo())) {
            c.andStageOrderNoEqualTo(query.getStageOrderNo());
        }
        if (StringUtils.isNotBlank(query.getRepayApplyNo())) {
            c.andRepayApplyNoEqualTo(query.getRepayApplyNo());
        } else if (CollectionUtils.isNotEmpty(query.getRepayApplyNoList())) {
            c.andRepayApplyNoIn(query.getRepayApplyNoList());
        }
        if (StringUtils.isNotBlank(query.getRebateStatus())) {
            c.andRebateStatusEqualTo(query.getRebateStatus());
        }
        if (StringUtils.isNotBlank(query.getRebateBillNo())) {
            c.andRebateBillNoEqualTo(query.getRebateBillNo());
        }
        return example;
    }
}
