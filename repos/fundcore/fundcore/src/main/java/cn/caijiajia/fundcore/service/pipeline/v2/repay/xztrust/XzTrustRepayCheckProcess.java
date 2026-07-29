package cn.caijiajia.fundcore.service.pipeline.v2.repay.xztrust;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayCheckServiceV2;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.RepayCheckHandlerFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class XzTrustRepayCheckProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private IRepayCheckServiceV2 repayCheckService;
    @Autowired
    private PaymentFeignClient paymentFeignClient;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayCheckHandlerFactory repayCheckHandlerFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {

            Map<String, Integer> checkResult = repayCheckHandlerFactory.handlerRepayCheck(repayTransBo);
            // 不在灰度内，走之前的流程
            if (checkResult == null) {
                checkResult = repayCheckService.check(repayTransBo.getBank(), repayTransBo.getRepayReq().getStagePlans());
            }
            repayTransBo.setResultMap(checkResult);
            log.info("XzTrustRepayCheckProcess:bizSerial:{}, checkResult:{}", repayTransBo.getBizSerial(), JSON.toJSONString(repayTransBo.getResultMap()));


            repayTransBo.getRepayReq().setOrderNo(repayTransBo.getRepayReq().getStagePlans().get(0).getStageOrderNo());
            //检查上一期是否已还
            checkPreStageNoIsPayOff(repayTransBo);
            //获取支付协议号
            List<PaymentContractNoResp> contractNoResps = paymentFeignClient.getContractNosByCardNo(repayTransBo.getRepayReq().getCardNo());
            String rpyAgreementNo = "";
            if (CollectionUtils.isNotEmpty(contractNoResps)) {
                Optional<PaymentContractNoResp> contractNoRespOptional = contractNoResps.stream().filter(contractNoResp -> contractNoResp.getChannel().equals("ALLINPAY")).findFirst();
                if (contractNoRespOptional.isPresent()) {
                    rpyAgreementNo = contractNoRespOptional.get().getContractNo();
                }
            }

            JSONObject dataJson = new JSONObject();
            dataJson.put("rpyAgreementNo", rpyAgreementNo);
            repayTransBo.setDataJson(dataJson);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
        } catch (CjjClientException e) {
            log.warn("还款校验不通过", e);
            if (ErrorResponse.PROJECT_ALREADY_END_ERROR_CODE == e.getCode()) {
                buildRepayEndContext(e,repayTransBo,processContext);
            } else {
                buildRepayFailContext(e, repayTransBo, processContext);
            }

        } catch (Exception e) {
            log.warn("还款校验不通过", e);
            buildRepayFailContext(e, repayTransBo, processContext);
        }
        return createSuccessProcessResult();
    }

    private void buildRepayEndContext(Exception e, RepayTransBo repayTransBo, ProcessContext<RepayTransBo> processContext) {
        RepayResult result = RepayResult.builder().status(StatusEnum.SUCCESS)
                .retMsg( e.getMessage())
                .build();
        repayTransBo.setRepayResult(result);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
    }

    private void buildRepayFailContext(Exception e,RepayTransBo repayTransBo,ProcessContext<RepayTransBo> processContext) {
        RepayResult result = RepayResult.builder().status(StatusEnum.FAIL)
                .retMsg("还款校验不通过:" + e.getMessage())
                .build();
        repayTransBo.setRepayResult(result);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
    }

    private void checkPreStageNoIsPayOff(RepayTransBo repayTransBo) {
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        int stageNo = Collections.min(planNos);
        if (stageNo > 1) {
            stageNo = stageNo - 1;
            StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getOrderNo(), stageNo);
            if (stagePlan != null && !StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus())) {
                throw CommonExceptionFactory.skipPlanException;
            }
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
