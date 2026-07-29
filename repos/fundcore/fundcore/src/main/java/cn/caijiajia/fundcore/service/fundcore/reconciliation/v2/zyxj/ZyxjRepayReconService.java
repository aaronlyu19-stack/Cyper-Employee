package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zyxj;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.bo.ReconDiffInfoBo;
import cn.caijiajia.bankgateway.common.bo.ReconResultBo;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.mapper.ReconciliationSummaryMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CommonReconService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;

import static cn.caijiajia.bankgateway.common.constant.ReconConstants.*;

@Slf4j
@Service
public class ZyxjRepayReconService extends CommonReconService {

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get("bankData");
        StagePlan stagePlan = stagePlanService.getStagePlanByLoanReceiptNo(object.getString("transId"), object.getInteger("stage"));
        if (stagePlan == null && TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
            reconCounts.getBankRepayCount().getAndIncrement();
            map.put("reconDifType", ReconDifType.HB_SINGLE_OUT.toString());
            reconCounts.getHbRepaySingleOutCount().getAndIncrement();
            reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
            return true;
        } else {
            map.put("stagePlan", stagePlan);
            if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
                reconCounts.getHbRepayCount().getAndIncrement();
                //hb还款金额暂取中原还款金额，hb是对客金额，中原是资金成本，实际还给中原的是资金成功部分
                reconCounts.getHbRepayAmt().getAndAdd((long) stagePlan.getTotalAmount());
            }

            if (TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
                reconCounts.getBankRepayCount().getAndIncrement();
                reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
                this.saveActualAmount(stagePlan, object.getInteger("transAmt"), getRepaidTime(object.getString("transDate")), object.getString("reconType"));
            }

            return false;
        }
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
        Date start = this.convertTime(orderDate, "start");
        Date end = this.convertTime(orderDate, "end");
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andHbRepaidTimeBetween(start, end)
                .andHbStatusIn(this.getRepaySubTransTypeList())
                .andReconStateEqualTo(ReconResultStatus.UNRECON.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());

        List<StagePlan> stagePlanList = this.stagePlanMapper.selectByExample(example);

        if (!CollectionUtils.isEmpty(stagePlanList)) {
            Set<String> set = Sets.newHashSet();
            Iterator var10 = stagePlanList.iterator();

            while (var10.hasNext()) {

                StagePlan stagePlan = (StagePlan) var10.next();
                set.add(stagePlan.getTransSerial());

                reconCounts.getHbRepayCount().getAndIncrement();
                reconCounts.getHbRepayAmt().getAndAdd(stagePlan.getTotalAmount());
                reconCounts.getBankRepaySingleOutCount().getAndIncrement();
                Map<String, Object> map = Maps.newHashMap();
                map.put("stagePlan", stagePlan);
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

    protected void saveActualAmount(StagePlan stagePlan, Integer actualAmount, Date repaidTime, String reconType) {
        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setActualAmount(actualAmount);
        updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updateStagePlan.setFundRepaidTime(repaidTime);
        updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
        if (reconType.equals(ReconType.MARGIN.name())) {
            updateStagePlan.setIsMargin(true);
        }
        stagePlanService.updatePlanByOrderNoAndStageNo(updateStagePlan, stagePlan.getStageOrderNo(), stagePlan.getStageNo());
        if (stagePlan.getStageNo().equals(stagePlan.getTotalStage())
                && stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
            StageOrder updateStageOrder = new StageOrder();
            updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
            updateStageOrder.setFundRepayTime(repaidTime);
            stageOrderService.updateOrderByOrderNo(updateStageOrder, stagePlan.getStageOrderNo());
        }
    }

    protected void insertRepayTcCode(Map<String, Object> map, TradeTypeEnum tradeTypeEnum) {
        JSONObject object = (JSONObject) map.get("bankData");
        StagePlan stagePlan = (StagePlan) map.get("stagePlan");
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
    }

    protected boolean compareRepay(Map<String, Object> map) {
        StagePlan stagePlan = (StagePlan) map.get("stagePlan");
        JSONObject object = (JSONObject) map.get("bankData");
        boolean reconResult = true;
        String transResult = TransResultStatus.UNKNOWN.name();
        if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
            transResult = TransResultStatus.SUCCESS.toString();
        } else if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.FAIL.toString())
                || stagePlan.getHbStatus().equals(StagePlanStatusEnum.LENDING.toString())) {
            transResult = TransResultStatus.FAILED.toString();
        }
        reconResult = object.getString("transStatus").equals(transResult) || TransResultStatus.UNKNOWN.toString().equals(transResult);
        if (!reconResult) {
            map.put("reconStatus", ReconResultStatus.FAIL.toString());
            map.put("reconDifType", ReconDifType.STATUS_DIF);
            map.put("difData", differentData(object, stagePlan, transResult));
            return false;
        }
        //银行记录为失败不比对金额，银行金额可能为0
        if (!TransResultStatus.FAILED.toString().equals(object.getString(TRANS_STATUS))) {
            reconResult = Objects.equals(object.getInteger(ReconConstants.TRANS_AMT), stagePlan.getTotalAmount());
        }

        if (reconResult) {
            //记录比对成功
            map.put(RECON_STATUS, ReconResultStatus.SUCCESS.toString());
        } else {
            //记录比对失败
            map.put(RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(RECON_DIF_TYPE, ReconDifType.AMOUNT_DIF);
            map.put(DIF_DATA, differentData(object, stagePlan, transResult));
        }
        return reconResult;
    }

    private static String differentData(JSONObject object, StagePlan stagePlan, String transResult) {
        JSONObject json = new JSONObject();
        Integer totalAmount = 0;
        if (stagePlan != null) {
            totalAmount = stagePlan.getTotalAmount();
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
    protected BankEnum getBank() {
        return null;
    }

    /**
     * 对账类型
     *
     * @return
     */
    @Override
    protected ReconType getReconType() {
        return null;
    }

}
