package cn.caijiajia.fundcore.job.reconciliation.htbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank.HtbankCompensateService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * @Description: 华通代偿文件解析
 * @Author: zhanghua
 * @CreateDate: 2019/11/27 3:08 下午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/11/27 3:08 下午
 * @UpdateRemark:
 * @Version: 1.0
 */

@Slf4j
@JobInfo(jobName = "htbankCompensateReconJob")
public class HtbankCompensateReconJob extends FundcoreJobExecutor {
    @Autowired
    private HtbankCompensateService htbankCompensateService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BankDockingProducer bankDockingProducer;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Override
    protected void executeInternal(String externalData) {
        try {
            Date date;
            if (StringUtils.isNotBlank(externalData)) {
                date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
            } else {
                date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
            }
            //1.获取文件
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String dateStr = sdf.format(date);
            String fileStr = htbankCompensateService.findReconFile(dateStr, ReconciliationConstant.TYPE_COMPENSATE);
            log.info("执行{}代偿文件", dateStr);
            if (StringUtils.isNotBlank(fileStr)) {
                //2.解析文件
                List<JSONObject> list = htbankCompensateService.parseFile(fileStr, ReconciliationConstant.TYPE_COMPENSATE);
                if (CollectionUtils.isNotEmpty(list)) {
                    list.forEach(info -> {
                        log.info("代偿文件内容{}", JSONObject.toJSONString(info));
                        if ("00000".equals(info.getString("result"))) {
                            StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(info.getString("loanNo"));
                            StagePlan plan = stagePlanService.getStagePlanByStage(order.getStageOrderNo(), info.getInteger("stageNo"));
                            if (plan != null) {
                                StagePlan updatePlan = new StagePlan();
                                updatePlan.setId(plan.getId());
                                updatePlan.setIsMargin(true);
                                updatePlan.setOverFee(MoneyUtil.yuan2Fen(info.getBigDecimal("interest")));
                                updatePlan.setActualAmount(MoneyUtil.yuan2Fen(info.getBigDecimal("marginAmt")));
                                updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                                updatePlan.setFundRepaidTime(DateUtils.stringToDate(info.getString("marginDate"), DateStyle.YYYY_MM_DD));
                                stagePlanService.updateByPrimaryKeySelective(updatePlan);
                                insertRepayTcCode(info, TradeTypeEnum.COMPENSATE, plan);

                                // 二清代偿更新
                                updateClearingCompensate(info);
                            }
                        }
                    });
                } else {
                    log.warn("{}解析文件失败", ReconciliationConstant.TYPE_COMPENSATE);
                    throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
                }
            }
        } catch (CjjServerException e) {
            log.warn("{}文件内容为空", ReconciliationConstant.TYPE_COMPENSATE);
            throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
        }
    }

    private void updateClearingCompensate(JSONObject data) {
        clearingRepayReconAgentAdapter.handleMargin(data, ClearingRepayLabelEnum.COMPENSATORY);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HTBANK.name());
        return externalData;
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
        accountTrade.setAmount(MoneyUtil.yuan2Fen(info.getBigDecimal("marginAmt")));
        accountTrade.setBizSerial(stagePlan.getBizSerial());
        accountTrade.setTradeType(IncomeTradeType.NN.toString());
        accountTrade.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
        accountTrade.setTradeAt(DateUtils.stringToDate(info.getString("marginDate"), "yyyy-MM-dd"));
        bankDockingProducer.sendProfitAccountTrade(accountTrade);
        bankDockingProducer.sendCompensateIncomeMsg(CompensateIncomeMsg.builder()
                .stageOrderNo(stagePlan.getStageOrderNo()).stageNo(stagePlan.getStageNo())
                .date(DateUtils.stringToDate(info.getString("marginDate"), "yyyy-MM-dd"))
                .build());
    }
}
