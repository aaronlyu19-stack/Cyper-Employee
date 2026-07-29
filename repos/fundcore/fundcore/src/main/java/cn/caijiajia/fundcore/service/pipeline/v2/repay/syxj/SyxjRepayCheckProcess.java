package cn.caijiajia.fundcore.service.pipeline.v2.repay.syxj;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayCheckServiceV2;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.RepayCheckHandlerFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SyxjRepayCheckProcess extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private IRepayCheckServiceV2 repayCheckService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private PaymentFeignClient paymentFeignClient;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private RepayCheckHandlerFactory repayCheckHandlerFactory;
    /**
     * ALLINPAY: 通联
     * BAOFOOPAY： 宝付
     */
    private static List<String> DEFAULT_CHANNEL = Lists.newArrayList("ALLINPAY", "BAOFOOPAY");

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            if (repayTransBo.getDataJson() == null) {
                repayTransBo.setDataJson(new JSONObject());
            }
            Map<String, Integer> checkResult = repayCheckHandlerFactory.handlerRepayCheck(repayTransBo);
            // 不在灰度内，走之前的流程
            if (checkResult == null) {
                checkResult = repayCheckService.check(repayTransBo.getBank(), repayTransBo.getRepayReq().getStagePlans());
            }
            repayTransBo.setResultMap(checkResult);
            log.info("SyxjRepayCheckProcess:bizSerial:{}, checkResult:{}", repayTransBo.getBizSerial(), JSON.toJSONString(checkResult));

            repayTransBo.getRepayReq().setOrderNo(repayTransBo.getRepayReq().getOrderNo());
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getRepayReq().getOrderNo());
            boolean isSettle = isSettle(repayTransBo, stageOrder);
            //检查上一期是否已还
            checkPreStageNoIsPayOff(repayTransBo);
            if (!checkPreStageNoIsIncome(repayTransBo,isSettle)) {
                return createPausedProcessResult("上一期未还入账，等待中..");
            }

            if (isSettle) {
                processContext.addFact(DecisionInputConstant.FACT_NEED_REPAY_TRIAL, YesNoEnum.YES);
            } else {
                processContext.addFact(DecisionInputConstant.FACT_NEED_REPAY_TRIAL, YesNoEnum.NO);
            }
            //获取支付协议号
            String repayMode = getRepayMode(isSettle, repayTransBo);//isSettle ? "1" : "2";
            repayTransBo.getDataJson().put("repayAmount", repayTransBo.getRepayReq().getRepayTotal());
            repayTransBo.getDataJson().put("repayMode", repayMode);
            repayTransBo.getDataJson().put("loanNo", stageOrder.getLoanReceiptNo());
            JSONObject dataJson = repayTransBo.getDataJson();
            dataJson.put("channelInfo", isOnline(repayTransBo) ? getContractNo(repayTransBo.getRepayReq().getCardNo()) : "");
            repayTransBo.setDataJson(dataJson);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
        } catch (Exception e) {
            log.warn("还款校验不通过", e);
            RepayResult result = RepayResult.builder().status(StatusEnum.FAIL)
                    .retMsg("还款校验不通过:" + e.getMessage())
                    .build();
            repayTransBo.setRepayResult(result);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
        }
        return createSuccessProcessResult();
    }

    private boolean isOnline(RepayTransBo repayTransBo) {
        JSONObject dataJson = repayTransBo.getDataJson();
        if (dataJson != null && dataJson.containsKey("repayBizType")) {
            if (dataJson.getString("repayBizType").equals(TransType.INCOME.name())) {
                if (!repayTransBo.isOnline()) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isIncome(JSONObject dataJson) {
        if (dataJson != null && dataJson.containsKey("repayBizType")) {
            if (dataJson.getString("repayBizType").equals(TransType.INCOME.name())) {
                return true;
            }
        }
        return false;
    }

    private String getRepayMode(boolean isSettle, RepayTransBo repayTransBo) {
        if (isSettle) {
            return "1";//结清
        }
        StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getOrderNo(), repayTransBo.getStageNoList().get(0));
        if (stagePlan != null) {
            if (DateUtils.compareDate(stagePlan.getRepayDate(), DateUtils.getStartTimeOfDay(new Date())) < 0) {
                return "3";//逾期
            }
        }
        return "2";//正常还款
    }

    private boolean isSettle(RepayTransBo repayTransBo, StageOrder stageOrder) {
        if ((repayTransBo.getStageNoList().size() > 1 && stageOrder.getTotalStage().equals(Collections.max(repayTransBo.getStageNoList())))
                || (repayTransBo.getStageNoList().size() == 1 && stageOrder.getTotalStage().equals(Collections.max(repayTransBo.getStageNoList())) && checkIsSettleAdvance(repayTransBo))) {
            return true;
        }
        return false;
    }

    private boolean checkIsSettleAdvance(RepayTransBo repayTransBo) {

        StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getOrderNo(), repayTransBo.getStageNoList().get(0));
        if (stagePlan != null) {
            if (DateUtils.compareDate(stagePlan.getRepayDate(), DateUtils.getStartTimeOfDay(new Date())) > 0) {
                return true;
            }
        }
        return false;
    }

    private void checkPreStageNoIsPayOff(RepayTransBo repayTransBo) {
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        int stageNo = Collections.min(planNos);
        if (stageNo > 1) {
            stageNo = stageNo - 1;
            StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getRepayReq().getOrderNo(), stageNo);
            if (stagePlan != null && !StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus())) {
                log.warn("资方不允许跳期还款repayTransBo:{}", repayTransBo);
                throw CommonExceptionFactory.skipPlanException;
            }
        }
    }

    private boolean checkPreStageNoIsIncome(RepayTransBo repayTransBo, boolean isSettle) {
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        Integer stageNo = Collections.min(planNos);
        if (stageNo > 1 && isSettle) {
            stageNo = stageNo - 1;
            TransLogExample transLogExample = new TransLogExample();
            TransLogExample.Criteria criteria = transLogExample.createCriteria().andStageOrderNoEqualTo(repayTransBo.getRepayReq().getOrderNo())
                    .andBeginStageEqualTo(stageNo)
                    .andTransTypeEqualTo(TransType.INCOME.name());
            if (transLogService.getCommonSwitch()) {
                criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            }
            List<TransLog> transLogList = transLogService.selectTransLogs(transLogExample);

            if(!CollectionUtils.isEmpty(transLogList)) {
                for (TransLog transLog : transLogList) {
                    if (!TransResultStatus.SUCCESS.name().equals(transLog.getResult())) {
                        log.warn("存在未入账成功的分期repayTransBo:{}", repayTransBo);
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private PaymentContractNoResp getContractNo(String cardNo) {
        List<PaymentContractNoResp> contractNos = paymentFeignClient.getContractNosByCardNo(cardNo);
        if (CollectionUtils.isEmpty(contractNos)) {
            return null;
        }

        List<PaymentContractNoResp> contractNoList = contractNos.stream().filter(contractNoResp -> DEFAULT_CHANNEL.contains(contractNoResp.getChannel())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(contractNoList)) {
            return null;
        }
        //默认取通联
        for (PaymentContractNoResp contractNoResp : contractNoList) {
            if (contractNoResp.getChannel().equals("ALLINPAY")) {
                return contractNoResp;
            }
        }
        return contractNoList.get(0);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
