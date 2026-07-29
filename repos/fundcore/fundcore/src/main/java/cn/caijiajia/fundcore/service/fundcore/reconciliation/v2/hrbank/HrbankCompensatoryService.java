package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.hrbank;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank.HtbankCompensateService;
import cn.caijiajia.fundcore.service.recon.file.parser.compensatory.impl.HrbankCompensatoryAnalysisService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum.PAY_OFF;

/**
 * 华瑞银行代偿回购处理
 */
@Slf4j
@Service
public class HrbankCompensatoryService {

    @Autowired
    private HtbankCompensateService compensateService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BankDockingProducer bankDockingProducer;
    @Autowired
    private HrbankCompensatoryAnalysisService hrbankCompensatoryAnalysisService;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Transactional(rollbackFor = Exception.class)
    public void executeInternal(String dateStr) {
        String fileStr = compensateService.findReconFile(dateStr, ReconciliationConstant.TYPE_COMPENSATORY);
        if (fileStr == null) {
            return;
        }
        List<JSONObject> list = hrbankCompensatoryAnalysisService.parseFile(fileStr, ReconciliationConstant.TYPE_COMPENSATORY);
        list.forEach(info -> {
            RepayReconInfo reconInfo = JSON.toJavaObject(info, RepayReconInfo.class);
            if (TransResultStatus.SUCCESS.equals(reconInfo.getTransStatus())) {
                StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(reconInfo.getTransId());
                if (Objects.isNull(order)) {
                    return;
                }
                StagePlan stagePlan = stagePlanService.getStagePlan(order.getStageOrderNo(), Integer.valueOf(reconInfo.getStage()));
                Date fundRepaidDate = DateUtils.stringToDate(reconInfo.getTransDate(), "yyyy-MM-dd");

                StagePlan updatePlan = new StagePlan();
                updatePlan.setId(stagePlan.getId());
                //实际还款总金额，注意继承AbstractRepayResultAnalysisService进行了金额拆分
                //reconInfo.getTotalAmount() : 实际还款总金额
                updatePlan.setActualAmount(reconInfo.getTotalAmount().intValue());
                updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updatePlan.setReconState(ReconResultStatus.SUCCESS.toString());
                updatePlan.setFundRepaidTime(fundRepaidDate);
                updatePlan.setIsMargin(true);
                updatePlan.setFundPreStatus(StringUtils.equals(reconInfo.getActualLabel(), ClearingRepayLabelEnum.BUYBACK.getCode()) ?
                        ClearingRepayLabelEnum.BUYBACK.getCode() : null);
                stagePlanService.updateByPrimaryKeySelective(updatePlan);

                insertRepayTcCode(reconInfo, stagePlan);

                // 二清代偿处理
                clearingCompensatory(reconInfo, stagePlan);

                // 订单状态更新为结清
                if (Integer.valueOf(reconInfo.getStage()).equals(order.getTotalStage())) {
                    StageOrder updateRecord = new StageOrder();
                    updateRecord.setFundStatus(PAY_OFF.name());
                    updateRecord.setFundRepayTime(new Date());
                    updateRecord.setId(order.getId());
                    stageOrderService.updateByPrimaryKeySelective(updateRecord);
                }
            }
        });
    }

    /**
     * 二清代偿落表
     *
     * @param repayReconInfo {@link RepayReconInfo}
     * @param stagePlan      还款计划
     */
    private void clearingCompensatory(RepayReconInfo repayReconInfo, StagePlan stagePlan) {
        repayReconInfo.setStage(stagePlan.getStageNo().toString());

        repayReconInfo.setActualRepaidTotalAmount(repayReconInfo.getTotalAmount().intValue());
        repayReconInfo.setActualRepaidPrincipal(repayReconInfo.getActualRepaidPrincipal());
        repayReconInfo.setActualRepaidInterest(repayReconInfo.getActualRepaidInterest());
        repayReconInfo.setActualRepaidPenalty(repayReconInfo.getActualRepaidPenalty());
        repayReconInfo.setActualLabel(repayReconInfo.getActualLabel());

        // 二清代偿对账处理
        clearingRepayReconAgentAdapter.handle(JSONObject.parseObject(JSON.toJSONString(repayReconInfo)));
    }

    private void insertRepayTcCode(RepayReconInfo info, StagePlan stagePlan) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        AccountTradeReq accountTrade = new AccountTradeReq();
        accountTrade.setHbOrderNo(stageOrder.getStageOrderNo());
        accountTrade.setHbPlanNo(stagePlan.getStagePlanNo());
        accountTrade.setFundReceiptNo(stageOrder.getLoanReceiptNo());
        accountTrade.setStage(stagePlan.getStageNo());
        accountTrade.setType(TradeTypeEnum.COMPENSATE.toString());
        accountTrade.setDirection(TradeTypeEnum.COMPENSATE.getDirection().toString());
        accountTrade.setTcCode(TradeTypeEnum.COMPENSATE.getTcCode());
        accountTrade.setAmount(stagePlan.getActualAmount());
        accountTrade.setBizSerial(stagePlan.getBizSerial());
        accountTrade.setTradeType(IncomeTradeType.NN.toString());
        accountTrade.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
        accountTrade.setTradeAt(DateUtils.stringToDate(info.getTransDate(), "yyyy-MM-dd"));
        bankDockingProducer.sendProfitAccountTrade(accountTrade);
        bankDockingProducer.sendCompensateIncomeMsg(CompensateIncomeMsg.builder()
                .stageOrderNo(stagePlan.getStageOrderNo()).stageNo(stagePlan.getStageNo())
                .date(DateUtils.stringToDate(info.getTransDate(), "yyyy-MM-dd"))
                .build());
    }
}
