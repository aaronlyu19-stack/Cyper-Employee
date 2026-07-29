package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.jmx;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.bo.ReconDiffInfoBo;
import cn.caijiajia.bankgateway.common.bo.ReconResultBo;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CommonReconService;
import cn.caijiajia.fundcore.util.DateUtils;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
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
public class JmxRebateReconService extends CommonReconService {

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get("bankData");
        StagePlanExample example = new StagePlanExample();
        StagePlanExample.Criteria criteria = example.createCriteria().andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        criteria.andLoanReceiptNoEqualTo(object.getString("transId"));
        if (!object.getString("stage").contains(",")) {
            criteria.andStageNoEqualTo(object.getInteger("stage"));
        } else {
            criteria.andStageNoGreaterThanOrEqualTo(Integer.valueOf(object.getString("stage").split(",")[0]));
            example.setOrderByClause("stage_no desc");
        }
        List<StagePlan> stagePlanList = this.stagePlanMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(stagePlanList) && TransResultStatus.SUCCESS.toString().
                equals(object.getString("transStatus"))) {
            reconCounts.getBankRepayCount().getAndIncrement();
            map.put("reconDifType", ReconDifType.HB_SINGLE_OUT.toString());
            reconCounts.getHbRepaySingleOutCount().getAndIncrement();
            reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
            return true;
        } else {
            reconCounts.getHbRepayCount().getAndIncrement();
            //数组出现多条，说明的是结清的状态，从文件中读取第一期对应的期数，代表的是当前的期数以后都是本金
            reconCounts.getHbRepayAmt().getAndAdd((long) getTotalAmount(stagePlanList));

        }
        map.put("stagePlan", stagePlanList);
        if (TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
            reconCounts.getBankRepayCount().getAndIncrement();
            reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
            this.saveActualAmount(stagePlanList, object.getInteger("transAmt"), getRepaidTime(object.getString("transDate")), object.getString("reconType"));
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
                .andHbStatusIn(this.getRepaySubTransTypeList()).andReconStateEqualTo(ReconResultStatus.UNRECON.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        example.setOrderByClause("stage_no asc");
        List<StagePlan> stagePlanList = this.stagePlanMapper.selectByExample(example);
        List<List<StagePlan>> result = Lists.newArrayList();
        //将数组分类,提前结清的数据和正常还款的数据, 根据订单分组，如果订单多条分期说明是结清状态
        Map<String, List<StagePlan>> orders = stagePlanList.stream().collect(Collectors.groupingBy(StagePlan::getStageOrderNo));

        if (!CollectionUtils.isEmpty(orders)) {
            for (Map.Entry<String, List<StagePlan>> obj : orders.entrySet()) {
                if (obj.getValue().size() > 1 && stageOrderService.getStageOrderByStageOrderNo(obj.getKey()).getHbStatus().equals(StageOrderStatus.PAY_OFF.toString())) {
                    StagePlan stagePlan = stagePlanService.getLastStagePlan(obj.getValue().get(0));
                    if (stagePlan != null && DateUtils.compareDate(orderDate, stagePlan.getRepayDate()) <= 0) {
                        continue;
                    }
                    result.add(Lists.newArrayList(obj.getValue().get(0)));
                    result.add(obj.getValue().subList(1, obj.getValue().size()));
                } else if (obj.getValue().size() == 1) {
                    StagePlan stagePlan = obj.getValue().get(0);
                    StagePlan lastStagePlan = stagePlanService.getLastStagePlan(stagePlan);
                    if (lastStagePlan != null && DateUtils.compareDate(orderDate, lastStagePlan.getRepayDate()) <= 0) {
                        continue;
                    } else if (DateUtils.compareDate(stagePlan.getHbRepaidTime(), orderDate) > 0) {
                        continue;
                    }
                    result.add(obj.getValue());
                } else {
                    log.info("{}还款对账异常数据{}", obj.getKey(), JSONObject.toJSONString(obj.getValue()));
                }
            }
        }
        for (List<StagePlan> obj : result) {
            reconCounts.getHbRepayCount().getAndIncrement();
            reconCounts.getHbRepayAmt().getAndAdd(obj.stream().mapToInt(StagePlan::getTotalAmount).sum());
            reconCounts.getBankRepaySingleOutCount().getAndIncrement();
            Map<String, Object> map = Maps.newHashMap();
            map.put("stagePlan", obj);
            map.put("reconType", ReconType.REPAY.toString());
            map.put("reconStatus", ReconResultStatus.UNRECON.toString());
            map.put("reconDifType", ReconDifType.BANK_SINGLE_OUT);
            this.saveDif2DB(map, orderDate);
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

    protected void saveActualAmount(List<StagePlan> stagePlans, Integer actualAmount, Date repaidTime, String reconType) {
        if (stagePlans.size() == 1) {
            StagePlan updateStagePlan = stagePlans.get(0);
            updateStagePlan.setUpdatedAt(new Date());
            updateStagePlan.setActualAmount(actualAmount);
            updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setFundRepaidTime(repaidTime);
            updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
            if (reconType.equals(ReconType.MARGIN.name())) {
                updateStagePlan.setIsMargin(true);
            }
            this.stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
            if (stagePlans.get(0).getStageNo().equals(stagePlans.get(0).getTotalStage())
                    && stagePlans.get(0).getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
                StageOrder updateStageOrder = new StageOrder();
                updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
                updateStageOrder.setFundRepayTime(repaidTime);
                stageOrderService.updateOrderByOrderNo(updateStageOrder, stagePlans.get(0).getStageOrderNo());
            }
        } else {
            for (int i = 0; i < stagePlans.size(); i++) {
                StagePlan updateStagePlan = stagePlans.get(i);
                updateStagePlan.setUpdatedAt(new Date());
                updateStagePlan.setActualAmount(updateStagePlan.getPrincipal());
                updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setFundRepaidTime(repaidTime);
                updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
                if (reconType.equals(ReconType.MARGIN.name())) {
                    updateStagePlan.setIsMargin(true);
                }
                this.stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
                if (stagePlans.get(i).getStageNo().equals(stagePlans.get(i).getTotalStage())
                        && stagePlans.get(i).getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
                    StageOrder updateStageOrder = new StageOrder();
                    updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
                    updateStageOrder.setFundRepayTime(repaidTime);
                    stageOrderService.updateOrderByOrderNo(updateStageOrder, stagePlans.get(i).getStageOrderNo());
                }
            }
        }

    }

    protected void insertRepayTcCode(Map<String, Object> map, TradeTypeEnum tradeTypeEnum) {
        JSONObject object = (JSONObject) map.get("bankData");
        List<StagePlan> stagePlans = (List<StagePlan>) map.get("stagePlan");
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
        List<StagePlan> stagePlans = (List<StagePlan>) map.get("stagePlan");
        JSONObject object = (JSONObject) map.get("bankData");
        boolean reconResult = true;
        String transResult = TransResultStatus.UNKNOWN.name();
        for (StagePlan stagePlan : stagePlans) {
            if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
                transResult = TransResultStatus.SUCCESS.toString();
            } else if (stagePlan.getHbStatus().equals(StagePlanStatusEnum.FAIL.toString())
                    || stagePlan.getHbStatus().equals(StagePlanStatusEnum.LENDING.toString())) {
                transResult = TransResultStatus.FAILED.toString();
                break;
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
            reconResult = Objects.equals(object.getInteger(ReconConstants.TRANS_AMT), stagePlans.size() == 1 ? stagePlans.get(0).getTotalAmount() : stagePlans.stream().mapToInt(StagePlan::getTotalAmount).sum());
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

    private String differentData(JSONObject object, List<StagePlan> stagePlans, String transResult) {
        JSONObject json = new JSONObject();
        Integer totalAmount = 0;
        if (CollectionUtils.isEmpty(stagePlans)) {
            stagePlans.stream().forEach(stagePlan -> {
                //算头不算尾
                StagePlan laststagePlan = stagePlanService.getLastStagePlan(stagePlan);
                //计算当前期启息日
                String compareLastStr = null;
                //计算当前期结束日
                int compareThis = DateUtils.compareDate(stagePlan.getHbRepaidTime(), DateUtils.addDay(stagePlan.getRepayDate(), -1));
                if (laststagePlan != null) {
                    //应还日是第二期的起息日
                    int compareLast = DateUtils.compareDate(stagePlan.getHbRepaidTime(), laststagePlan.getRepayDate());
                    compareLastStr = String.valueOf(compareLast);
                }
                BigDecimal interest = BigDecimal.ZERO;
                BigDecimal dayInterest = new BigDecimal(stagePlan.getInterest()).divide(new BigDecimal(100)).divide(new BigDecimal(30), 2, BigDecimal.ROUND_HALF_UP);
                if (compareLastStr != null) {
                    //当前期还款日大于等于上期还款日小于当前还款日
                    if (compareThis < 0 && Integer.valueOf(compareLastStr) >= 0) {
                        interest = dayInterest.multiply(BigDecimal.valueOf(DateUtils.getIntervalDays(DateUtils.addDay(stagePlan.getHbRepaidTime(), 1), laststagePlan.getRepayDate())));
                        //当前期还款日大于等于上期还款日等于当前还款日
                    } else if (compareThis >= 0 && Integer.valueOf(compareLastStr) >= 0) {
                        interest = new BigDecimal(stagePlan.getInterest());
                    } else if (Integer.valueOf(compareLastStr) < 0) {
                        //宽限期
                        interest = BigDecimal.ZERO;
                    }
                } else {
                    if (compareThis < 0) {
                        interest = dayInterest.multiply(BigDecimal.valueOf(DateUtils.getIntervalDays(DateUtils.addDay(stagePlan.getHbRepaidTime(), 1), stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo()).getBizDate())));
                    } else if (compareThis >= 0) {
                        interest = new BigDecimal(stagePlan.getInterest());
                    }
                }
                log.info("订单{}期数{}利息{}", stagePlan.getStageOrderNo(), stagePlan.getStageNo(), interest);
                stagePlan.setInterest(interest.multiply(new BigDecimal(100)).intValue());
            });
            totalAmount = stagePlans.stream().mapToInt(StagePlan::getPrincipal).sum() + stagePlans.stream().mapToInt(StagePlan::getInterest).sum();
        }
//        if (totalAmount == null) {
//            json.put("hbAmount", totalAmount);
//            json.put("bankAmount", object.getInteger("transAmt"));
//        }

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

    public Integer getTotalAmount(List<StagePlan> stagePlans) {
        Integer totalAmount = 0;
        if (CollectionUtils.isEmpty(stagePlans)) {
            stagePlans.stream().forEach(stagePlan -> {
                //算头不算尾
                StagePlan laststagePlan = stagePlanService.getLastStagePlan(stagePlan);
                //计算当前期启息日
                String compareLastStr = null;
                //计算当前期结束日
                int compareThis = DateUtils.compareDate(stagePlan.getHbRepaidTime(), DateUtils.addDay(stagePlan.getRepayDate(), -1));
                if (laststagePlan != null) {
                    //应还日是第二期的起息日
                    int compareLast = DateUtils.compareDate(stagePlan.getHbRepaidTime(), laststagePlan.getRepayDate());
                    compareLastStr = String.valueOf(compareLast);
                }
                BigDecimal interest = BigDecimal.ZERO;
                BigDecimal dayInterest = new BigDecimal(stagePlan.getInterest()).divide(new BigDecimal(100)).divide(new BigDecimal(30), 2, BigDecimal.ROUND_HALF_UP);
                if (compareLastStr != null) {
                    //当前期还款日大于等于上期还款日小于当前还款日
                    if (compareThis < 0 && Integer.valueOf(compareLastStr) >= 0) {
                        interest = dayInterest.multiply(BigDecimal.valueOf(DateUtils.getIntervalDays(DateUtils.addDay(stagePlan.getHbRepaidTime(), 1), laststagePlan.getRepayDate())));
                        //当前期还款日大于等于上期还款日等于当前还款日
                    } else if (compareThis >= 0 && Integer.valueOf(compareLastStr) >= 0) {
                        interest = new BigDecimal(stagePlan.getInterest());
                    } else if (Integer.valueOf(compareLastStr) < 0) {
                        //宽限期
                        interest = BigDecimal.ZERO;
                    }
                } else {
                    if (compareThis < 0) {
                        interest = dayInterest.multiply(BigDecimal.valueOf(DateUtils.getIntervalDays(DateUtils.addDay(stagePlan.getHbRepaidTime(), 1), stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo()).getBizDate())));
                    } else if (compareThis >= 0) {
                        interest = new BigDecimal(stagePlan.getInterest());
                    }
                }
                log.info("订单{}期数{}利息{}", stagePlan.getStageOrderNo(), stagePlan.getStageNo(), interest);
                stagePlan.setInterest(interest.multiply(new BigDecimal(100)).intValue());
            });
            totalAmount = stagePlans.stream().mapToInt(StagePlan::getPrincipal).sum() + stagePlans.stream().mapToInt(StagePlan::getInterest).sum();
        }
        return totalAmount;
    }
}
