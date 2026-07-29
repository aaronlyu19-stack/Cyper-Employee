package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.bo.ReconDiffInfoBo;
import cn.caijiajia.bankgateway.common.bo.ReconResultBo;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.domain.ReconciliationDifLog;
import cn.caijiajia.fundcore.domain.ReconciliationSummary;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

import static cn.caijiajia.bankgateway.common.constant.ReconConstants.BANK_DATA;

/**
 * Created by zhanghao on 2019/8/16.
 */
@Slf4j
@Service
public class CompensatoryReconService extends CommonReconService {

    @Autowired
    protected CreditLimitService creditLimitService;

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get(BANK_DATA);
        return Optional.ofNullable(getStagePlan(object)).map(stagePlan -> {
            map.put(ReconConstants.STAGE_PLAN, stagePlan);
            // 如果还呗stagePlan的hbStatus是LENDING,则记录还呗需要代偿，代偿金额是totalAmount, 资方传入代偿金额是transAmt
            if (TransResultStatus.SUCCESS.toString().equals(convertLoanHbStatus(stagePlan.getHbStatus()).toString())) {
                reconCounts.getHbCompensatoryCount().getAndIncrement();
                reconCounts.getHbCompensatoryAmt().getAndAdd(getHbNeedCompensatoryAmount(stagePlan));
            }
            reconCounts.getBankCompensatoryCount().getAndIncrement();
            reconCounts.getBankCompensatoryAmt().getAndAdd(object.getInteger(ReconConstants.TRANS_AMT));
            return false;
        }).orElseGet(() -> {
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.HB_SINGLE_OUT);
            reconCounts.getBankCompensatoryCount().getAndIncrement();
            reconCounts.getBankCompensatoryAmt().getAndAdd(object.getInteger(ReconConstants.TRANS_AMT));
            reconCounts.getHbCompensatorySingleOutCount().getAndIncrement();
            return true;
        });
    }

    // 获取还呗的未对账的stagePlan
    protected StagePlan getStagePlan(Map<String, Object> map) {
        List<StagePlan> stagePlans = stagePlanService.select4Rec(map, getFreeFeeDays(), ReconResultStatus.UNRECON.toString());
        return CollectionUtils.isNotEmpty(stagePlans) ? stagePlans.get(0) : null;
    }

    // 单条差异直接插入到对账差异表中
    @Override
    public void saveDif2DB(Map<String, Object> map, Date orderDate) {
        ReconciliationDifLog record = new ReconciliationDifLog();
        Optional.ofNullable(map.get(BANK_DATA)).ifPresent(object -> record.setBankOriginalData(JSONObject.toJSONString(object)));
        if (map.get(ReconConstants.STAGE_PLAN) != null) {
            StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);
            record.setHbOriginalData(JSONObject.toJSONString(stagePlan));
            record.setHbStageOrderNo(stagePlan.getStageOrderNo());
            record.setHbStagePlanNo(stagePlan.getStagePlanNo());
        }
        Optional.ofNullable(map.get(ReconConstants.DIF_DATA)).ifPresent(diffData -> record.setDifferentData(diffData.toString()));
        record.setType(map.get(ReconConstants.RECON_DIF_TYPE) == null ? "" : map.get(ReconConstants.RECON_DIF_TYPE).toString());
        record.setTradeType(map.get(ReconConstants.RECON_TYPE) == null ? "" : map.get(ReconConstants.RECON_TYPE).toString());
        record.setReconDate(new Date());
        record.setOrderDate(orderDate);
        record.setModifiedTime(new Date());
        record.setChannel(DbKeyThreadlocalStore.getBankThreadLocal());

        reconciliationDifLogMapper.insertSelective(record);
        updateReconStatus(map);

        ReconDiffInfoBo reconDiffInfoBo = new ReconDiffInfoBo();
        BeanUtils.copyProperties(record, reconDiffInfoBo);
        bankDockingProducer.sendReconDiffInfo(reconDiffInfoBo);
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        // 获取宽限期
        Integer gracePeriod = getFreeFeeDays();

        JSONObject object = (JSONObject) map.get(BANK_DATA);
        StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);

        Date endDate = stagePlan.getRepayDate();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.DAY_OF_MONTH, calendar.get(Calendar.DAY_OF_MONTH) - gracePeriod);
        Date ac = calendar.getTime();
        insertRepayTcCode(map, TradeTypeEnum.COMPENSATE);
        // 如果代偿时间未超过宽限期
        if (endDate.after(ac)) {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.WRONG_DEBIT);
            JSONObject json = new JSONObject();
            json.put("failReason", "未到扣保证金时间");
            map.put(ReconConstants.DIF_DATA, json.toJSONString());
            reconCounts.getCompensatoryDifCount().getAndIncrement();
            return false;
        }
        if (!compareAmount(object.getInteger(ReconConstants.TRANS_AMT), stagePlan)) {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.AMOUNT_DIF);
            JSONObject json = new JSONObject();
            json.put("hbAmount", stagePlan.getTotalAmount().toString());
            json.put("bankAmount", object.getInteger(ReconConstants.TRANS_AMT).toString());
            map.put(ReconConstants.DIF_DATA, json.toJSONString());
            reconCounts.getCompensatoryDifCount().getAndIncrement();
            return false;
        }
        reconCounts.getCompensatorySuccessCount().getAndIncrement();
        map.put(ReconConstants.RECON_STATUS, ReconResultStatus.SUCCESS.toString());
        return true;
    }

    protected boolean compareAmount(Integer bankAmount, StagePlan stagePlan) {
        return bankAmount.equals(getHbNeedCompensatoryAmount(stagePlan));
    }

    protected void insertRepayTcCode(Map<String, Object> map, TradeTypeEnum tradeTypeEnum) {
        JSONObject object = (JSONObject) map.get(BANK_DATA);
        StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        AccountTradeReq accountTrade = new AccountTradeReq();
        accountTrade.setHbOrderNo(stageOrder.getStageOrderNo());
        accountTrade.setHbPlanNo(stagePlan.getStagePlanNo());
        accountTrade.setFundReceiptNo(stageOrder.getLoanReceiptNo());
        accountTrade.setStage(stagePlan.getStageNo());
        accountTrade.setType(tradeTypeEnum.toString());
        accountTrade.setDirection(tradeTypeEnum.getDirection().toString());
        accountTrade.setTcCode(tradeTypeEnum.getTcCode());
        accountTrade.setAmount(object.getInteger(ReconConstants.TRANS_AMT));
        accountTrade.setBizSerial(stagePlan.getBizSerial());
        accountTrade.setTradeType(IncomeTradeType.NN.toString());
        accountTrade.setFund(getBank().toString());
        accountTrade.setTradeAt(getRepaidTime(object.getString(ReconConstants.TRANS_DATE)));
        bankDockingProducer.sendProfitAccountTrade(accountTrade);
        bankDockingProducer.sendCompensateIncomeMsg(CompensateIncomeMsg.builder()
                .stageOrderNo(stagePlan.getStageOrderNo()).stageNo(stagePlan.getStageNo())
                .date(getRepaidTime(object.getString(ReconConstants.TRANS_DATE)))
                .build());
    }

    @Override
    public void updateReconStatus(Map<String, Object> map) {
        if (map.get(ReconConstants.STAGE_PLAN) == null) {
            return;
        }
        JSONObject object = (JSONObject) map.get(BANK_DATA);
        StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);
        StagePlan newStagePlan = new StagePlan();
        newStagePlan.setId(stagePlan.getId());
        Optional.ofNullable(map.get(ReconConstants.RECON_STATUS)).ifPresent(state -> newStagePlan.setReconState(state.toString()));
        if (object != null) {
            if (TransResultStatus.SUCCESS.toString().equals(object.get(ReconConstants.TRANS_STATUS).toString())) {
                newStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                newStagePlan.setActualAmount(object.getInteger(ReconConstants.TRANS_AMT));
                newStagePlan.setFundRepaidTime(getRepaidTime(object.getString(ReconConstants.TRANS_DATE)));
                newStagePlan.setIsMargin(true);
            }
            stagePlanService.updateByPrimaryKeySelective(newStagePlan);
            // 代偿成功后 ，更新PAY_OFF状态后，刷新可用额度
            if (TransResultStatus.SUCCESS.toString().equals(object.get(ReconConstants.TRANS_STATUS).toString())) {
                StagePlan stagePlanOrd = stagePlanService.selectByPrimaryKey(newStagePlan.getId());
                // 查询对应的订单信息
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlanOrd.getStageOrderNo());
                creditLimitService.updateCreditLimitByEventListener(stageOrder.getFund(), stageOrder.getUid(), "CompensatoryReconService", stageOrder.getAssetId());
            }
        } else {
            log.info("代偿数据异常:" + JSONObject.toJSONString(map));
        }
    }

    protected Date getRepaidTime(String dateStr) {
        try {
            if(StringUtils.isNotBlank(dateStr)){
                if(dateStr.length()>8){
                    return new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
                }
                return new SimpleDateFormat("yyyyMMdd").parse(dateStr);
            }
            return null;
        } catch (Exception e) {
            log.warn("CompensatoryReconService代偿文件日期转换异常，{}",dateStr);
            return null;
        }
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        List<StagePlan> stagePlanList = stagePlanService.selectOverdueList(orderDate, getFreeFeeDays(), ReconResultStatus.UNRECON.toString());
        updateBankDropped(reconCounts, orderDate, stagePlanList);
    }

    protected void updateBankDropped(ReconCounts reconCounts, Date orderDate, List<StagePlan> stagePlans) {
        for (StagePlan stagePlan : stagePlans) {
            reconCounts.getHbCompensatoryCount().getAndIncrement();
            reconCounts.getHbCompensatoryAmt().getAndAdd(stagePlan.getTotalAmount());
            reconCounts.getBankCompensatorySingleOutCount().getAndIncrement();
            Map<String, Object> map = Maps.newHashMap();
            map.put(ReconConstants.STAGE_PLAN, stagePlan);
            map.put(ReconConstants.RECON_TYPE, ReconType.MARGIN.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.BANK_SINGLE_OUT);
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL);
            saveDif2DB(map, orderDate);
        }
    }

    protected Integer getFreeFeeDays() {
        return 3;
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

    @Override
    protected BankEnum getBank() {
        return null;
    }

    private static TransResultStatus convertLoanHbStatus(String hbStatus) {
        if (StringUtils.isEmpty(hbStatus) || StageOrderStatus.UNKNOWN.toString().equals(hbStatus)) {
            return TransResultStatus.UNKNOWN;
        }
        return StageOrderStatus.FAILED.toString().equals(hbStatus) ? TransResultStatus.FAILED : TransResultStatus.SUCCESS;
    }

    /**
     * 获取还呗需要代偿的金额
     * @param stagePlan
     */
    protected Integer getHbNeedCompensatoryAmount(StagePlan stagePlan) {
        return stagePlan.getTotalAmount();
    }

    protected ClearingRepayLabelEnum getClearingRepayLabel() {
        return ClearingRepayLabelEnum.COMPENSATORY;
    }

    @Override
    protected void droppedAfter(Map<String, Object> map, ReconCounts reconCounts) {
        try {
            if(!ifClearing()) {
                return;
            }
            JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
            StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);
            if(stagePlan == null) {
                return;
            }
            object.put(ReconConstants.STAGE_ORDER, stagePlan.getStageOrderNo());
            object.put(ReconConstants.STAGE, stagePlan.getStageNo());
            object.put(ClearingReconConstant.ACTUAL_LABEL, getClearingRepayLabel().getCode());
            clearingRepayReconAgentAdapter.handle(object, ClearingRepayReconOperationContext.builder().ifAccum(ifAccum()).build());
        } catch (Exception e) {
            log.warn("二清对账处理异常：", e);
        }

    }


}
