package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zyxfbank;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class ZyxfBankReconService extends RepayReconService {

    private static List<String> repayTypeList = Lists.newArrayList("REPAY");

    @Autowired
    private StagePlanMapper stagePlanMapper;

    @Override
    protected BankEnum getBank() {
        return BankEnum.ZYXFBANK;
    }

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        TransLog transLog = getTransLogByTransId(object);
        if (transLog == null && TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
            reconCounts.getBankRepayCount().getAndIncrement();
            map.put("reconDifType", ReconDifType.HB_SINGLE_OUT.toString());
            reconCounts.getHbRepaySingleOutCount().getAndIncrement();
            reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
            return true;
        } else {
            if (transLog == null) {
                return true;
            }
            map.put(ReconConstants.TRANS_LOG_LIST, transLog);
            if (transLog.getResult() != null) {
                if (TransResultStatus.SUCCESS.name().equals(transLog.getResult())) {
                    reconCounts.getHbRepayCount().getAndIncrement();
                    if (transLog.getAmount() != null) {
                        reconCounts.getHbRepayAmt().getAndAdd((long) transLog.getAmount());
                    }
                }
            }

            if (TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
                reconCounts.getBankRepayCount().getAndIncrement();
                reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
                saveActualAmount(transLog, object.getInteger("transAmt"), getRepaidTime(object.getString("transDate")));
            }
            return false;
        }
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria().andMerchDateEqualTo(this.convertTime(orderDate, "start")).andResultEqualTo(TransResultStatus.SUCCESS.toString()).
                andTransTypeIn(repayTypeList).andReconStateEqualTo(ReconResultStatus.UNRECON.toString());
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        }

        List<TransLog> transLogList = this.transLogMapper.selectByExample(transLogExample);
        transLogList.stream().forEach(transLog -> {
            reconCounts.getHbRepayCount().getAndIncrement();
            reconCounts.getHbRepayAmt().getAndAdd(transLog.getAmount());
            reconCounts.getBankRepaySingleOutCount().getAndIncrement();
            Map<String, Object> map = Maps.newHashMap();
            map.put(ReconConstants.TRANS_LOG_LIST, transLog);
            map.put(ReconConstants.RECON_TYPE, ReconType.REPAY.toString());
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.UNRECON.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.BANK_SINGLE_OUT);
            this.saveDif2DB(map, orderDate);
        });
    }

    @Override
    protected Date getRepaidTime(String dateStr) {
        return DateUtils.stringToDate(dateStr, DateStyle.YYYY_MM_DD);
    }

    private TransLog getTransLogByTransId(JSONObject object) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria().andSerialNoEqualTo(object.getString("repayNo"));
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        List<TransLog> transLogs = this.transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        }
        return transLogs.get(0);
    }

    @Override
    public void updateReconStatus(Map<String, Object> map) {
        if (map.containsKey(ReconConstants.BANK_DATA)) {
            JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
            TransLogExample transLogExample = new TransLogExample();
            transLogExample.createCriteria().andSerialNoEqualTo(object.getString("repayNo"));
            List<TransLog> transLogs = this.transLogMapper.selectByExample(transLogExample);
            if (!CollectionUtils.isEmpty(transLogs)) {
                TransLog transLog = transLogs.get(0);
                TransLog newTransLog = new TransLog();
                newTransLog.setTransSerial(transLog.getTransSerial());
                newTransLog.setReconState(map.get(ReconConstants.RECON_STATUS).toString());
                if (TransResultStatus.UNKNOWN.toString().equals(transLog.getResult())
                        && !Objects.equals(transLog.getTransType(), TransType.BATCH_DEDUCT.name())) {
                    // 批扣的trans_log状态不通过对账修改
                    newTransLog.setResult(object.getString(ReconConstants.TRANS_STATUS));
                }

                this.transLogService.updateByPrimaryKeySelective(newTransLog);
            }
        }
    }

    @Override
    protected void saveActualAmount(TransLog transLog, Integer actualAmount, Date repaidTime) {
        this.checkTransLogBeginStage(transLog);
        StagePlanExample stagePlanExample;
        if (isSingleRepay(transLog)) {
            StagePlan stagePlan = stagePlanService.getStagePlanByStage(transLog.getStageOrderNo(), transLog.getBeginStage());
            if (stagePlan != null) {
                StagePlan updateStagePlan = new StagePlan();
                updateStagePlan.setId(stagePlan.getId());
                updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
                stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
            }
        } else {
            stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria()
                    .andStageOrderNoEqualTo(transLog.getStageOrderNo())
                    .andStageNoBetween(transLog.getBeginStage(), transLog.getEndStage())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stagePlanExample.setOrderByClause("stage_no desc");
            List<StagePlan> stagePlanList = this.stagePlanMapper.selectByExample(stagePlanExample);

            for (StagePlan sp:stagePlanList) {
                StagePlan updateStagePlan= new StagePlan();
                updateStagePlan.setId(sp.getId());
                updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
                stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
            }
        }
    }

//    private Integer getActualAmount(Integer actualAmount, StagePlan stagePlan) {
//        if (actualAmount < stagePlan.getTotalAmount()) {
//            TransLogExample transLogExample = new TransLogExample();
//            transLogExample.createCriteria()
//                    .andStageOrderNoEqualTo(stagePlan.getStageOrderNo())
//                    .andBeginStageEqualTo(stagePlan.getStageNo())
//                    .andEndStageEqualTo(stagePlan.getStageNo())
//                    .andResultEqualTo("SUCCESS")
//                    .andTransTypeIn(Lists.newArrayList("REPAY", "BATCH_DEDUCT"));
//            List<TransLog> transLogs = this.transLogMapper.selectByExample(transLogExample);
//            if (!CollectionUtils.isEmpty(transLogs)) {
//                return Lists.transform(transLogs, TransLog::getAmount).stream().mapToInt((s) -> s).sum();
//            }
//        }
//        return actualAmount;
//    }
//
//    private boolean isSettle(Integer actualAmount, Integer totalAmount) {
//        if (actualAmount < totalAmount) {
//            return false;
//        }
//        return true;
//    }
//
//    private void updateStageOrder(StagePlan stagePlan, Date repaidTime) {
//        if (stagePlan.getStageNo().equals(stagePlan.getTotalStage())
//                && stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
//            StageOrder updateStageOrder = new StageOrder();
//            updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
//            updateStageOrder.setFundRepayTime(repaidTime);
//            stageOrderService.updateOrderByOrderNo(updateStageOrder, stagePlan.getStageOrderNo());
//        }
//    }

    @Override
    protected Boolean isSingleRepay(TransLog transLog) {
        if (transLog.getEndStage().equals(transLog.getBeginStage())) {
            return true;
        } else {
            return false;
        }
    }
}
