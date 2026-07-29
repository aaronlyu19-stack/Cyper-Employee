package cn.caijiajia.repayengine.repository.impl;

import cn.caijiajia.repayengine.repository.DeductBillRepository;
import cn.caijiajia.repayengine.repository.cold.mapper.TDeductBillColdMapper;
import cn.caijiajia.repayengine.repository.dto.TDeductBill;
import cn.caijiajia.repayengine.repository.dto.TDeductBillExample;
import cn.caijiajia.repayengine.repository.query.DeductBillQuery;
import cn.caijiajia.repayengine.repository.slaveMapper.TDeductBillSlaveMapper;
import cn.caijiajia.repayengine.repository.starrocks.mapper.TDeductBillStarRocksMapper;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * REQ-34526 RE大表治理：扣款单归档查询 Repository 实现。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Slf4j
@Repository
public class DeductBillRepositoryImpl implements DeductBillRepository {

    @Autowired
    private TDeductBillSlaveMapper hotMapper;

    @Autowired
    @Qualifier("TDeductBillColdMapper")
    private TDeductBillColdMapper coldMapper;

    /**
     * StarRocks 扣款单冷数据 Mapper。
     * 使用 required=false 是为了允许未装配 StarRocks 数据源的环境正常启动；
     * 真正切到 StarRocks 查询时，会通过 StarRocksMapperAssert 主动校验并报出明确表名。
     */
    @Autowired(required = false)
    private TDeductBillStarRocksMapper starRocksMapper;

    @Override
    public List<TDeductBill> findHotPage(DeductBillQuery query, int offset, int limit) {
        TDeductBillExample example = buildHotExample(query);
        example.setOrderByClause("create_at DESC");
        int pageNum = (limit <= 0) ? 1 : (offset / limit) + 1;
        PageHelper.startPage(pageNum, Math.max(limit, 1), false);
        return hotMapper.selectByExample(example);
    }

    @Override
    public long countHot(DeductBillQuery query) {
        TDeductBillExample example = buildHotExample(query);
        return hotMapper.countByExample(example);
    }

    @Override
    public List<TDeductBill> findColdPage(DeductBillQuery query, int offset, int limit) {
        return coldMapper.selectPageByCondition(query, offset, limit);
    }

    @Override
    public long countCold(DeductBillQuery query) {
        return coldMapper.countByCondition(query);
    }

    /**
     * StarRocks 冷数据分页查询扣款单。
     *
     * @param query  查询条件
     * @param offset 分页偏移量
     * @param limit  分页大小
     * @return 扣款单列表
     */
    @Override
    public List<TDeductBill> findStarRocksPage(DeductBillQuery query, int offset, int limit) {
        return StarRocksMapperAssert.required(starRocksMapper, "deduct_bill")
                .selectPageByCondition(query, offset, limit);
    }

    /**
     * StarRocks 冷数据统计扣款单总数。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    @Override
    public long countStarRocks(DeductBillQuery query) {
        return StarRocksMapperAssert.required(starRocksMapper, "deduct_bill").countByCondition(query);
    }

    private TDeductBillExample buildHotExample(DeductBillQuery query) {
        TDeductBillExample example = new TDeductBillExample();
        TDeductBillExample.Criteria c = example.createCriteria();
        if (StringUtils.isNotBlank(query.getUid())) {
            c.andUidEqualTo(query.getUid());
        }
        if (query.getTimeStart() != null) {
            c.andCreateAtGreaterThanOrEqualTo(query.getTimeStart());
        }
        if (query.getTimeEnd() != null) {
            c.andCreateAtLessThanOrEqualTo(query.getTimeEnd());
        }
        if (StringUtils.isNotBlank(query.getRepayApplyNo())) {
            c.andRepayApplyNoEqualTo(query.getRepayApplyNo());
        } else if (CollectionUtils.isNotEmpty(query.getRepayApplyNoList())) {
            c.andRepayApplyNoIn(query.getRepayApplyNoList());
        }
        return example;
    }
}
