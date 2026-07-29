package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.syxj;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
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
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class SyxjReconService extends RepayReconService {

    private static List<String> repayTypeList = Lists.newArrayList(TransType.INCOME.name());
    private static final String REPAY_MODE_AGENT_REPAYMENT = "E";

    @Override
    protected BankEnum getBank() {
        return BankEnum.SYXJ;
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
            //更新代偿标识
            updateStagePlanMargin(object);

            if (REPAY_MODE_AGENT_REPAYMENT.equals(object.getString("repayMode"))) {
                map.put(ClearingReconConstant.ACTUAL_LABEL, ClearingRepayLabelEnum.COMPENSATORY.getCode());
            }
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
                if (object.containsKey(ReconConstants.STAGE) && 0 == Integer.parseInt(object.getString(ReconConstants.STAGE))) {
                    object.put(ReconConstants.STAGE, transLog.getBeginStage());
                }
                reconCounts.getBankRepayCount().getAndIncrement();
                reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
                saveActualAmount(transLog, object.getInteger("transAmt"), getRepaidTime(object.getString("transDate")), object.getString("repayMode"));
            }
            return false;
        }
    }

    private void updateStagePlanMargin(JSONObject object) {
        String repayMode = object.getString("repayMode");
        String loanNo = object.getString("transId");
        String stageNo = object.getString("stage");
        Date repaidTime = getRepaidTime(object.getString("transDate"));
        Integer actualAmount = object.getInteger("transAmt");
        if (REPAY_MODE_AGENT_REPAYMENT.equals(repayMode)) {
            StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
            if (order != null && !StringUtils.isEmpty(stageNo)) {
                StagePlan updateStagePlan = new StagePlan();
                updateStagePlan.setIsMargin(Boolean.TRUE);
                updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setFundRepaidTime(repaidTime);
                updateStagePlan.setActualAmount(actualAmount);
                stagePlanService.updatePlanByOrderNoAndStageNo(updateStagePlan, order.getStageOrderNo(), Integer.parseInt(stageNo));
                updateOrderFundStatus(order, repaidTime, Integer.parseInt(stageNo));
            }
        }
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria().andMerchDateEqualTo(orderDate).andResultEqualTo(TransResultStatus.SUCCESS.toString()).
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
        TransLogExample.Criteria criteria = transLogExample.createCriteria().andBatchNoEqualTo(object.getString("repayNo"))
                .andTransTypeIn(repayTypeList);
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        List<TransLog> transLogs = this.transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        }
        return transLogs.get(0);
    }

    protected void saveActualAmount(TransLog transLog, Integer actualAmount, Date repaidTime, String repayMode) {
        this.checkTransLogBeginStage(transLog);
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
        if (this.isSingleRepay(transLog)) {
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setActualAmount(actualAmount);
            updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setFundRepaidTime(repaidTime);
            updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
            if (REPAY_MODE_AGENT_REPAYMENT.equals(repayMode)) {
                updateStagePlan.setIsMargin(Boolean.TRUE);
            }
            stagePlanService.updatePlanByOrderNoAndStageNo(updateStagePlan, transLog.getStageOrderNo(), transLog.getBeginStage());
            updateOrderFundStatus(order, repaidTime, transLog.getBeginStage());
        } else {
            StagePlanExample stagePlanExample = new StagePlanExample();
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
                    updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
                    updateStagePlan.setId((stagePlanList.get(i)).getId());
                    if (REPAY_MODE_AGENT_REPAYMENT.equals(repayMode)) {
                        updateStagePlan.setIsMargin(Boolean.TRUE);
                    }
                    this.stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
                    break;
                }

                restAmount = restAmount - (stagePlanList.get(i)).getPrincipal();
                updateStagePlan = new StagePlan();
                updateStagePlan.setActualAmount((stagePlanList.get(i)).getPrincipal());
                updateStagePlan.setFundRepaidTime(repaidTime);
                updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
                updateStagePlan.setId((stagePlanList.get(i)).getId());
                if (REPAY_MODE_AGENT_REPAYMENT.equals(repayMode)) {
                    updateStagePlan.setIsMargin(Boolean.TRUE);
                }
                this.stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
            }

            // 上面是倒序查询，这里找到第一条就行
            updateOrderFundStatus(order, repaidTime, (stagePlanList.get(0)).getStageNo());
        }

    }

    private void updateOrderFundStatus(StageOrder order, Date repaidTime, Integer maxStageNo) {
        if (StagePlanStatusEnum.LENDING.name().equals(order.getFundStatus()) && maxStageNo.equals(order.getTotalStage())) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            updateOrder.setFundRepayTime(repaidTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

}
