package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import com.google.common.base.Strings;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2020-12-25.
 */
@Service
public class RepayDetailLogService extends BaseDbService {

    @Autowired
    private RepayDetailLogMapper repayDetailLogMapper;

    /**
     * 通过id查
     * @param id
     * @return
     */
    public RepayDetailLog getRepayDetailLogById(Long id) {
        if (Strings.isNullOrEmpty(String.valueOf(id))) {
            return null;
        }
        RepayDetailLogExample repayDetailLogExample = getRepayDetailLogExample(id);
        return getRepayDetailLogByExample(repayDetailLogExample);


    }

    public RepayDetailLogExample getRepayDetailLogExample(Long id) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andIdEqualTo(id);
        return repayDetailLogExample;

    }

    private RepayDetailLog getRepayDetailLogByExample(RepayDetailLogExample repayDetailLogExample) {
        List<RepayDetailLog> RepayDetailLogs = repayDetailLogMapper.selectByExample(repayDetailLogExample);
        if (CollectionUtils.isEmpty(RepayDetailLogs)) {
            return null;
        } else {
            return RepayDetailLogs.get(0);
        }
    }

    public List<RepayDetailLogWithBLOBs> getRepayDetailLogListByExample(RepayDetailLogExample repayDetailLogExample) {
        List<RepayDetailLogWithBLOBs> repayDetailLogs = repayDetailLogMapper.selectByExampleWithBLOBs(repayDetailLogExample);
        if (CollectionUtils.isEmpty(repayDetailLogs)) {
            return null;
        } else {
            return repayDetailLogs;
        }
    }

    public List<RepayDetailLog> queryRepayDetailLogById(Long id) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andIdEqualTo(id);
        return repayDetailLogMapper.selectByExample(repayDetailLogExample);
    }

    public List<RepayDetailLog> queryRepayDetailLogByOrderNoAndStageNo(String orderNo, Integer stageNo) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andStageOrderNoEqualTo(orderNo).andStageNoEqualTo(stageNo);
        return repayDetailLogMapper.selectByExample(repayDetailLogExample);
    }

    public List<RepayDetailLog> queryRepayDetailByCreatedAt(Date execDt) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andCreatedAtBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate());
        return repayDetailLogMapper.selectByExample(repayDetailLogExample);
    }

    public List<RepayDetailLogWithBLOBs> queryBlobByCreatedAt(Date execDt) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andCreatedAtBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate());
        return repayDetailLogMapper.selectByExampleWithBLOBs(repayDetailLogExample);
    }

    public RepayDetailLog queryRepayDetailByIncomeSerialAndStageNo(String incomeSerial, Integer stageNo) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andIncomeSerialEqualTo(incomeSerial).andStageNoEqualTo(stageNo);
        List<RepayDetailLog> repayDetailLogs = repayDetailLogMapper.selectByExample(repayDetailLogExample);
        return CollectionUtils.isEmpty(repayDetailLogs) ? null : repayDetailLogs.get(0);
    }

    public List<RepayDetailLogWithBLOBs> listByIncomeSerial(String incomeSerial) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andIncomeSerialEqualTo(incomeSerial);
        return repayDetailLogMapper.selectByExampleWithBLOBs(repayDetailLogExample);
    }
    public List<RepayDetailLog> queryRepayDetails(String orderNo, List<Integer> stageNoList) {
        if (CollectionUtils.isEmpty(stageNoList)) {
            return Collections.emptyList();
        }
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andStageOrderNoEqualTo(orderNo).andStageNoIn(stageNoList);
        return repayDetailLogMapper.selectByExample(repayDetailLogExample);
    }

    public List<RepayDetailLogWithBLOBs> queryRepayDetailsWithBLOBS(String orderNo, List<Integer> stageNoList) {
        if (CollectionUtils.isEmpty(stageNoList)) {
            return Collections.emptyList();
        }
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andStageOrderNoEqualTo(orderNo).andStageNoIn(stageNoList);
        return repayDetailLogMapper.selectByExampleWithBLOBs(repayDetailLogExample);
    }

    public List<RepayDetailLogWithBLOBs> queryRepayDetailsWithBLOBS(String orderNo, List<Integer> stageNoList,Date execDt) {
        if (CollectionUtils.isEmpty(stageNoList)) {
            return Collections.emptyList();
        }
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andStageOrderNoEqualTo(orderNo).andStageNoIn(stageNoList).andCreatedAtBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate());
        return repayDetailLogMapper.selectByExampleWithBLOBs(repayDetailLogExample);
    }

    public List<RepayDetailLogWithBLOBs> queryRepayDetailsWithBLOBS(String orderNo, List<Integer> stageNoList,String bizSerial) {
        if (CollectionUtils.isEmpty(stageNoList)) {
            return Collections.emptyList();
        }
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andStageOrderNoEqualTo(orderNo).andStageNoIn(stageNoList).andIncomeSerialEqualTo(bizSerial);
        return repayDetailLogMapper.selectByExampleWithBLOBs(repayDetailLogExample);
    }

    public List<RepayDetailLog> queryDetailByOrderNoAndStageAndSerial(String stageOrderNo, Integer stageNo, String bizSerial) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andStageOrderNoEqualTo(stageOrderNo).andStageNoEqualTo(stageNo).andIncomeSerialEqualTo(bizSerial);
        return repayDetailLogMapper.selectByExample(repayDetailLogExample);


    }

    public void insertSelective(RepayDetailLogWithBLOBs repayDetailLog) {
        repayDetailLogMapper.insertSelective(repayDetailLog);
    }

    public void delInvalidLog(String bizSerial) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andIncomeSerialEqualTo(bizSerial);
        repayDetailLogMapper.deleteByExample(repayDetailLogExample);
    }

    public List<RepayDetailLog> queryDetailByOrderNoAndStagesAndSerial(String stageOrderNo, List<Integer> stageNoList, String bizSerial) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andStageOrderNoEqualTo(stageOrderNo).andStageNoIn(stageNoList).andIncomeSerialEqualTo(bizSerial);
        return repayDetailLogMapper.selectByExample(repayDetailLogExample);
    }

    public void updateDetailLogByBizSerialAndStageNo(RepayDetailLogWithBLOBs repayDetailLog, String bizSerial, Integer stageNo) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andIncomeSerialEqualTo(bizSerial).andStageNoEqualTo(stageNo);
        repayDetailLogMapper.updateByExampleSelective(repayDetailLog, repayDetailLogExample);
    }

    public void updateDetailLogByBizSerialAndStageNoAndOrderNo(RepayDetailLogWithBLOBs repayDetailLog, String bizSerial, Integer stageNo,String orderNo) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        initRepayDetailLogExampleCriteria().apply(repayDetailLogExample).andIncomeSerialEqualTo(bizSerial).andStageOrderNoEqualTo(orderNo).andStageNoEqualTo(stageNo);
        repayDetailLogMapper.updateByExampleSelective(repayDetailLog, repayDetailLogExample);
    }

    /**
     * 按期次和订单号更新详细日志的资方和资产ID
     *
     * @param stageNoList stageNoList
     * @param orderNo orderNo
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateDetailLogBankAndAssetIdByStageNoAndOrderNo(List<Integer> stageNoList,String orderNo, String bank, String assetId) {
        repayDetailLogMapper.batchUpdateFundAndAssetIdByStageOrderNoAndStageNos(stageNoList, orderNo, bank, assetId);
    }
}
