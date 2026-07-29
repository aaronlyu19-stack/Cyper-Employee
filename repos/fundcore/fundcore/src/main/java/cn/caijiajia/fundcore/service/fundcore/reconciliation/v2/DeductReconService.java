package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.domain.ReconciliationDifLog;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 支付对账服务类
 *
 * @Author wangjingyuan
 * @Date 2019-09-05 10:39
 * @Version 1.0
 **/
@Slf4j
@Service
public class DeductReconService extends CommonReconService {

    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private TransLogService transLogService;

    /**
     * 是否还呗掉单
     *
     * @param map
     * @param reconCounts
     * @return
     */
    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        RepayReconInfo repayReconInfo = getRepayReconInfo(map);

        TransLog transLog = transLogService.selectRepayTransLogBySerialNo(repayReconInfo.getTransId());
        // 统计资方金额
        if (TransResultStatus.SUCCESS == repayReconInfo.getTransStatus()) {
            // 支付机构扣款金额
            int deductAmt = repayReconInfo.getTotalAmount().intValue();
            // 还款成功transLog不存在
            if (transLog == null) {
                map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.HB_SINGLE_OUT);
                reconCounts.getBankLoanCount().getAndIncrement();
                reconCounts.getBankLoanAmt().getAndAdd(deductAmt);
                reconCounts.getHbLoanSingleOutCount().getAndIncrement();
                return true;
            } else {
                // 存储还款计划数据
                map.put(ReconConstants.TRANS_LOG_LIST, transLog);
                reconCounts.getBankLoanCount().getAndIncrement();
                reconCounts.getBankLoanAmt().getAndAdd(deductAmt);
                reconCounts.getHbLoanCount().getAndIncrement();
                reconCounts.getHbLoanAmt().getAndAdd(transLog.getAmount());
                return false;
            }
        } else {
            return true;
        }
    }

    /**
     * 比较对账状态、金额等是否一致
     *
     * @param map
     * @param reconCounts
     * @return
     */
    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        RepayReconInfo repayReconInfo = getRepayReconInfo(map);
        TransLog transLog = (TransLog) map.get(ReconConstants.TRANS_LOG_LIST);

        // 如果对账状态不一致，记录状态差异
        TransResultStatus transLogResult = convertDeductHbStatus(transLog);
        boolean reconResult = repayReconInfo.getTransStatus().name().equals(transLogResult.name())
                || (TransResultStatus.UNKNOWN.equals(transLogResult));
        if (!reconResult) {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.STATUS_DIF);
            JSONObject json = new JSONObject();
            json.put("hbStatus", transLog.getResult());
            json.put("bankStatus", repayReconInfo.getTransStatus());
            map.put(ReconConstants.DIF_DATA, json.toJSONString());
            reconCounts.getLoanDifCount().getAndIncrement();
            return false;
        }

        // 如果对账金额不一致，记录金额差异
        int deductAmtBank = repayReconInfo.getTotalAmount().intValue();
        reconResult = transLog.getAmount().equals(deductAmtBank);
        if (!reconResult) {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.AMOUNT_DIF);
            JSONObject json = new JSONObject();
            json.put("hbAmount", transLog.getAmount());
            json.put("bankAmount", deductAmtBank);
            map.put(ReconConstants.DIF_DATA, json.toJSONString());
            reconCounts.getLoanDifCount().getAndIncrement();
            return false;
        }

        // 对账状态及金额一致则成功
        map.put(ReconConstants.RECON_STATUS, ReconResultStatus.SUCCESS.toString());
        reconCounts.getLoanSuccessCount().getAndIncrement();
        return true;
    }

    /**
     * 更新对账结果
     *
     * @param map
     */
    @Override
    public void updateReconStatus(Map<String, Object> map) {
        // 如果transLog不存在则不更新
        if (map.get(ReconConstants.TRANS_LOG_LIST) == null) {
            return;
        }

        TransLog transLog = (TransLog) map.get(ReconConstants.TRANS_LOG_LIST);
        String bizSerial = transLog.getBizSerial();

        // 更新还款记录对账状态为成功
        TransLog updTransLog = new TransLog();
        updTransLog.setReconState(map.get(ReconConstants.RECON_STATUS).toString());
        transLogService.updateTransLogByBizSerial(updTransLog, bizSerial);
    }

    /**
     * 检查资方掉单情况
     *
     * @param reconCounts
     * @param orderDate
     */
    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria().andResultEqualTo(StatusEnum.SUCCESS.name())
                .andTransTypeEqualTo(TranType.REPAY.toString())
                .andReconStateEqualTo(ReconResultStatus.UNRECON.toString())
                // 发起日期早于两天之前-福琪特性
                .andMerchDateEqualTo(orderDate);

        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        }

        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        for (TransLog transLog : transLogs) {
            reconCounts.getHbLoanCount().getAndIncrement();
            reconCounts.getHbLoanAmt().getAndAdd(transLog.getAmount());
            reconCounts.getBankLoanSingleOutCount().getAndIncrement();
            Map<String, Object> map = Maps.newHashMap();
            map.put(ReconConstants.TRANS_LOG_LIST, transLog);
            map.put(ReconConstants.RECON_TYPE, getReconType().name());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.BANK_SINGLE_OUT);
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL);
            saveDif2DB(map, orderDate);
        }
    }

    /**
     * 填充差异数据
     *
     * @param map
     * @param record
     */
    @Override
    protected void encapsulateDiffRecord(Map<String, Object> map, ReconciliationDifLog record) {
        // 记录对账文件信息
        if (map.get(ReconConstants.BANK_DATA) != null) {
            RepayReconInfo repayReconInfo = getRepayReconInfo(map);
            record.setInboundId(repayReconInfo.getTransId());
            record.setBankOriginalData(repayReconInfo.getOriginData());
        }

        // 记录还款交易信息
        if (map.get(ReconConstants.TRANS_LOG_LIST) != null) {
            TransLog transLog = (TransLog) map.get(ReconConstants.TRANS_LOG_LIST);
            record.setHbOriginalData(JSONObject.toJSONString(transLog));
            record.setHbStageOrderNo(transLog.getStageOrderNo());
        }

        // 记录差异数据
        if (map.get(ReconConstants.DIF_DATA) != null) {
            record.setDifferentData(map.get(ReconConstants.DIF_DATA).toString());
        }
    }

    /**
     * 解析还款详情
     *
     * @param map
     * @return
     */
    private RepayReconInfo getRepayReconInfo(Map<String, Object> map) {
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        RepayReconInfo repayResultReconInfo = JSONObject.toJavaObject(object, RepayReconInfo.class);
        return repayResultReconInfo;
    }

    /**
     * 对账类型-支付机构扣款
     *
     * @return
     */
    @Override
    protected ReconType getReconType() {
        return ReconType.DEDUCT;
    }

    /**
     * 转换订单的支付状态
     *
     * @param transLog
     * @return
     */
    private TransResultStatus convertDeductHbStatus(TransLog transLog) {
        String hbStatus = transLog.getResult();
        if (StringUtils.isEmpty(hbStatus)) {
            return TransResultStatus.UNKNOWN;
        }

        TransResultStatus transResultStatus = TransResultStatus.UNKNOWN;
        switch (StatusEnum.valueOf(hbStatus)) {
            case SUCCESS:
                transResultStatus = TransResultStatus.SUCCESS;
                break;
            case FAIL:
                transResultStatus = TransResultStatus.FAILED;
                break;
            default:
        }

        return transResultStatus;
    }
}
