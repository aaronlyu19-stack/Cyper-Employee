package cn.caijiajia.repayengine.repository.impl;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.repayengine.repository.SoldRepayApplyRepository;
import cn.caijiajia.repayengine.repository.dto.SoldRepaySuccessStatistics;
import cn.caijiajia.repayengine.repository.dto.TSoldRepayApply;
import cn.caijiajia.repayengine.repository.mapper.TSoldRepayApplyMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * 出让订单还款记录 Repository 实现
 *
 * @author Claude Code
 * @date 2026-03-13
 */
@Slf4j
@Repository
public class SoldRepayApplyRepositoryImpl implements SoldRepayApplyRepository {

    @Autowired
    private TSoldRepayApplyMapper soldRepayApplyMapper;

    @Override
    public TSoldRepayApply save(TSoldRepayApply record) {
        soldRepayApplyMapper.save(record);
        return record;
    }

    @Override
    public int updateByPrimaryKey(TSoldRepayApply record) {
        return soldRepayApplyMapper.updateByPrimaryKey(record);
    }

    @Override
    public List<TSoldRepayApply> findByUidAndBizSerial(String uid, String bizSerial) {
        Condition<TSoldRepayApply> condition = new Condition<>(TSoldRepayApply.class);
        condition.and()
                .andEqual(TSoldRepayApply::getUid, uid)
                .andEqual(TSoldRepayApply::getBizSerial, bizSerial)
        ;
        return soldRepayApplyMapper.findAllByCondition(condition);
    }

    @Override
    public List<TSoldRepayApply> findByBizSerial(String bizSerial) {
        Condition<TSoldRepayApply> condition = new Condition<>(TSoldRepayApply.class);
        condition.and()
                .andEqual(TSoldRepayApply::getBizSerial, bizSerial)
        ;
        return soldRepayApplyMapper.findAllByCondition(condition);
    }

    @Override
    public TSoldRepayApply findByUidAndRepayApplyNo(String uid, String repayApplyNo) {
        Condition<TSoldRepayApply> condition = new Condition<>(TSoldRepayApply.class);
        condition.and()
                .andEqual(TSoldRepayApply::getUid, uid)
                .andEqual(TSoldRepayApply::getRepayApplyNo, repayApplyNo)
        ;
        final List<TSoldRepayApply> soldRepayApplyList = soldRepayApplyMapper.findAllByCondition(condition);
        return CollectionUtils.isEmpty(soldRepayApplyList) ? null : soldRepayApplyList.get(0);
    }

    @Override
    public List<TSoldRepayApply> findByUidAndOrderNoList(String uid, List<String> orderNoList) {
        Condition<TSoldRepayApply> condition = new Condition<>(TSoldRepayApply.class);
        condition.and()
                .andEqual(TSoldRepayApply::getUid, uid)
                .andIn(TSoldRepayApply::getOrderNo, orderNoList);
        return soldRepayApplyMapper.findAllByCondition(condition);
    }

    @Override
    public long countByCondition(String uid, String bizSerial, List<String> orderNoList) {
        Condition<TSoldRepayApply> condition = new Condition<>(TSoldRepayApply.class);
        condition.and().andEqual(TSoldRepayApply::getUid, uid);
        if (StringUtils.isNotBlank(bizSerial)) {
            condition.and().andEqual(TSoldRepayApply::getBizSerial, bizSerial);
        }
        if (!CollectionUtils.isEmpty(orderNoList)) {
            condition.and().andIn(TSoldRepayApply::getOrderNo, orderNoList);
        }
        return soldRepayApplyMapper.countByCondition(condition);
    }

    @Override
    public List<TSoldRepayApply> findPageByCondition(String uid, String bizSerial, List<String> orderNoList,
                                                     int offset, int limit) {
        return soldRepayApplyMapper.selectPageByCondition(uid, bizSerial, orderNoList, offset, limit);
    }

    @Override
    public boolean queryAndUpdate(String uid, String bizSerial,
                                  java.util.function.Consumer<TSoldRepayApply> updateFunction) {
        try {
            // 查询最新记录
            List<TSoldRepayApply> recordList = findByUidAndBizSerial(uid, bizSerial);
            if (CollectionUtils.isEmpty(recordList)) {
                log.warn("queryAndUpdate: 未查询到还款记录, uid={}, bizSerial={}", uid, bizSerial);
                return false;
            }

            // 应用更新函数
            TSoldRepayApply latestRecord = recordList.get(0);
            updateFunction.accept(latestRecord);

            // 执行更新
            int rows = updateByPrimaryKey(latestRecord);
            return rows > 0;
        } catch (Exception e) {
            log.error("queryAndUpdate: 查询并更新失败, uid={}, bizSerial={}", uid, bizSerial, e);
            return false;
        }
    }

    @Override
    public boolean updateRecordStatus(String uid, String bizSerial, String status, String statusDesc) {
        int rows = soldRepayApplyMapper.updateStatus(uid, bizSerial, status, statusDesc, new Date());
        return rows > 0;
    }


    @Override
    public boolean updatePaymentSerial(String uid, String bizSerial, String paymentSerial) {
        int rows = soldRepayApplyMapper.updatePaymentSerial(uid, bizSerial, paymentSerial, new Date());
        return rows > 0;
    }

    @Override
    public SoldRepaySuccessStatistics sumSuccessAmountByUidAndOrderNo(String uid, String orderNo) {
        return soldRepayApplyMapper.sumSuccessAmountByUidAndOrderNo(uid, orderNo);
    }
}