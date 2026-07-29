package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.bo.ReconResultBo;
import cn.caijiajia.bankgateway.common.constant.RecSummaryStatus;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.domain.ReconciliationSummary;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.mapper.ReconciliationSummaryMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.bankgateway.common.constant.ReconConstants.BANK_DATA;

/**
 * @author 胡彪
 * @date 2020-03-11
 */
@Component
@Slf4j
public class BuybackReconService extends CommonReconService {

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get(BANK_DATA);
        String loanNo = object.getString(ReconConstants.TRANS_ID);
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
        if (stageOrder == null) {
            log.warn("回购对账订单不存在，借据号={}", loanNo);
            return false;
        }
        map.put(ReconConstants.STAGE_ORDER, stageOrder);
        reconCounts.getHbCompensatoryCount().getAndIncrement();
        reconCounts.getHbCompensatoryAmt().getAndAdd(object.getInteger(ReconConstants.TRANS_AMT));
        reconCounts.getBankCompensatoryCount().getAndIncrement();
        reconCounts.getBankCompensatoryAmt().getAndAdd(object.getInteger(ReconConstants.TRANS_AMT));
        return false;
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        reconCounts.getCompensatorySuccessCount().getAndIncrement();
        return true;
    }

    @Override
    public void updateReconStatus(Map<String, Object> map) {
        JSONObject object = (JSONObject) map.get(BANK_DATA);
        StageOrder order = (StageOrder) map.get(ReconConstants.STAGE_ORDER);
        if (order != null && TransResultStatus.SUCCESS.toString().equals(object.get(ReconConstants.TRANS_STATUS).toString())) {


            StagePlanCondition condition = StagePlanCondition.builder()
                    .stageOrderNo(order.getStageOrderNo())
                    .fundStatus(StagePlanStatusEnum.PAY_OFF.name())
                    .orderBy("stage_no asc")
                    .build();

            List<StagePlan> stagePlans = stagePlanService.listByCondition(condition);
            Integer restAmount = object.getInteger(ReconConstants.TRANS_AMT);

            if (CollectionUtils.isNotEmpty(stagePlans)) {
                for (int i = 0; i < stagePlans.size(); i++) {
                    StagePlan stagePlan = stagePlans.get(i);
                    StagePlan updatePlan = new StagePlan();
                    updatePlan.setId(stagePlan.getId());
                    updatePlan.setIsMargin(true);
                    if (restAmount > 0) {
                        if (i == stagePlans.size() - 1) {
                            updatePlan.setActualAmount(restAmount);
                        } else {
                            updatePlan.setActualAmount(stagePlan.getTotalAmount());
                        }
                    } else {
                        updatePlan.setActualAmount(0);
                    }
                    restAmount = restAmount - stagePlan.getTotalAmount();
                    updatePlan.setFundPreStatus("REBUY_SUCCESS");//回购标
                    updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    updatePlan.setFundRepaidTime(getRepaidTime(object.getString(ReconConstants.TRANS_DATE)));
                    stagePlanService.updateByPrimaryKeySelective(updatePlan);
                    insertRepayTcCode(map, TradeTypeEnum.COMPENSATE, stagePlan);
                }
            }
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(getRepaidTime(object.getString(ReconConstants.TRANS_DATE)));
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(getRepaidTime(object.getString(ReconConstants.TRANS_DATE)));
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {

    }


    protected Date getRepaidTime(String dateStr) {
        try {
            return new SimpleDateFormat("yyyyMMdd").parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    protected ReconType getReconType() {
        return ReconType.MARGIN;
    }

    protected void insertRepayTcCode(Map<String, Object> map, TradeTypeEnum tradeTypeEnum, StagePlan stagePlan) {
        JSONObject object = (JSONObject) map.get(BANK_DATA);
        StageOrder order = (StageOrder) map.get(ReconConstants.STAGE_ORDER);

        AccountTradeReq accountTrade = new AccountTradeReq();
        accountTrade.setHbOrderNo(order.getStageOrderNo());
        accountTrade.setHbPlanNo(stagePlan.getStagePlanNo());
        accountTrade.setFundReceiptNo(order.getLoanReceiptNo());
        accountTrade.setStage(stagePlan.getStageNo());
        accountTrade.setType(tradeTypeEnum.toString());
        accountTrade.setDirection(tradeTypeEnum.getDirection().toString());
        accountTrade.setTcCode(tradeTypeEnum.getTcCode());
        accountTrade.setAmount(object.getInteger(ReconConstants.TRANS_AMT));
        accountTrade.setBizSerial(stagePlan.getBizSerial());
        accountTrade.setTradeType(IncomeTradeType.NN.toString());
        accountTrade.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
        accountTrade.setTradeAt(getRepaidTime(object.getString(ReconConstants.TRANS_DATE)));
        bankDockingProducer.sendProfitAccountTrade(accountTrade);
        bankDockingProducer.sendCompensateIncomeMsg(CompensateIncomeMsg.builder()
                .stageOrderNo(stagePlan.getStageOrderNo()).stageNo(stagePlan.getStageNo())
                .date(getRepaidTime(object.getString(ReconConstants.TRANS_DATE)))
                .build());
    }

    @Override
    public void summaryRecon(ReconCounts reconCounts, Date orderDate) {
        ReconciliationSummary reconSummary = new ReconciliationSummary();
        reconSummary.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        reconSummary.setSummaryDate(new Date());
        reconSummary.setType(ReconType.MARGIN.toString());
        reconSummary.setStatus(RecSummaryStatus.DONE.toString());
        reconSummary.setSummaryOrderDate(orderDate);
        reconSummary.setOrderSumCountHb(reconCounts.getHbCompensatoryCount().get());
        reconSummary.setOrderSumCountBank(reconCounts.getBankCompensatoryCount().get());
        reconSummary.setAmountHb(reconCounts.getHbCompensatoryAmt().get());
        reconSummary.setAmountBank(reconCounts.getBankCompensatoryAmt().get());
        reconSummary.setSingleOutCountHb(reconCounts.getHbCompensatorySingleOutCount().get());
        reconSummary.setSingleOutCountBank(reconCounts.getBankCompensatorySingleOutCount().get());
        reconSummary.setDifferentCount(reconCounts.getCompensatoryDifCount().get());
        reconSummary.setSuccessCount(reconCounts.getCompensatorySuccessCount().get());
        reconciliationSummaryMapper.insertSelective(reconSummary);

        ReconResultBo reconResultBo = new ReconResultBo();
        BeanUtils.copyProperties(reconSummary, reconResultBo);
        bankDockingProducer.sendReconResult(reconResultBo);
    }
}
