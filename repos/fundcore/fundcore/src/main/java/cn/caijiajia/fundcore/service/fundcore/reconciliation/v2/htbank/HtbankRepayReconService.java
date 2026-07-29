package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.bo.ReconDiffInfoBo;
import cn.caijiajia.bankgateway.common.bo.ReconResultBo;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayReconService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.ReconConstants.*;

/**
 * @author zhanghua
 */
@Slf4j
@Service
public class HtbankRepayReconService extends RepayReconService {

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get("bankData");

        List<StagePlan> stagePlanList = listStagePlan(object);
        if (TransResultStatus.SUCCESS.toString().
                equals(object.getString("transStatus"))) {
            if (CollectionUtils.isEmpty(stagePlanList)) {
                reconCounts.getBankRepayCount().getAndIncrement();
                map.put("reconDifType", ReconDifType.HB_SINGLE_OUT.toString());
                reconCounts.getHbRepaySingleOutCount().getAndIncrement();
                reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
                return true;
            }

            if (stagePlanList.size() == 1) {
                StagePlan stagePlan = stagePlanList.get(0);
                if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
                    reconCounts.getHbRepayCount().getAndIncrement();
                    reconCounts.getHbRepayAmt().getAndAdd(stagePlan.getActualAmount() != null ? (long) stagePlan.getActualAmount() : 0);
                }
            } else {
                reconCounts.getHbRepayCount().getAndIncrement();
                stagePlanList.stream().forEach(stagePlan -> {
                    if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
                        reconCounts.getHbRepayAmt().getAndAdd(stagePlan.getActualAmount() != null ? (long) stagePlan.getActualAmount() : 0);
                    }
                });
            }

            map.put("stagePlan", stagePlanList);
            if (TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
                reconCounts.getBankRepayCount().getAndIncrement();
                reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
                this.saveActualAmount(stagePlanList, object.getInteger("transAmt"), getRepaidTime(object.getString("transDate")), object.getString("reconType"));
            }

        }
        return false;

    }

    private List<StagePlan> listStagePlan(JSONObject object) {

        String transId = object.getString("transId");
        StagePlanExample example = new StagePlanExample();
        StagePlanExample.Criteria criteria = example.createCriteria();
        criteria.andLoanReceiptNoEqualTo(transId)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andStageNoGreaterThanOrEqualTo(object.getInteger(STAGE))
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        example.setOrderByClause(" id asc");
        List<StagePlan> stagePlanList = this.stagePlanMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(stagePlanList) || stagePlanList.size() == 1) {
            return stagePlanList;
        }
        StagePlan firstStagePlan = stagePlanList.get(0);
        if (firstStagePlan.getPrincipal() < object.getInteger(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL)) {
            return stagePlanList;
        }
        return Arrays.asList(firstStagePlan);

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
        List<StagePlan> stagePlan = (List<StagePlan>) map.get("stagePlan");
        if (!CollectionUtils.isEmpty(stagePlan)) {
            sb.append(stagePlan.get(0).getStageOrderNo());
            record.setHbOriginalData(JSONObject.toJSONString(stagePlan));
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

        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andHbRepaidTimeGreaterThanOrEqualTo(new DateTime(orderDate).withTimeAtStartOfDay().toDate())
                .andHbRepaidTimeLessThan(new DateTime(orderDate).plusDays(1).withTimeAtStartOfDay().toDate())
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andHbStatusIn(this.getRepaySubTransTypeList()).andReconStateEqualTo(ReconResultStatus.UNRECON.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        example.setOrderByClause("stage_no asc");
        List<StagePlan> stagePlanList = this.stagePlanMapper.selectByExample(example);
        //将数组分类,提前结清的数据和正常还款的数据, 根据订单分组，如果订单多条分期说明是结清状态
        Map<String, List<StagePlan>> orders = stagePlanList.stream().collect(Collectors.groupingBy(StagePlan::getStageOrderNo));

        if (!CollectionUtils.isEmpty(orders)) {
            orders.entrySet().stream().forEach(stringListEntry -> {
                reconCounts.getHbRepayCount().getAndIncrement();
                List<StagePlan> stagePlans = stringListEntry.getValue();
                reconCounts.getHbRepayAmt().getAndAdd(stagePlans.stream().filter(stagePlan -> stagePlan.getActualAmount() != null).mapToInt(StagePlan::getActualAmount).sum());
                reconCounts.getBankRepaySingleOutCount().getAndIncrement();
                Map<String, Object> map = Maps.newHashMap();
                map.put("stagePlan", stagePlans);
                map.put("reconType", ReconType.REPAY.toString());
                map.put("reconStatus", ReconResultStatus.UNRECON.toString());
                map.put("reconDifType", ReconDifType.BANK_SINGLE_OUT);
                this.saveDif2DB(map, orderDate);
            });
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

    protected void saveActualAmount(List<StagePlan> stagePlans, Integer actualAmount, Date repaidTime, String reconType) {
        if (stagePlans.size() == 1) {
            StagePlan updateStagePlan = stagePlans.get(0);
            log.info("执行saveActualAmount方法{}:{}", updateStagePlan, actualAmount);
            updateStagePlan.setUpdatedAt(new Date());
            updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
            if (reconType.equals(ReconType.MARGIN.name())) {
                updateStagePlan.setIsMargin(true);
            }
            if (updateStagePlan.getActualAmount() == null) {
                updateStagePlan.setActualAmount(actualAmount);
            }
            Optional.ofNullable(repaidTime).ifPresent(rt -> updateStagePlan.setFundRepaidTime(rt));
            this.stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
            if (stagePlans.get(0).getStageNo().equals(stagePlans.get(0).getTotalStage())
                    && stagePlans.get(0).getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
                StageOrder updateStageOrder = new StageOrder();
                updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
                updateStageOrder.setFundRepayTime(repaidTime);
                stageOrderService.updateOrderByOrderNo(updateStageOrder, stagePlans.get(0).getStageOrderNo());
            }
            return;
        }

        Integer totalAmount = new BigDecimal(actualAmount).intValue();
        Integer interest = totalAmount - stagePlans.stream().mapToInt(StagePlan::getPrincipal).sum();
        for (int i = 0; i < stagePlans.size(); i++) {
            StagePlan updateStagePlan = stagePlans.get(i);
            if (updateStagePlan.getActualAmount() == null) {
                interest = interest - stagePlans.get(i).getInterest();
                if (interest >= 0) {
                    updateStagePlan.setActualAmount(stagePlans.get(i).getPrincipal() + (stagePlans.get(i)).getInterest());
                } else {
                    updateStagePlan.setActualAmount(stagePlans.get(i).getPrincipal() + (interest + stagePlans.get(i).getInterest()));
                    interest = 0;
                }
            }
            Optional.ofNullable(repaidTime).ifPresent(rt -> updateStagePlan.setFundRepaidTime(rt));
            updateStagePlan.setUpdatedAt(new Date());
            updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
            if (reconType.equals(ReconType.MARGIN.name())) {
                updateStagePlan.setIsMargin(true);
            }
            this.stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
        }

        if (stagePlans.stream().filter(stagePlan -> stagePlan.getStageNo().equals(stagePlan.getTotalStage())).count() > 0) {
            StageOrder updateStageOrder = new StageOrder();
            updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
            updateStageOrder.setFundRepayTime(repaidTime);
            stageOrderService.updateOrderByOrderNo(updateStageOrder, stagePlans.get(0).getStageOrderNo());
        }

    }

    @Override
    protected void insertRepayTcCode(Map<String, Object> map, TradeTypeEnum tradeTypeEnum) {
        JSONObject object = (JSONObject) map.get("bankData");
        List<StagePlan> stagePlans = (List<StagePlan>) map.get("stagePlan");
        if (!CollectionUtils.isEmpty(stagePlans)) {
            stagePlans.stream().forEach(stagePlan -> {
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

    @Override
    protected boolean compareRepay(Map<String, Object> map) {
        List<StagePlan> stagePlans = (List<StagePlan>) map.get("stagePlan");
        JSONObject object = (JSONObject) map.get("bankData");
        boolean reconResult = true;
        String transResult = TransResultStatus.UNKNOWN.name();
        if (stagePlans != null) {
            for (StagePlan stagePlan : stagePlans) {
                if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
                    transResult = TransResultStatus.SUCCESS.toString();
                } else if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.FAIL.toString())
                        || stagePlan.getHbStatus().equals(StagePlanStatusEnum.LENDING.toString())) {
                    transResult = TransResultStatus.FAILED.toString();
                    break;
                }
            }
        }
        reconResult = object.getString("transStatus").equals(transResult) || TransResultStatus.UNKNOWN.toString().equals(transResult);
        if (!reconResult) {
            map.put("reconStatus", ReconResultStatus.FAIL.toString());
            map.put("reconDifType", ReconDifType.STATUS_DIF);
            map.put("difData", differentData(object, stagePlans, transResult));
            return false;
        }
        //银行记录为失败不比对金额，银行金额可能为0
        if (!TransResultStatus.FAILED.toString().equals(object.getString(TRANS_STATUS))) {
            reconResult = Objects.equals(object.getInteger(ReconConstants.TRANS_AMT), stagePlans.stream().mapToInt(StagePlan::getActualAmount).sum());
        }

        if (reconResult) {
            //记录比对成功
            map.put(RECON_STATUS, ReconResultStatus.SUCCESS.toString());
        } else {
            //记录比对失败
            map.put(RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(RECON_DIF_TYPE, ReconDifType.AMOUNT_DIF);
            map.put(DIF_DATA, differentData(object, stagePlans, transResult));
        }
        return reconResult;
    }

    private static String differentData(JSONObject object, List<StagePlan> stagePlans, String transResult) {
        JSONObject json = new JSONObject();
        Integer totalAmount = 0;
        if (!CollectionUtils.isEmpty(stagePlans)) {
            totalAmount = stagePlans.size() == 1 ? stagePlans.get(0).getActualAmount() : stagePlans.stream().mapToInt(StagePlan::getActualAmount).sum();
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

    @Override
    protected List<String> getRepaySubTransTypeList() {
        return Lists.newArrayList(StageOrderStatus.PAY_OFF.toString());
    }

    @Override
    @Deprecated
    protected BankEnum getBank() {
        return BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal());
    }
}
