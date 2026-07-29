package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.fmbank;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.bo.ReconDiffInfoBo;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.domain.ReconciliationDifLog;
import cn.caijiajia.fundcore.domain.RepayPlan;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayReconService;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;

@Slf4j
@Service
public class FmBankReconService extends RepayReconService {


    public static final String TYPE_REPAY_PLAN_NO = "repayPlanNo";
    private static final String RECON_DIFF_HBSTATUS = "hbStatus";
    private static final String RECON_DIFF_BANKSTATUS = "bankStatus";
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private Configs configs;
    @Override
    public void begin(Date orderDate, String type) {
        //1.获取文件
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(orderDate);
        String fileStr = findReconFile(dateStr, type);
        String repayPlanNoStr = findReconFile(dateStr, TYPE_REPAY_PLAN_NO);
        if (fileStr != null && repayPlanNoStr != null) {
            //2.解析文件
            List<JSONObject> repayInfolist = parseFile(fileStr, type);
            List<JSONObject> repayPlanNoList = parseFile(repayPlanNoStr, TYPE_REPAY_PLAN_NO);
            List<JSONObject> list = buildRepayList(repayInfolist, repayPlanNoList);
            log.info("文件解析完成list:{}", JSONObject.toJSONString(list));
            // 生成OSS标准文件
            buildRepayReconFile(list,dateStr);
            Map<String, Object> map = configs.getBankProperties().get(DbKeyThreadlocalStore.getBankThreadLocal());
            //3.对账
            if(map.getOrDefault("stopRepayRecon","false").equals("false")){
                reconciliation(list, orderDate);
            }
        } else {
            log.warn("对账失败,文件不存在!");
            throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
        }
    }

    /**
     * 获取还款类型
     * @param repayMode
     * @return
     */
    private String getRepayType(String repayMode){
        //'还款类型：N:正常还款,A:提前还当期,S:提前结清,E:逾期还款,P:部分还款'
        switch (repayMode){
            case "1":
                return "N";
            case "2":
                return "E";
            case"3":
                return "P";
            case "4":
                return "S";
            default:
                return "N";
        }
    }

    /**
     * 获取结清状态
     * @param reconType
     * @param transId
     * @param stage
     * @return
     */
    private String getSettleStatus(String reconType,String transId,String stage){
        if(ClearingRepayLabelEnum.COMPENSATORY.getCode().equals(reconType) || ClearingRepayLabelEnum.BUYBACK.getCode().equals(reconType)){
            return "S";
        }
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(transId);
        if(stageOrder == null){
            return "";
        }
        RepayPlanItemBo repayPlanItemBo =  repayPlanService.getRepayPlanByOrderNo(stageOrder.getStageOrderNo(),Integer.valueOf(stage));
        if(repayPlanItemBo!=null && ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == repayPlanItemBo.getFundStatus()){
            return "S";
        }
        return "U";
    }
    //资方还款号|资方借据号|还款期次|还款状态|结清状态｜还款成功日期|还款类型|还款方式|实结类型|还款总金额
    // |减免金额|实结本金|实结利息|实结罚息|实结手续费|实结提前结清违约金|实结逾期违约金|实结保费|资方元数据
    //dstKeys = "bankRepayNo|bankTransNo|stageNo|transStatus|settleStatus|transDate|repayType|repayMode|actualType|transTotalAmount|reduAmount|actualRepaidPrincipal|actualRepaidInterest|actualRepaidPenalty" +
    //          "|actualRepaidFee|actualRepaidBreachEarlySettle|actualRepaidBreachOverdue|actualRepaidCharge|originData"
    /**
     * 生成S3
     * @param list
     */
    private void buildRepayReconFile(List<JSONObject> list,String dateStr){
        try{
            StringBuilder sb = new StringBuilder();
            list.forEach(jsonObject -> {
//                StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(jsonObject.getString("transId"));
//                // 灵活还款非代偿，需要排除
//                if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(stageOrder.getAssetId()) && !ClearingRepayLabelEnum.COMPENSATORY.getCode().equals(jsonObject.getString("actualLabel"))) {
//                    log.info("富民灵活还款排除改记录 {}", jsonObject);
//                    return;
//                }
                //资方还款号
                sb.append(jsonObject.getString("repayNo")).append(SPLIT_SYMBOL_2)
                //资方借据号
                .append(jsonObject.getString("transId")).append(SPLIT_SYMBOL_2)
                //还款期次
                .append(Integer.valueOf(jsonObject.getString("stage"))).append(SPLIT_SYMBOL_2)
                //还款状态
                .append("S").append(SPLIT_SYMBOL_2)
                //结清状态
                .append(getSettleStatus(jsonObject.getString("actualLabel"),jsonObject.getString("transId"),jsonObject.getString("stage"))).append(SPLIT_SYMBOL_2)
                //还款成功日期
                .append(jsonObject.getString("transDate")).append(SPLIT_SYMBOL_2)
                //还款类型
                .append(getRepayType(jsonObject.getString("repayMode"))).append(SPLIT_SYMBOL_2)
                //还款方式
                .append("").append(SPLIT_SYMBOL_2)
                //实结类型
                .append(jsonObject.getString("actualLabel").toUpperCase()).append(SPLIT_SYMBOL_2)
                // 还款总金额
                .append(jsonObject.getBigDecimal("totalAmount").intValue()).append(SPLIT_SYMBOL_2)
                //减免金额
                .append(0).append(SPLIT_SYMBOL_2)
                //实结本金
                .append(jsonObject.getInteger("actualRepaidPrincipal")).append(SPLIT_SYMBOL_2)
                //实结利息
                .append(jsonObject.getInteger("actualRepaidInterest")).append(SPLIT_SYMBOL_2)
                //实结罚息
                .append(jsonObject.getInteger("actualRepaidPenalty")).append(SPLIT_SYMBOL_2)
                //实结手续费
                .append(jsonObject.getInteger("actualRepaidFee")).append(SPLIT_SYMBOL_2)
                //实结提前结清违约金|
                .append(0).append(SPLIT_SYMBOL_2)
                //实结逾期违约金|
                .append(0).append(SPLIT_SYMBOL_2)
                //实结保费|
                .append(0).append(SPLIT_SYMBOL_2)
                //资方元数据
                .append(jsonObject.getString("originData")).append(CommonConstant.LINE_SEPERATOR);
            });
            updatePlanFile(DbKeyThreadlocalStore.getBankThreadLocal(),sb.toString(),dateStr);
        }catch (Exception e){
            log.warn("FmBankReconService_buildRepayReconFile,{},{}",JSONObject.toJSONString(list),e);
        }
    }

    private void updatePlanFile(String bank,String content, String date) {
        // 约定上传路径为：Reconciliation_资方名称/对账类型/日期/文件名
        //Reconciliation_MSFUND/standard/REPAY/${CURR_DATE#DATE:yyyyMMdd|-1}
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append("Reconciliation_");
        fileNameBuilder.append(bank).append("/");
        fileNameBuilder.append("standard").append("/");
        fileNameBuilder.append(ReconFileType.REPAY.name()).append("/");
        fileNameBuilder.append(date);
        if (!s3FileTransferService.uploadStrings(fileNameBuilder.toString(),
                ReconciliationConstant.TYPE_REPAY, content)) {
            log.warn("富民planfile上传S3失败:{}", fileNameBuilder);
        } else {
            log.info("富民planfile上传S3成功:{}", fileNameBuilder);
        }
    }

    private List<JSONObject> buildRepayList(List<JSONObject> repayInfolist, List<JSONObject> repayPlanNoList) {
        List<JSONObject> list = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(repayInfolist) && CollectionUtils.isNotEmpty(repayPlanNoList)) {
            for (JSONObject repayPlanJson : repayPlanNoList) {
                String planRepayNo = repayPlanJson.getString("repayNo");
                for (JSONObject repayInfoJson : repayInfolist) {
                    String repayNo = repayInfoJson.getString("repayNo");
                    if (repayNo.equals(planRepayNo)) {
                        repayPlanJson.putAll(repayInfoJson);
                        list.add(repayPlanJson);
                    }
                }
            }
        }
        return list;
    }

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(object.getString(ReconConstants.TRANS_ID));
        if (stageOrder == null) {
            return false;
        }
        StagePlan stagePlan = this.stagePlanService.getStagePlan(stageOrder.getStageOrderNo(), object.getInteger(ReconConstants.STAGE));
        if (stagePlan == null && TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
            reconCounts.getBankRepayCount().getAndIncrement();
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.HB_SINGLE_OUT.toString());
            reconCounts.getHbRepaySingleOutCount().getAndIncrement();
            reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger(ReconConstants.TRANS_AMT));
            return true;
        }  else {
            map.put(ReconConstants.STAGE_PLAN, stagePlan);
            if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
                reconCounts.getHbRepayCount().getAndIncrement();
                if (stagePlan.getActualAmount() != null) {
                    reconCounts.getHbRepayAmt().getAndAdd((long) stagePlan.getActualAmount());
                }
            }

            if (TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
                reconCounts.getBankRepayCount().getAndIncrement();
                reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger(ReconConstants.TRANS_AMT));
                saveActualAmount(stagePlan, stageOrder, object.getInteger(ReconConstants.TRANS_AMT), getRepaidTime(object.getString(ReconConstants.TRANS_DATE)), object.getString("reconType"));
            }

            return false;
        }
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        if (this.compareRepay(map)) {
            JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
            if (TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
                reconCounts.getRepaySuccessCount().getAndIncrement();

                try {
                    insertRepayTcCode(map, TradeTypeEnum.PROFIT);
                } catch (Exception var5) {
                    log.warn(DbKeyThreadlocalStore.getBankThreadLocal() + "插入分润tc错误", var5);
                }
            }

            return true;
        } else {
            reconCounts.getRepayDifCount().getAndIncrement();
            return false;
        }
    }

//    @Override
//    protected void droppedAfter(Map<String, Object> map, ReconCounts reconCounts) {
//        try {
//            if (!ifClearing()) {
//                return;
//            }
//
//            JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
//            log.info("FmBankReconService droppedAfter-object:{}",object.toJSONString());
//            if (object.getString("reconType").equals(ReconType.MARGIN.name())) {
//                log.info("FmBankReconService droppedAfter-ClearingRepayLabelEnum:{}",ClearingRepayLabelEnum.COMPENSATORY);
//                clearingRepayReconAgentAdapter.handleMargin(object, ClearingRepayLabelEnum.COMPENSATORY);
//            } else {
//                object.put(ClearingReconConstant.ACTUAL_LABEL, Optional.ofNullable(object.get(ClearingReconConstant.ACTUAL_LABEL)).orElse(map.get(ClearingReconConstant.ACTUAL_LABEL)));
//                clearingRepayReconAgentAdapter.handle(object, ClearingRepayReconOperationContext.builder().ifAccum(ifAccum()).build());
//            }
//        } catch (Exception e) {
//            log.warn("二清对账处理异常：", e);
//        }
//
//    }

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

        if (!reconResult) {
            addReconDifferent(map, jsonObj, stagePlan, ReconDifType.AMOUNT_DIF);
        } else {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.SUCCESS.name());
        }

        return reconResult;
    }

    @Override
    public void saveDif2DB(Map<String, Object> map, Date orderDate) {
        ReconciliationDifLog record = new ReconciliationDifLog();
        if (map.get("bankData") != null) {
            JSONObject object = (JSONObject) map.get("bankData");
            record.setInboundId(object.getString("transId"));
            record.setBankOriginalData(JSONObject.toJSONString(object));
        }

        if (map.get("difData") != null) {
            record.setDifferentData(map.get("difData") == null ? "" : map.get("difData").toString());
        }

        StringBuilder sb = new StringBuilder();
        StagePlan stagePlan = (StagePlan) map.get("stagePlan");
        if (stagePlan != null) {
            sb.append(stagePlan.getStageOrderNo());
            record.setHbOriginalData(JSONObject.toJSONString(stagePlan));
            record.setHbStageOrderNo(sb.toString());
        }
        record.setType(map.get("reconDifType") == null ? "" : map.get("reconDifType").toString());
        record.setTradeType(map.get("reconType") == null ? "" : map.get("reconType").toString());
        record.setReconDate(new Date());
        record.setOrderDate(orderDate);
        record.setModifiedTime(new Date());
        record.setChannel(DbKeyThreadlocalStore.getBankThreadLocal());
        this.reconciliationDifLogMapper.insert(record);
        ReconDiffInfoBo reconDiffInfoBo = new ReconDiffInfoBo();
        BeanUtils.copyProperties(record, reconDiffInfoBo);
        this.bankDockingProducer.sendReconDiffInfo(reconDiffInfoBo);
    }

    private void addReconDifferent(Map<String, Object> map, JSONObject jsonObj, StagePlan stagePlan,
                                   ReconDifType reconDifType) {
        map.put(ReconConstants.RECON_DIF_TYPE, reconDifType);
        map.put(ReconConstants.DIF_DATA, differentData(jsonObj, stagePlan));
        map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.name());
    }

    protected String differentData(JSONObject jsonObj, StagePlan stagePlan) {
        JSONObject json = new JSONObject();
        String transResult = TransResultStatus.UNKNOWN.name();
        if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
            transResult = TransResultStatus.SUCCESS.toString();
        } else if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.FAIL.toString())
                || stagePlan.getHbStatus().equals(StagePlanStatusEnum.LENDING.toString())) {
            transResult = TransResultStatus.FAILED.toString();
        }
        if (!jsonObj.getString(ReconConstants.TRANS_STATUS).equals(transResult)) {
            json.put(RECON_DIFF_HBSTATUS, transResult);
            json.put(RECON_DIFF_BANKSTATUS, jsonObj.getString(ReconConstants.TRANS_STATUS));
            return json.toJSONString();
        } else {
            return json.toJSONString();
        }
    }

    protected void saveActualAmount(StagePlan stagePlan, StageOrder stageOrder, Integer actualAmount, Date repaidTime, String reconType) {
        if (stagePlan != null) {
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setId(stagePlan.getId());
            updateStagePlan.setActualAmount(actualAmount);
            updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setFundRepaidTime(repaidTime);
            updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
            if (reconType.equals(ReconType.MARGIN.name())) {
                updateStagePlan.setIsMargin(true);
            }
            updateStagePlan.setFundRepaidTime(repaidTime);
            stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
            if (StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getFundStatus())) {
                updateStageOrder(stageOrder, repaidTime, stagePlan.getStageNo());
            }
        }
    }

    private void updateStageOrder(StageOrder order, Date repaidTime, Integer maxStageNo) {
        if (StagePlanStatusEnum.LENDING.name().equals(order.getFundStatus()) && maxStageNo.equals(order.getTotalStage())) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            updateOrder.setFundRepayTime(repaidTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

    @Override
    protected void insertRepayTcCode(Map<String, Object> map, TradeTypeEnum tradeTypeEnum) {
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);
        StageOrder stageOrder = this.stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        if (stagePlan != null) {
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
            accountTrade.setTradeAt(getRepaidTime(object.getString("transDate")));
            if (object.getString("reconType").equals(ReconType.MARGIN.name())) {
                accountTrade.setType(TradeTypeEnum.COMPENSATE.toString());
                accountTrade.setDirection(TradeTypeEnum.COMPENSATE.getDirection().toString());
                accountTrade.setTcCode(TradeTypeEnum.COMPENSATE.getTcCode());
                this.bankDockingProducer.sendCompensateIncomeMsg(CompensateIncomeMsg.builder()
                        .stageOrderNo(stagePlan.getStageOrderNo())
                        .stageNo(stagePlan.getStageNo())
                        .date(getRepaidTime(object.getString("transDate")))
                        .build());
            } else {
                this.bankDockingProducer.sendProfitAccountTrade(accountTrade);
            }

        }
    }

    @Override
    protected List<String> getRepaySubTransTypeList() {
        return Lists.newArrayList("REPAY", "INCOME");
    }

    @Override
    protected BankEnum getBank() {
        return BankEnum.FMBANK;
    }
}
