package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zafr;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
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
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class ZafrRepayReconService extends RepayReconService {
    private static List<String> repayTypeList = Lists.newArrayList("REPAY", "OFFLINE_REPAY");
    private static final String RECON_DIFF_HBSTATUS = "hbStatus";
    private static final String RECON_DIFF_BANKSTATUS = "bankStatus";

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        TransLog transLog = getTransLogByTransId(object);
        if (transLog == null && TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
            reconCounts.getBankRepayCount().getAndIncrement();
            map.put("reconDifType", ReconDifType.HB_SINGLE_OUT.toString());
            reconCounts.getHbRepaySingleOutCount().getAndIncrement();
            reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger(ReconConstants.TRANS_AMT));
            return true;
        } else {
            if (transLog == null) {
                return true;
            }
            StagePlan stagePlan = this.stagePlanService.getStagePlan(transLog.getStageOrderNo(), object.getInteger(ReconConstants.STAGE));
            map.put(ReconConstants.TRANS_LOG_LIST, transLog);
            map.put(ReconConstants.STAGE_PLAN, stagePlan);
            if (stagePlan != null) {
                if (TransResultStatus.SUCCESS.name().equals(transLog.getResult())) {
                    reconCounts.getHbRepayCount().getAndIncrement();
                    if (stagePlan.getActualAmount() != null) {
                        reconCounts.getHbRepayAmt().getAndAdd((long) stagePlan.getActualAmount());
                    }
                }
            }

            if (TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
                reconCounts.getBankRepayCount().getAndIncrement();
                reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger(ReconConstants.TRANS_AMT));
                saveActualAmount(stagePlan, object.getInteger(ReconConstants.TRANS_AMT), getRepaidTime(object.getString(ReconConstants.TRANS_DATE)));
            }
            return false;
        }
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andMerchDateEqualTo(orderDate)
                .andResultEqualTo(TransResultStatus.SUCCESS.toString()).andTransTypeIn(repayTypeList)
                .andReconStateEqualTo(ReconResultStatus.UNRECON.toString())
                .andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());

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
        transLogExample.createCriteria().andSerialNoEqualTo(object.getString("repayNo")).andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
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
            transLogExample.createCriteria().andSerialNoEqualTo(object.getString("repayNo")).andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            List<TransLog> transLogs = this.transLogMapper.selectByExample(transLogExample);
            if (!CollectionUtils.isEmpty(transLogs)) {
                TransLog transLog = transLogs.get(0);
                TransLog newTransLog = new TransLog();
                newTransLog.setTransSerial(transLog.getTransSerial());
                newTransLog.setReconState(map.get(ReconConstants.RECON_STATUS).toString());
                if (TransResultStatus.UNKNOWN.toString().equals(transLog.getResult())) {
                    newTransLog.setResult(object.getString(ReconConstants.TRANS_STATUS));
                }

                this.transLogService.updateByPrimaryKeySelective(newTransLog);
            }
        }
    }

    @Override
    protected boolean compareRepay(Map<String, Object> map) {
        JSONObject jsonObj = (JSONObject) map.get(ReconConstants.BANK_DATA);
        StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);
        String transResult = TransResultStatus.UNKNOWN.name();
        if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
            transResult = TransResultStatus.SUCCESS.toString();
        } else if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.FAIL.toString())
                || stagePlan.getHbStatus().equals(StagePlanStatusEnum.LENDING.toString())) {
            transResult = TransResultStatus.FAILED.toString();
        }
        boolean reconResult = jsonObj.getString(ReconConstants.TRANS_STATUS).equals(transResult)
                || TransResultStatus.UNKNOWN.name().equals(transResult);

        if (!reconResult) {
            addReconDifferent(map, jsonObj, stagePlan, ReconDifType.STATUS_DIF);
            return false;
        }
        map.put(ReconConstants.RECON_STATUS, ReconResultStatus.SUCCESS.name());

        return reconResult;
    }

    private void addReconDifferent(Map<String, Object> map, JSONObject jsonObj, StagePlan stagePlan,
                                   ReconDifType reconDifType) {
        map.put(ReconConstants.RECON_DIF_TYPE, reconDifType);
        map.put(ReconConstants.DIF_DATA, differentData(jsonObj, stagePlan));
        map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.name());
    }

    protected String differentData(JSONObject jsonObj, StagePlan stagePlan) {
        JSONObject json = new JSONObject();
        Integer totalAmount = null;
        String transResult = TransResultStatus.UNKNOWN.name();
        if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
            transResult = TransResultStatus.SUCCESS.toString();
        } else if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.FAIL.toString())
                || stagePlan.getHbStatus().equals(StagePlanStatusEnum.LENDING.toString())) {
            transResult = TransResultStatus.FAILED.toString();
        }
        if (Objects.nonNull(stagePlan)) {
            totalAmount = stagePlan.getActualAmount();
        }

//        if (Objects.isNull(totalAmount) || !jsonObj.getInteger(ReconConstants.TRANS_AMT).equals(totalAmount)) {
//            json.put(RECON_DIFF_HBAMOUNT, totalAmount);
//            json.put(RECON_DIFF_BANKAMOUNT, jsonObj.getInteger(ReconConstants.TRANS_AMT));
//        }

        if (!jsonObj.getString(ReconConstants.TRANS_STATUS).equals(transResult)) {
            json.put(RECON_DIFF_HBSTATUS, transResult);
            json.put(RECON_DIFF_BANKSTATUS, jsonObj.getString(ReconConstants.TRANS_STATUS));
            return json.toJSONString();
        } else {
            return json.toJSONString();
        }
    }

    protected void saveActualAmount(StagePlan stagePlan, Integer actualAmount, Date repaidTime) {
        if (stagePlan != null) {
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setId(stagePlan.getId());
            if (StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getFundStatus())) {
                updateStageOrder(stagePlan, repaidTime);
            }
            updateStagePlan.setFundRepaidTime(repaidTime);
            updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
            stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
        }

    }

    private void updateStageOrder(StagePlan stagePlan, Date repaidTime) {
        if (stagePlan.getStageNo().equals(stagePlan.getTotalStage())
                && stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
            StageOrder updateStageOrder = new StageOrder();
            updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
            updateStageOrder.setFundRepayTime(repaidTime);
            stageOrderService.updateOrderByOrderNo(updateStageOrder, stagePlan.getStageOrderNo());
        }
    }

    @Override
    protected Boolean isSingleRepay(TransLog transLog) {
        if (transLog.getEndStage().equals(transLog.getBeginStage())) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected BankEnum getBank() {
        return BankEnum.ZAFR;
    }
}
