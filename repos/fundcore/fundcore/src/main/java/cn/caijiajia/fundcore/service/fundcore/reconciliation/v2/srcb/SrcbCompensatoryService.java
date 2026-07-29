package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.srcb;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.SrcbCompensatoryAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank.HtbankCompensateService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum.PAY_OFF;

@Slf4j
@Service
public class SrcbCompensatoryService {
    @Autowired
    private HtbankCompensateService compensateService;
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BankDockingProducer bankDockingProducer;
    @Autowired
    private SrcbCompensatoryAnalysisService srcbCompensatoryAnalysisService;
    @Autowired
    private CreditLimitService creditLimitService;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Transactional(rollbackFor = Exception.class)
    public void executeInternal(String dateStr) {
        String fileStr = compensateService.findReconFile(dateStr, ReconciliationConstant.TYPE_COMPENSATORY);
        if (fileStr != null) {
            List<JSONObject> list = srcbCompensatoryAnalysisService.parseFile(fileStr, ReconciliationConstant.TYPE_COMPENSATORY);
            if (CollectionUtils.isNotEmpty(list)) {
                list.forEach(info -> {
                    if (TransResultStatus.SUCCESS.name().equals(info.getString("transStatus"))) {
                        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(info.getString("transId"));
                        if (order != null) {
                            StagePlanExample stagePlanExample = new StagePlanExample();
                            stagePlanExample.createCriteria().andStageOrderNoEqualTo(order.getStageOrderNo())
                                    .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
                            stagePlanExample.setOrderByClause("stage_no desc");
                            List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
                            Integer restAmount = info.getInteger("transAmt");
                            Date fundRepaidDate = DateUtils.stringToDate(info.getString("transDate"), "yyyy-MM-dd");
                            if (CollectionUtils.isNotEmpty(stagePlans)) {
                                for (int i = 0; i < stagePlans.size(); i++) {
                                    StagePlan stagePlan = stagePlans.get(i);
                                    StagePlan updatePlan = new StagePlan();
                                    updatePlan.setId(stagePlan.getId());
                                    updatePlan.setIsMargin(true);
                                    Integer actualAmount = stagePlan.getPrincipal();
                                    if (stagePlan.getRepayDate().before(fundRepaidDate)) {
                                        actualAmount = stagePlan.getTotalAmount();
                                    }
                                    if (i == stagePlans.size() - 1) {
                                        updatePlan.setActualAmount(restAmount);
                                    } else {
                                        updatePlan.setActualAmount(actualAmount);
                                    }
                                    if (restAmount - actualAmount > 0) {
                                        restAmount = restAmount - actualAmount;
                                    }
                                    updatePlan.setFundPreStatus("REBUY_SUCCESS");//回购标
                                    updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                                    updatePlan.setFundRepaidTime(fundRepaidDate);
                                    stagePlanMapper.updateByPrimaryKeySelective(updatePlan);

                                    insertRepayTcCode(info, TradeTypeEnum.COMPENSATE, stagePlan);

                                    // 二清代偿处理
                                    clearingCompensatory(info, updatePlan.getActualAmount(), stagePlan);
                                }
                            }
                            // 订单状态更新为结清
                            StageOrder updateRecord = new StageOrder();
                            updateRecord.setFundStatus(PAY_OFF.name());
                            updateRecord.setFundRepayTime(new Date());
                            updateRecord.setId(order.getId());
                            stageOrderService.updateByPrimaryKeySelective(updateRecord);

                            // 还款成功后 通过事件刷新可用额度
                            creditLimitService.updateCreditLimitByEventListener(order.getFund(), order.getUid(), "SrcbCompensatoryService", order.getAssetId());


                        } else {
                            log.warn("无此订单，{}", info.getString("transId"));
                        }
                    } else {
                        log.info("该交易状态为失败，{}", info.getString("transId"));
                    }
                });
            } else {
                log.info("{}解析文件失败", ReconciliationConstant.TYPE_COMPENSATE);
            }
        } else {
            log.info("{}文件内容为空", ReconciliationConstant.TYPE_COMPENSATE);
        }
    }

    /**
     * 二清代偿落表
     *
     * @param info
     * @param actualAmount 对应期数的实还金额
     * @param stagePlan
     */
    private void clearingCompensatory(JSONObject info, Integer actualAmount, StagePlan stagePlan) {
        RepayReconInfo repayReconInfo = JSON.toJavaObject(info, RepayReconInfo.class);
        repayReconInfo.setStage(stagePlan.getStageNo().toString());

        // 根据actualAmount ，存在的可能为，1. 有本金有利息有罚息 2.有本金有利息  3. 有本金
        // 通过actualAmount对各成分的剔除，来判断下一个成分是否存在
        Integer calAmount = actualAmount;
        repayReconInfo.setActualRepaidPrincipal(stagePlan.getPrincipal());
        calAmount -= stagePlan.getPrincipal();
        repayReconInfo.setActualRepaidInterest(calAmount > 0 ? stagePlan.getInterest() : 0);
        calAmount -= stagePlan.getInterest();
        repayReconInfo.setActualRepaidPenalty(calAmount > 0 ? calAmount : 0);
        repayReconInfo.setActualLabel(ClearingRepayLabelEnum.BUYBACK.getCode());

        // 二清代偿对账处理
        clearingRepayReconAgentAdapter.handle(JSONObject.parseObject(JSON.toJSONString(repayReconInfo)));
    }

    private void insertRepayTcCode(JSONObject info, TradeTypeEnum tradeTypeEnum, StagePlan stagePlan) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        AccountTradeReq accountTrade = new AccountTradeReq();
        accountTrade.setHbOrderNo(stageOrder.getStageOrderNo());
        accountTrade.setHbPlanNo(stagePlan.getStagePlanNo());
        accountTrade.setFundReceiptNo(stageOrder.getLoanReceiptNo());
        accountTrade.setStage(stagePlan.getStageNo());
        accountTrade.setType(tradeTypeEnum.toString());
        accountTrade.setDirection(tradeTypeEnum.getDirection().toString());
        accountTrade.setTcCode(tradeTypeEnum.getTcCode());
        accountTrade.setAmount(stagePlan.getActualAmount());
        accountTrade.setBizSerial(stagePlan.getBizSerial());
        accountTrade.setTradeType(IncomeTradeType.NN.toString());
        accountTrade.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
        accountTrade.setTradeAt(DateUtils.stringToDate(info.getString("transDate"), "yyyy-MM-dd"));
        bankDockingProducer.sendProfitAccountTrade(accountTrade);
        bankDockingProducer.sendCompensateIncomeMsg(CompensateIncomeMsg.builder()
                .stageOrderNo(stagePlan.getStageOrderNo()).stageNo(stagePlan.getStageNo())
                .date(DateUtils.stringToDate(info.getString("transDate"), "yyyy-MM-dd"))
                .build());
    }
}
