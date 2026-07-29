package cn.caijiajia.fundcore.job.reconciliation.jmx;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.jmx.JmxRepayAndTransferService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.jmx.JmxCompensateService;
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

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * @Description: 金美信代偿对账
 * @Author: zhanghua
 * @CreateDate: 2019-09-03 14:47
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-09-03 14:47
 * @UpdateRemark:
 * @Version: 1.0
 */

@Slf4j
@JobInfo(jobName = "jmxCompensateReconJob")
public class JmxCompensateReconJob extends FundcoreJobExecutor {

    @Autowired
    public JmxCompensateService jmxCompensateService;
    @Autowired
    private JmxRepayAndTransferService jmxRepayAndTransferService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BankDockingProducer bankDockingProducer;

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
            String fileStr = jmxCompensateService.findReconFile(dateStr, ReconciliationConstant.TYPE_COMPENSATE);
            if (StringUtils.isNotBlank(fileStr)) {
                //2.解析文件
                List<JSONObject> list = jmxCompensateService.parseFile(fileStr, ReconciliationConstant.TYPE_COMPENSATE);
                if (CollectionUtils.isNotEmpty(list)) {
                    list.forEach(info -> {
                        if ("00000".equals(info.getString("result"))) {
                            StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(info.getString("loanNo"));
                            StagePlan plan = stagePlanService.getStagePlanByStage(order.getStageOrderNo(), info.getInteger("stageNo"));
                            if (plan != null) {
                                StagePlan updatePlan = new StagePlan();
                                updatePlan.setId(plan.getId());
                                updatePlan.setIsMargin(true);
                                updatePlan.setOverFee(MoneyUtil.yuan2Fen(new BigDecimal(info.getString("interest"))));
                                updatePlan.setActualAmount(MoneyUtil.yuan2Fen(new BigDecimal(info.getString("marginAmt"))));
                                updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                                updatePlan.setUpdatedAt(new Date());
                                updatePlan.setReconState(ReconResultStatus.SUCCESS.toString());
                                updatePlan.setFundRepaidTime(DateUtils.stringToDate(info.getString("marginDate"), "yyyyMMdd"));
                                stagePlanService.updateByPrimaryKeySelective(updatePlan);
                                insertRepayTcCode(info, TradeTypeEnum.COMPENSATE, plan);
                            }
                        }
                    });
                    createRecon(dateStr);
                } else {
                    log.warn("{}解析文件失败", ReconciliationConstant.TYPE_COMPENSATE);
                    throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
                }
            }
        } catch (Exception e) {
            log.warn("{}文件内容为空", ReconciliationConstant.TYPE_COMPENSATE);
            throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
        }
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.JMX.name());
        return externalData;
    }

    /***
     *  创建对账后结果文件并上传到资方
     * @param externalData
     */
    @Override
    protected void createRecon(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        //1.获取文件
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(date);
        jmxRepayAndTransferService.genAndTransfer(dateStr, DbKeyThreadlocalStore.getBankThreadLocal(), FileGenTypeEnum.WAITWITHHOLDFILE);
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
        accountTrade.setAmount(MoneyUtil.yuan2Fen(new BigDecimal(info.getString("marginAmt"))));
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
