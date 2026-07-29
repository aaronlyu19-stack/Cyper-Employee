package cn.caijiajia.fundcore.service.accountsfix.biz;


import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.ReIncomeAccountsReq;
import cn.caijiajia.bankgateway.common.resp.accountsfix.BaseAccountsFixResp;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyServiceFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

/**
 * @desc ：老流程 重入账处理器
 * @auth ：majc
 * @date ：2024/3/6
 **/
@Slf4j
@Component
public class OldReIncomeAccountsProcessor {

    @Autowired
    private IncomeNotifyServiceFactory incomeNotifyServiceFactory;
    @Autowired
    private TransLogService transLogService;

    @Autowired
    private StagePlanService stagePlanService;

    public BaseAccountsFixResp reIncome(ReIncomeAccountsReq req, StageOrder stageOrder) {

        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
        List<StagePlan> stagePlanList = backTransData(req, stagePlans);
        Integer max = Collections.max(stagePlanList.stream().map(StagePlan::getStageNo).collect(Collectors.toList()));
        Date hbRepaidTimeDate = new Date();
        String hbRepaidTime = DateUtils.dateToString(hbRepaidTimeDate, DateStyle.YYYY_MM_DD_HH_MM_SS);
        IncomeNotify incomeNotify = new IncomeNotify();
        incomeNotify.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        incomeNotify.setBizSerial(UUID.randomUUID().toString());
        incomeNotify.setCardBank(UUID.randomUUID().toString());
        incomeNotify.setCardNo(stageOrder.getLendCardNo());
        incomeNotify.setDeductChannel("PAYMENT");
        JSONObject ext = new JSONObject();
        ext.put("payFinishTime", hbRepaidTime);
        if (max == stageOrder.getTotalStage()) {
            ext.put("settle", true);
        }
        ext.put("online", false);
        ext.put("multiShare", false);
        incomeNotify.setExt(ext.toJSONString());
        incomeNotify.setRepaymentDate(hbRepaidTimeDate);
        incomeNotify.setStageOrderNo(stageOrder.getStageOrderNo());
        incomeNotify.setUid(stageOrder.getUid());
        List<IncomeNotify.NotifyPlan> notifyPlans = Optional.ofNullable(incomeNotify.getNotifyPlans()).orElse(new ArrayList<>());
        stagePlanList.stream().forEach(v -> {
            IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
            notifyPlan.setStageNo(v.getStageNo());
            notifyPlan.setStageOrderNo(v.getStageOrderNo());
            notifyPlan.setPrinciple(v.getPrincipal());
            notifyPlan.setFee(v.getInterest());
            notifyPlan.setTotalAmount(v.getTotalAmount());
            notifyPlan.setLeftPrinciple(0);
            notifyPlan.setLeftAmount(0);
            notifyPlan.setStatus(StagePlanStatusEnum.PAY_OFF.name());
            notifyPlan.setLeftFee(0);
            notifyPlan.setInterest(0);
            notifyPlan.setWarrantyFee(0);
            notifyPlan.setLateFee(0);
            notifyPlan.setMerchantFee(0);
            notifyPlan.setPrepaymentFee(0);
            notifyPlan.setPrepaymentFeeFree(0);
            notifyPlan.setRealRepayAmount(v.getTotalAmount());
            notifyPlans.add(notifyPlan);

        });
        incomeNotify.setNotifyPlans(notifyPlans);
        incomeNotifyServiceFactory.incomeNotify(incomeNotify);
        return new BaseAccountsFixResp();
    }

    private List<StagePlan> backTransData(ReIncomeAccountsReq req, List<StagePlan> stagePlans) {
        TransLog transLog = null;
        if (StringUtils.isNotBlank(req.getBizSerial())) {
            transLog = transLogService.selectTransLogByBizSerial(req.getBizSerial());
        }
        if (transLog != null) {
            List<Integer> stageNoList = IntStream.range(transLog.getBeginStage(), transLog.getEndStage() + 1)
                    .boxed().collect(toList());

            // 如果期数不存在 ，则设置 translog 中的期数到请求中
            Optional.ofNullable(req.getStageNos()).ifPresent(v -> req.setStageNos(stageNoList));
            boolean ifSUCCESS = TransResultStatus.SUCCESS.name().equals(transLog.getResult());
            if (ifSUCCESS) {
                throw new RuntimeException("该流水已入账");
            }

            boolean ifIncome = TransType.INCOME.name().equals(transLog.getTransType());

            // 判断交易流水为 非成功，且不为资方扣款或者入账的交易
            // 条件符合，流水标记失败
            if (!ifSUCCESS && (ifIncome || !transLog.getBank().equals(transLog.getDeductChannel()))) {
                TransLog changeLog = new TransLog();
                changeLog.setTransSerial(transLog.getTransSerial());
                changeLog.setResult(TransResultStatus.FAILED.name());
                changeLog.setMessage(req.getReason());
                transLogService.updateByPrimaryKeySelective(changeLog);
            }
        }
        if (CollectionUtils.isEmpty(req.getStageNos())) {
            throw new RuntimeException("获取不到对应的期数");
        }
        List<StagePlan> filterPlan = stagePlans.stream().filter(v -> req.getStageNos().contains(v.getStageNo())).collect(toList());
        if (filterPlan.stream().anyMatch(v -> v.getFundStatus().equals(StagePlanStatusEnum.PAY_OFF))) {
            throw new RuntimeException("存在资方已结清的分期");
        }
        if (CollectionUtils.isEmpty(filterPlan)) {
            throw new RuntimeException("获取不到对应的分期");
        }
        // 更新对应的分期 还呗状态，防止入账时校验拦截
        StagePlan stagePlan = new StagePlan();
        stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.name());
        stagePlanService.updatePlanByOrderNoAndStageNoList(stagePlan, req.getStageOrderNo(), req.getStageNos());
        return filterPlan;
    }

}
