package cn.caijiajia.accountingoperation.repository;

import cn.caijiajia.accountingoperation.bo.remittance.RemittanceOrderInfoPending;
import cn.caijiajia.accountingoperation.domain.TRemittanceOrderInfoPending;
import cn.caijiajia.accountingoperation.domain.TRemittanceOrderInfoPendingExample;
import cn.caijiajia.accountingoperation.mapper.TRemittanceOrderInfoPendingMapper;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * date 2019/8/21
 * time 下午8:02
 *
 * @author lilongsheng
 */
@Repository
public class RemittanceOrderInfoPendingRepository {
    @Autowired
    private TRemittanceOrderInfoPendingMapper remittanceOrderInfoPendingMapper;

    public void batchInsertRecord(List<RemittanceOrderInfoPending> remittanceOrderInfoPendings) {
        remittanceOrderInfoPendingMapper.batchInsertRecord(remittanceOrderInfoPendings);

    }

    public List<RemittanceOrderInfoPending> queryRecordByBizSerialAndStatus(String bizSerial, List<String> pendingStatuList) {
        TRemittanceOrderInfoPendingExample example = new TRemittanceOrderInfoPendingExample();
        TRemittanceOrderInfoPendingExample.Criteria criteria = example.createCriteria();
        criteria.andBizSerialEqualTo(bizSerial);
        if (CollectionUtils.isNotEmpty(pendingStatuList)) {
            criteria.andStatusIn(pendingStatuList);
        }
        List<TRemittanceOrderInfoPending> tRemittanceOrderInfoPendings = remittanceOrderInfoPendingMapper.selectByExample(example);
        return transToDto(tRemittanceOrderInfoPendings);
    }

    private List<RemittanceOrderInfoPending> transToDto(List<TRemittanceOrderInfoPending> tRemittanceOrderInfoPendings) {
        List<RemittanceOrderInfoPending> remittanceOrderInfoPendings = Lists.newArrayList();
        if (CollectionUtils.isEmpty(tRemittanceOrderInfoPendings)) {
            return Collections.emptyList();
        }
        tRemittanceOrderInfoPendings.forEach(v -> {
            RemittanceOrderInfoPending remittanceOrderInfoPending = new RemittanceOrderInfoPending();
            BeanUtils.copyProperties(v, remittanceOrderInfoPending);
            remittanceOrderInfoPendings.add(remittanceOrderInfoPending);
        });
        return remittanceOrderInfoPendings;

    }

    public void batchUpdateWithSerialsAndStatus(List<String> serials, Set<String> sourceStatus, String targetStatus) {
        remittanceOrderInfoPendingMapper.batchUpdateWithSerialsAndStatus(serials, sourceStatus, targetStatus);
    }

    public void batchUpdateWithBizSerialsAndStatus(String bizSerial, Set<String> sourceStatus, String targetStatus) {
        remittanceOrderInfoPendingMapper.batchUpdateWithBizSerialsAndStatus(bizSerial, sourceStatus, targetStatus);

    }

    public List<RemittanceOrderInfoPending> queryRecordWithSerialAndStatus(String bizSerial, List<String> serials, String pendingStatus) {
        TRemittanceOrderInfoPendingExample example = new TRemittanceOrderInfoPendingExample();
        TRemittanceOrderInfoPendingExample.Criteria criteria = example.createCriteria();
        criteria.andBizSerialEqualTo(bizSerial);
        if (StringUtils.isNotBlank(pendingStatus)) {
            criteria.andStatusEqualTo(pendingStatus);
        }
        if (CollectionUtils.isNotEmpty(serials)) {
            criteria.andSerialIn(serials);
        }
        List<TRemittanceOrderInfoPending> tRemittanceOrderInfoPendings = remittanceOrderInfoPendingMapper.selectByExample(example);
        return transToDto(tRemittanceOrderInfoPendings);
    }

    public Integer countByExample(String bizSerial, List<String> statusList) {
        TRemittanceOrderInfoPendingExample example = new TRemittanceOrderInfoPendingExample();
        TRemittanceOrderInfoPendingExample.Criteria criteria = example.createCriteria();
        criteria.andBizSerialEqualTo(bizSerial);
        if (CollectionUtils.isNotEmpty(statusList)) {
            criteria.andStatusIn(statusList);
        }
        return remittanceOrderInfoPendingMapper.countByExample(example);
    }
}
