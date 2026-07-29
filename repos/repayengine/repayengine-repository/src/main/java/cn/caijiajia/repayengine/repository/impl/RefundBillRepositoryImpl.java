package cn.caijiajia.repayengine.repository.impl;

import cn.caijiajia.repayengine.repository.RefundBillRepository;
import cn.caijiajia.repayengine.repository.cold.mapper.TRefundBillColdMapper;
import cn.caijiajia.repayengine.repository.dto.TRefundBill;
import cn.caijiajia.repayengine.repository.dto.TRefundBillExample;
import cn.caijiajia.repayengine.repository.query.RefundBillQuery;
import cn.caijiajia.repayengine.repository.slaveMapper.TRefundBillSlaveMapper;
import cn.caijiajia.repayengine.repository.starrocks.mapper.TRefundBillStarRocksMapper;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * REQ-34526 RE大表治理：提前结清返现单归档查询 Repository 实现。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Slf4j
@Repository
public class RefundBillRepositoryImpl implements RefundBillRepository {

    @Autowired
    private TRefundBillSlaveMapper hotMapper;

    @Autowired
    @Qualifier("TRefundBillColdMapper")
    private TRefundBillColdMapper coldMapper;

    /**
     * StarRocks 退款单冷数据 Mapper。
     * 使用 required=false 是为了允许未装配 StarRocks 数据源的环境正常启动；
     * 真正切到 StarRocks 查询时，会通过 StarRocksMapperAssert 主动校验并报出明确表名。
     */
    @Autowired(required = false)
    private TRefundBillStarRocksMapper starRocksMapper;

    @Override
    public List<TRefundBill> findHotPage(RefundBillQuery query, int offset, int limit) {
        TRefundBillExample example = buildHotExample(query);
        example.setOrderByClause("create_at DESC");
        int pageNum = (limit <= 0) ? 1 : (offset / limit) + 1;
        PageHelper.startPage(pageNum, Math.max(limit, 1), false);
        return hotMapper.selectByExample(example);
    }

    @Override
    public long countHot(RefundBillQuery query) {
        return hotMapper.countByExample(buildHotExample(query));
    }

    @Override
    public List<TRefundBill> findColdPage(RefundBillQuery query, int offset, int limit) {
        return coldMapper.selectPageByCondition(query, offset, limit);
    }

    @Override
    public long countCold(RefundBillQuery query) {
        return coldMapper.countByCondition(query);
    }

    /**
     * StarRocks 冷数据分页查询退款单。
     *
     * @param query  查询条件
     * @param offset 分页偏移量
     * @param limit  分页大小
     * @return 退款单列表
     */
    @Override
    public List<TRefundBill> findStarRocksPage(RefundBillQuery query, int offset, int limit) {
        return StarRocksMapperAssert.required(starRocksMapper, "refund_bill")
                .selectPageByCondition(query, offset, limit);
    }

    /**
     * StarRocks 冷数据统计退款单总数。
     *
     * @param query 查询条件
     * @return 记录总数
     */
    @Override
    public long countStarRocks(RefundBillQuery query) {
        return StarRocksMapperAssert.required(starRocksMapper, "refund_bill").countByCondition(query);
    }

    private TRefundBillExample buildHotExample(RefundBillQuery query) {
        TRefundBillExample example = new TRefundBillExample();
        TRefundBillExample.Criteria c = example.createCriteria();
        c.andUidEqualTo(query.getUid());
        if (query.getTimeStart() != null) {
            c.andCreateAtGreaterThanOrEqualTo(query.getTimeStart());
        }
        if (query.getTimeEnd() != null) {
            c.andCreateAtLessThanOrEqualTo(query.getTimeEnd());
        }
        if (query.getRefundSubmitDatetimeStart() != null) {
            c.andRefundSubmitDatetimeGreaterThanOrEqualTo(query.getRefundSubmitDatetimeStart());
        }
        if (query.getRefundSubmitDatetimeEnd() != null) {
            c.andRefundSubmitDatetimeLessThanOrEqualTo(query.getRefundSubmitDatetimeEnd());
        }
        if (StringUtils.isNotBlank(query.getStageOrderNo())) {
            c.andStageOrderNoEqualTo(query.getStageOrderNo());
        }
        if (StringUtils.isNotBlank(query.getRepayApplyNo())) {
            c.andRepayApplyNoEqualTo(query.getRepayApplyNo());
        } else if (CollectionUtils.isNotEmpty(query.getRepayApplyNoList())) {
            c.andRepayApplyNoIn(query.getRepayApplyNoList());
        }
        if (StringUtils.isNotBlank(query.getRefundStatus())) {
            c.andRefundStatusEqualTo(query.getRefundStatus());
        }
        if (StringUtils.isNotBlank(query.getRefundBillNo())) {
            c.andRefundBillNoEqualTo(query.getRefundBillNo());
        }
        if (StringUtils.isNotBlank(query.getRefundType())) {
            c.andRefundTypeEqualTo(query.getRefundType());
        }
        return example;
    }
}
