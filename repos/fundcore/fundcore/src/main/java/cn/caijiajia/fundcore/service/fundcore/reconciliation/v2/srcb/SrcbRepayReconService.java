package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.srcb;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.fundcore.domain.*;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class SrcbRepayReconService extends RepayReconService {

    private static List<String> repayTypeList = Lists.newArrayList("REPAY");

    @Override
    protected BankEnum getBank() {
        return BankEnum.SRCBANK;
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
            if(transLog==null){
                return true;
            }
            map.put(ReconConstants.TRANS_LOG_LIST, transLog);
            if(transLog.getResult()!=null) {
                if (TransResultStatus.SUCCESS.name().equals(transLog.getResult())) {
                    reconCounts.getHbRepayCount().getAndIncrement();
                    if (transLog.getAmount() != null) {
                        reconCounts.getHbRepayAmt().getAndAdd((long) transLog.getAmount());
                    }
                }
            }

            if (TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
                if (StringUtils.isEmpty(object.getString(ReconConstants.STAGE))) {
                    object.put(ReconConstants.STAGE, transLog.getBeginStage());
                }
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
        transLogExample.createCriteria().andMerchDateEqualTo(orderDate).andResultEqualTo(TransResultStatus.SUCCESS.toString()).
                andTransTypeIn(repayTypeList).andReconStateEqualTo(ReconResultStatus.UNRECON.toString());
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
        transLogExample.createCriteria().andSerialNoEqualTo(object.getString("repayNo"));
        List<TransLog> transLogs = this.transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isEmpty(transLogs) && TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(object.getString(ReconConstants.TRANS_ID));
            if(stageOrder==null){
                return null;
            }
            transLogExample = new TransLogExample();
            if(object.containsKey("stage")){
                transLogExample.createCriteria().andStageOrderNoEqualTo(stageOrder.getStageOrderNo()).andTransTypeEqualTo(ReconType.REPAY.toString()).andBeginStageEqualTo(object.getInteger("stage"));
            }else{
                transLogExample.createCriteria().andStageOrderNoEqualTo(stageOrder.getStageOrderNo()).andTransTypeEqualTo(ReconType.REPAY.toString()).andEndStageEqualTo(stageOrder.getTotalStage()).andReconStateEqualTo(ReconResultStatus.UNRECON.toString());
            }
            transLogs=this.transLogMapper.selectByExample(transLogExample);
        }

        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        }
        return transLogs.get(0);
    }

    @Override
    protected void saveActualAmount(TransLog transLog, Integer actualAmount, Date repaidTime) {
        this.checkTransLogBeginStage(transLog);
        StagePlanExample stagePlanExample;
        if (this.isSingleRepay(transLog)) {
            StagePlan plan = stagePlanService.getStagePlanByStage(transLog.getStageOrderNo(), transLog.getBeginStage());
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setId(plan.getId());
            updateStagePlan.setActualAmount(actualAmount);
            updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setFundRepaidTime(repaidTime);
            updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
            stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
            updateStageOrder(plan,repaidTime);
        } else {
            stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria().andStageOrderNoEqualTo(transLog.getStageOrderNo())
                    .andStageNoBetween(transLog.getBeginStage(), transLog.getEndStage())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stagePlanExample.setOrderByClause("stage_no desc");
            List<StagePlan> stagePlanList = this.stagePlanMapper.selectByExample(stagePlanExample);
            Integer restAmount = actualAmount;

            for (int i = 0; i < stagePlanList.size(); ++i) {
                StagePlan updateStagePlan;
                if (i == stagePlanList.size() - 1 || restAmount - (stagePlanList.get(i)).getPrincipal() < (stagePlanList.get(i + 1)).getPrincipal()) {
                    updateStagePlan = new StagePlan();
                    updateStagePlan.setActualAmount(restAmount);
                    updateStagePlan.setFundRepaidTime(repaidTime);
                    updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    updateStagePlan.setId((stagePlanList.get(i)).getId());
                    updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
                    this.stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
                }else {
                    restAmount = restAmount - (stagePlanList.get(i)).getPrincipal();
                    updateStagePlan = new StagePlan();
                    updateStagePlan.setActualAmount((stagePlanList.get(i)).getPrincipal());
                    updateStagePlan.setFundRepaidTime(repaidTime);
                    updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    updateStagePlan.setId((stagePlanList.get(i)).getId());
                    updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
                    this.stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
                }
                updateStageOrder(stagePlanList.get(i),repaidTime);
            }
        }
    }

    private void updateStageOrder(StagePlan stagePlan,Date repaidTime){
        if (stagePlan.getStageNo().equals(stagePlan.getTotalStage())
                && stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
            StageOrder updateStageOrder = new StageOrder();
            updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
            updateStageOrder.setFundRepayTime(repaidTime);
            stageOrderService.updateOrderByOrderNo(updateStageOrder, stagePlan.getStageOrderNo());
        }
    }
}
