package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xwbank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.bo.reconciliation.XwyhExcelPropertyIndexModel;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.ContractConstant.HUNDRED;
import static cn.caijiajia.fundcore.constant.ReconciliationConstant.PARTITION;
import static cn.caijiajia.fundcore.constant.ReconciliationConstant.TYPE_COMPENSATORY;

/**
 * 新网银行回购Excel处理listener
 */
@Slf4j
public class XwbankExcelListener extends AnalysisEventListener {

    private final List<JSONObject> datas = Lists.newArrayList();

    private XwbankCompensatoryService xwbankCompensatoryService;

    private final StagePlanService stagePlanService;


    private final StageOrderService stageOrderService;

    private final S3Service s3Service;

    private final String bankgatewayBucket;

    private final BankDockingProducer bankDockingProducer;

    private final ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    public XwbankExcelListener(XwbankCompensatoryService xwbankCompensatoryService, StagePlanService stagePlanService
            , StageOrderService stageOrderService, S3Service s3Service, String bankgatewayBucket
            , BankDockingProducer bankDockingProducer, ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter) {
        this.xwbankCompensatoryService = xwbankCompensatoryService;
        this.stagePlanService = stagePlanService;
        this.stageOrderService = stageOrderService;
        this.s3Service = s3Service;
        this.bankgatewayBucket = bankgatewayBucket;
        this.bankDockingProducer = bankDockingProducer;
        this.clearingRepayReconAgentAdapter = clearingRepayReconAgentAdapter;
    }

    @Override
    public void invoke(Object object, AnalysisContext analysisContext) {
        log.info("新网银行回购对账，对账行内容:{}", JSON.toJSONString(object));
        XwyhExcelPropertyIndexModel model = (XwyhExcelPropertyIndexModel) object;
        writeDataToTmpFile(model, (Date) analysisContext.getCustom());
        if ("整笔".equals(model.getCompMode())) {
            // 整笔代表的是回购的代偿数据
            handleRebuyData(model);
        }
        datas.add(parseModel(model, (Date) analysisContext.getCustom()));
    }

    private void writeDataToTmpFile(XwyhExcelPropertyIndexModel xwyhExcelPropertyIndexModel, Date orderDate) {
        String dateStr = DateUtils.dateToString(orderDate, DateStyle.YYYYMMDD);
        try (Writer writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(XwbankCompensatoryService.TMP_DIR + dateStr + "/" + dateStr, true), StandardCharsets.UTF_8))) {
            writer.write(appendProprety(xwyhExcelPropertyIndexModel));
            writer.write(System.getProperty("line.separator"));
            writer.flush();
        } catch (Exception e) {
            log.warn("新网银行代偿文件写入到临时文件异常", e);
        }
    }

    private String appendProprety(XwyhExcelPropertyIndexModel xwyhExcelPropertyIndexModel) {
        return xwyhExcelPropertyIndexModel.getSeqNo() + PARTITION +
                xwyhExcelPropertyIndexModel.getUserName() + PARTITION +
                xwyhExcelPropertyIndexModel.getUserIdNo() + PARTITION +
                xwyhExcelPropertyIndexModel.getUserGroup() + PARTITION +
                xwyhExcelPropertyIndexModel.getParOrderNo() + PARTITION +
                xwyhExcelPropertyIndexModel.getLoanNo() + PARTITION +
                xwyhExcelPropertyIndexModel.getMerchantId() + PARTITION +
                xwyhExcelPropertyIndexModel.getLoanAmount() + PARTITION +
                xwyhExcelPropertyIndexModel.getLoanDate() + PARTITION +
                xwyhExcelPropertyIndexModel.getTermUnit() + PARTITION +
                xwyhExcelPropertyIndexModel.getCurrentTerm() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompSum() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompPrincipal() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompInterest() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompPenaltyInterest() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompPenaltyFee() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompServiceFee() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompDate() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompMode() + PARTITION +
                xwyhExcelPropertyIndexModel.getComment();
    }

    private JSONObject parseModel(XwyhExcelPropertyIndexModel model, Date date) {
        if ("单期".equals(model.getCompMode())) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(ReconConstants.RECON_TYPE, ReconType.MARGIN.toString());
            jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
            jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(model.getCompSum()).multiply(HUNDRED).intValue());
            jsonObject.put(ReconConstants.TRANS_ID, model.getParOrderNo());
            jsonObject.put(ReconConstants.TRANS_DATE, model.getCompDate());
            jsonObject.put(ReconConstants.ORIGIN_DATA, model);
            jsonObject.put(ReconConstants.STAGE, model.getCurrentTerm());
            jsonObject.put("externalData", date);
            return jsonObject;
        }
        return null;

    }

    public void handleRebuyData(XwyhExcelPropertyIndexModel model) {
        try {
            StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(model.getParOrderNo());
            if (order != null) {
                List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());
                List<StagePlan> collect = stagePlans.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())).collect(Collectors.toList());
                collect.sort(Comparator.comparing(StagePlan::getStageNo));
                int interest = MoneyUtil.yuan2Fen(new BigDecimal(model.getCompInterest()));
                Integer fee = MoneyUtil.yuan2Fen(new BigDecimal(model.getCompPenaltyInterest())) +
                        MoneyUtil.yuan2Fen(new BigDecimal(model.getCompPenaltyFee())) + MoneyUtil.yuan2Fen(new BigDecimal(model.getCompServiceFee()));
                for (StagePlan stagePlan : collect) {
                    StagePlan updatePlan = new StagePlan();
                    updatePlan.setId(stagePlan.getId());
                    updatePlan.setFundStatus(StagePlanStatus.PAY_OFF.toString());
                    updatePlan.setFundRepaidTime(DateUtils.stringToDate(model.getCompDate(), DateStyle.YYYY_MM_DD));
                    updatePlan.setIsMargin(true);
                    Integer realInterest = interest > stagePlan.getInterest() ? stagePlan.getInterest() : Math.max(interest, 0);
                    boolean isRebuyBeginStage = isRebuyBeginStage(stagePlan, collect.size());
                    int actualAmouunt = isRebuyBeginStage ? (stagePlan.getPrincipal() + realInterest + fee) : stagePlan.getPrincipal() + realInterest;
                    updatePlan.setActualAmount(actualAmouunt);
                    updatePlan.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
                    updatePlan.setReconState(ReconResultStatus.SUCCESS.toString());
                    stagePlanService.updateByPrimaryKeySelective(updatePlan);
                    interest = interest - stagePlan.getInterest();

                    insertRepayTcCode(model, TradeTypeEnum.COMPENSATE, stagePlan);

                    // 二清代偿处理
                    clearingCompensatory(model, stagePlan.getStageNo(), actualAmouunt,
                            stagePlan.getPrincipal(), isRebuyBeginStage, realInterest, fee);
                }


                StageOrder updateOrder = new StageOrder();
                updateOrder.setId(order.getId());
                updateOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
                updateOrder.setFundRepayTime(DateUtils.stringToDate(model.getCompDate(), DateStyle.YYYYMMDD));
                stageOrderService.updateByPrimaryKeySelective(updateOrder);
            }
        } catch (Exception e) {
            log.warn("新网银行处理回购数据失败，data={}", JSONObject.toJSONString(model), e);
            throw new CjjServerException(e);
        }
    }

    public Boolean isRebuyBeginStage(StagePlan stagePlan, Integer size) {
        return stagePlan.getStageNo().equals(stagePlan.getTotalStage() - size + 1);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        datas.removeAll(Collections.singleton(null));
        Date date = (Date) analysisContext.getCustom();
        String dateStr = DateUtils.dateToString(date, DateStyle.YYYYMMDD);
        uploadFileToS3(dateStr);
    }

    private void uploadFileToS3(String dateStr) {
        String tmpFile = XwbankCompensatoryService.TMP_DIR + dateStr + "/" + dateStr;
        File file = new File(tmpFile);
        s3Service.uploadFile(bankgatewayBucket, String.format(ReconciliationConstant.RECONCILIATION_PATH, "XWBANK") + File.separator + TYPE_COMPENSATORY, file);
    }


    /**
     * 二清代偿落表
     *
     * @param model             新网回购解析数据
     * @param stageNo           分期号
     * @param actualAmount      实还
     * @param principal         本金
     * @param isRebuyBeginStage 是否为首期
     * @param interest          利息
     * @param fee               罚息
     */
    private void clearingCompensatory(XwyhExcelPropertyIndexModel model, int stageNo,
                                      int actualAmount, int principal,
                                      boolean isRebuyBeginStage, Integer interest, Integer fee) {
        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                .transStatus(TransResultStatus.SUCCESS)
                .transId(model.getParOrderNo())
                .stage(String.valueOf(stageNo))
                .reconType(ReconType.MARGIN.name())
                .totalAmount(new BigDecimal(actualAmount))
                .actualRepaidPrincipal(principal)
                .actualRepaidInterest(interest)
                .actualRepaidPenalty(isRebuyBeginStage ? fee : 0)
                .actualLabel(ClearingRepayLabelEnum.BUYBACK.getCode())
                .transDate(DateUtils.stringToString(model.getCompDate(), DateStyle.YYYY_MM_DD))
                .originData(JSON.toJSONString(model))
                .build();

        // 二清代偿对账处理
        clearingRepayReconAgentAdapter.handle(JSONObject.parseObject(JSON.toJSONString(repayReconInfo)));
    }

    private void insertRepayTcCode(XwyhExcelPropertyIndexModel model, TradeTypeEnum tradeTypeEnum, StagePlan stagePlan) {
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
        accountTrade.setTradeAt(DateUtils.stringToDate(model.getCompDate(), DateStyle.YYYY_MM_DD));
        bankDockingProducer.sendProfitAccountTrade(accountTrade);
        bankDockingProducer.sendCompensateIncomeMsg(CompensateIncomeMsg.builder()
                .stageOrderNo(stagePlan.getStageOrderNo()).stageNo(stagePlan.getStageNo())
                .date(DateUtils.stringToDate(model.getCompDate(), DateStyle.YYYY_MM_DD))
                .build());
    }
}
