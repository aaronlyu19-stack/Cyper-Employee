package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.ccicbank;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.bo.ReconDiffInfoBo;
import cn.caijiajia.bankgateway.common.bo.ReconResultBo;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.mapper.ReconciliationSummaryMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CommonReconService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.ReconConstants.*;

/**
 * @author zhanghua
 */
@Slf4j
@Service
public class CcicbankRepayReconService extends CommonReconService {

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {

        JSONObject object = (JSONObject) map.get("bankData");
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andMerchDateEqualTo(new DateTime(object.getString("transDate")).withTimeAtStartOfDay().toDate()).andTransTypeEqualTo(TranType.REPAY.toString())
                .andSerialNoEqualTo(object.getString("repayNo"));
        List<TransLog> transLogList = transLogMapper.selectByExampleWithBLOBs(transLogExample);
        if (TransResultStatus.SUCCESS.toString().
                equals(object.getString("transStatus"))) {
            if (CollectionUtils.isEmpty(transLogList)) {
                reconCounts.getBankRepayCount().getAndIncrement();
                map.put("reconDifType", ReconDifType.HB_SINGLE_OUT.toString());
                reconCounts.getHbRepaySingleOutCount().getAndIncrement();
                reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
                return true;
            } else {
                TransLog transLog = transLogList.get(0);
                if (transLog.getResult().equals(TransResultStatus.SUCCESS.toString())) {
                    reconCounts.getHbRepayCount().getAndIncrement();
                    List<CommonRepayTrialResp.BalanceItemPlan> balanceItemPlans = JSONObject.parseArray(transLog.getRespInfo(), CommonRepayTrialResp.BalanceItemPlan.class);
                    reconCounts.getHbRepayAmt().getAndAdd(balanceItemPlans.get(0).getBalanceItems().stream().filter(type -> type.getType().equals(ComponentsEnum.AMOUNT.toString())).mapToLong(CommonRepayTrialResp.BalanceItem::getAmount).sum());
                }
                map.put("transLog", transLog);
                if (TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
                    reconCounts.getBankRepayCount().getAndIncrement();
                    reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
                    this.saveActualAmount(transLog, object.getString("repayNo"), getRepaidTime(object.getString("transDate")), object.getString("reconType"));
                }
            }
        }
        return false;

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
        TransLog transLog = (TransLog) map.get("transLog");
        if (transLog != null) {
            sb.append(transLog.getStageOrderNo());
            record.setHbOriginalData(JSONObject.toJSONString(transLog));
            record.setHbStageOrderNo(sb.toString());
        }
        record.setType(map.get("reconDifType") == null ? "" : map.get("reconDifType").toString());
        record.setTradeType(map.get("reconType") == null ? "" : map.get("reconType").toString());
        record.setReconDate(orderDate);
        record.setOrderDate(orderDate);
        record.setModifiedTime(new Date());
        record.setChannel(DbKeyThreadlocalStore.getBankThreadLocal());
        this.reconciliationDifLogMapper.insert(record);
        ReconDiffInfoBo reconDiffInfoBo = new ReconDiffInfoBo();
        BeanUtils.copyProperties(record, reconDiffInfoBo);
        this.bankDockingProducer.sendReconDiffInfo(reconDiffInfoBo);
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        if (this.compareRepay(map)) {
            JSONObject object = (JSONObject) map.get("bankData");
            if (TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
                reconCounts.getRepaySuccessCount().getAndIncrement();
                try {
                    this.insertRepayTcCode(map, TradeTypeEnum.PROFIT);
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


    @Override
    public void updateReconStatus(Map<String, Object> map) {
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {

        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andMerchDateEqualTo(orderDate).andTransTypeEqualTo(TranType.REPAY.toString())
                .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                .andReconStateEqualTo(ReconResultStatus.UNRECON.toString());
        List<TransLog> transLogList = transLogMapper.selectByExampleWithBLOBs(transLogExample);
        //将数组分类,提前结清的数据和正常还款的数据, 根据订单分组，如果订单多条分期说明是结清状态
        Map<String, List<TransLog>> orders = transLogList.stream().collect(Collectors.groupingBy(TransLog::getStageOrderNo));
        if (!CollectionUtils.isEmpty(orders)) {
            for (String str : orders.keySet()) {
                reconCounts.getHbRepayCount().getAndIncrement();
                List<TransLog> transLogs = orders.get(str);
                List<CommonRepayTrialResp.BalanceItemPlan> balanceItemPlans = JSONObject.parseArray(transLogs.get(0).getRespInfo(), CommonRepayTrialResp.BalanceItemPlan.class);
                reconCounts.getHbRepayAmt().getAndAdd(balanceItemPlans.get(0).getBalanceItems().stream().filter(type -> type.getType().equals(ComponentsEnum.AMOUNT.toString())).mapToLong(CommonRepayTrialResp.BalanceItem::getAmount).sum());
                reconCounts.getBankRepaySingleOutCount().getAndIncrement();
                Map<String, Object> map = Maps.newHashMap();
                map.put("transLog", transLogs.get(0));
                map.put("reconType", ReconType.REPAY.toString());
                map.put("reconStatus", ReconResultStatus.UNRECON.toString());
                map.put("reconDifType", ReconDifType.BANK_SINGLE_OUT);
                this.saveDif2DB(map, orderDate);
            }
        }

    }

    @Override
    public void summaryRecon(ReconCounts reconCounts, Date orderDate) {
        ReconciliationSummary reconSummary = new ReconciliationSummary();
        reconSummary.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        reconSummary.setSummaryDate(new Date());
        reconSummary.setType(ReconType.REPAY.toString());
        reconSummary.setStatus(RecSummaryStatus.DONE.toString());
        reconSummary.setSummaryOrderDate(orderDate);
        reconSummary.setOrderSumCountHb(reconCounts.getHbRepayCount().get());
        reconSummary.setOrderSumCountBank(reconCounts.getBankRepayCount().get());
        reconSummary.setAmountBank(reconCounts.getBankRepayAmt().get());
        reconSummary.setAmountHb(reconCounts.getHbRepayAmt().get());
        reconSummary.setSingleOutCountHb(reconCounts.getHbRepaySingleOutCount().get());
        reconSummary.setSingleOutCountBank(reconCounts.getBankRepaySingleOutCount().get());
        reconSummary.setDifferentCount(reconCounts.getRepayDifCount().get());
        reconSummary.setSuccessCount(reconCounts.getRepaySuccessCount().get());
        this.reconciliationSummaryMapper.insertSelective(reconSummary);
        ReconResultBo reconResultBo = new ReconResultBo();
        BeanUtils.copyProperties(reconSummary, reconResultBo);
        this.bankDockingProducer.sendReconResult(reconResultBo);
    }

    private static Date getRepaidTime(String dateStr) {
        try {
            return (DateUtils.stringToDate(dateStr));
        } catch (Exception var2) {
            return null;
        }
    }

    protected void saveActualAmount(TransLog transLog, String repayNo, Date repaidTime, String reconType) {

        if (transLog != null) {
            transLog.setReconState(ReconResultStatus.SUCCESS.name());
            this.transLogMapper.updateByPrimaryKey(transLog);
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
            if (transLog.getEndStage().equals(stageOrder.getTotalStage())) {
                StageOrder updateStageOrder = new StageOrder();
                updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
                updateStageOrder.setFundRepayTime(repaidTime);
                updateStageOrder.setReconState(ReconResultStatus.SUCCESS.name());
                this.stageOrderService.updateOrderByOrderNo(updateStageOrder, transLog.getStageOrderNo());
            }
        }
    }

    protected void insertRepayTcCode(Map<String, Object> map, TradeTypeEnum tradeTypeEnum) {
        JSONObject object = (JSONObject) map.get("bankData");
        TransLog transLog = (TransLog) map.get("transLog");
        List<StagePlan> stagePlans = stagePlanService.selectEarltSettlePlans(transLog.getStageOrderNo(), transLog.getBeginStage(), transLog.getEndStage());
        if (!CollectionUtils.isEmpty(stagePlans)) {
            stagePlans.stream().forEach(stagePlan -> {
                StageOrder stageOrder = this.stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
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
                this.bankDockingProducer.sendProfitAccountTrade(accountTrade);
                if (object.getString("reconType").equals(ReconType.MARGIN.name())) {
                    this.bankDockingProducer.sendCompensateIncomeMsg(CompensateIncomeMsg.builder()
                            .stageOrderNo(stagePlan.getStageOrderNo())
                            .stageNo(stagePlan.getStageNo())
                            .date(getRepaidTime(object.getString("transDate")))
                            .build());
                }
            });
        }
    }

    protected boolean compareRepay(Map<String, Object> map) {
        TransLog transLog = (TransLog) map.get("transLog");
        JSONObject object = (JSONObject) map.get("bankData");
        boolean reconResult = true;
        String transResult = TransResultStatus.UNKNOWN.name();
        if (transLog != null) {
            if (transLog.getResult().equals(TransResultStatus.SUCCESS.toString())) {
                transResult = TransResultStatus.SUCCESS.toString();
            } else {
                transResult = TransResultStatus.FAILED.toString();
            }
        }
        reconResult = object.getString("transStatus").equals(transResult) || TransResultStatus.UNKNOWN.toString().equals(transResult);
        if (!reconResult) {
            map.put("reconStatus", ReconResultStatus.FAIL.toString());
            map.put("reconDifType", ReconDifType.STATUS_DIF);
            map.put("difData", differentData(object, transLog, transResult));
            return false;
        }
        //银行记录为失败不比对金额，银行金额可能为0
        if (!TransResultStatus.FAILED.toString().equals(object.getString(TRANS_STATUS))) {
            List<CommonRepayTrialResp.BalanceItemPlan> balanceItemPlans = JSONObject.parseArray(transLog.getRespInfo(), CommonRepayTrialResp.BalanceItemPlan.class);
            reconResult = Objects.equals(object.getInteger(ReconConstants.TRANS_AMT), balanceItemPlans.get(0).getBalanceItems().stream().filter(type -> type.getType().equals(ComponentsEnum.AMOUNT.toString())).mapToInt(CommonRepayTrialResp.BalanceItem::getAmount).sum());
        }

        if (reconResult) {
            //记录比对成功
            map.put(RECON_STATUS, ReconResultStatus.SUCCESS.toString());
        } else {
            //记录比对失败
            map.put(RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(RECON_DIF_TYPE, ReconDifType.AMOUNT_DIF);
            map.put(DIF_DATA, differentData(object, transLog, transResult));
        }
        return reconResult;
    }

    private static String differentData(JSONObject object, TransLog transLog, String transResult) {
        JSONObject json = new JSONObject();
        Integer totalAmount = 0;
        if (transLog != null) {
            List<CommonRepayTrialResp.BalanceItemPlan> balanceItemPlans = JSONObject.parseArray(transLog.getRespInfo(), CommonRepayTrialResp.BalanceItemPlan.class);
            totalAmount = balanceItemPlans.get(0).getBalanceItems().stream().filter(type -> type.getType().equals(ComponentsEnum.AMOUNT.toString())).mapToInt(CommonRepayTrialResp.BalanceItem::getAmount).sum();
        }

        if (totalAmount == null) {
            json.put("hbAmount", totalAmount);
            json.put("bankAmount", object.getInteger("transAmt"));
        }

        if (!object.getInteger(ReconConstants.TRANS_AMT).equals(totalAmount)) {
            json.put("hbAmount", totalAmount);
            json.put("bankAmount", object.getInteger(ReconConstants.TRANS_AMT));
        }

        if (!object.getString("transStatus").equals(transResult)) {
            json.put("hbStatus", transResult);
            json.put("bankStatus", object.getString("transStatus"));
            return json.toJSONString();
        } else {
            return json.toJSONString();
        }
    }

    protected List<String> getRepaySubTransTypeList() {
        return Lists.newArrayList(StageOrderStatus.PAY_OFF.toString());
    }

    @Override
    @Deprecated
    protected BankEnum getBank() {
        return BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal());
    }
}
