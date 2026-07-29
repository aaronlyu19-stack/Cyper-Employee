package cn.caijiajia.fundcore.aspect;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.infrustracture.mq.info.StageOrderLifeCycleMsgBo;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.standard.BizFlowProcessStatusService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 订单全生命周期状态切面
 * 切入BizFlow接口BizFlowProcess的process方法,对执行过的流程节点状态进行获取,发送至fundwall,实现订单全生命周期管理
 * @author bazhandao
 * @date 2023-04-27
 */
@Slf4j
@Aspect
@Component
public class StageOrderLifeCycleStatusAspect<T> {

    @Resource
    private BizFlowProcessStatusService<T> bizFlowProcessStatusService;

    @Resource
    private StageOrderService stageOrderService;

    @Resource
    private CreditInfoService creditInfoService;

    @Resource
    private FundConfigService fundConfigService;

    /**
     * 切入点
     * @param context
     */
    @Pointcut("execution(* cn.caijiajia.bizflow.common.api.BizFlowProcess.process(..)) && args(context)")
    public void pointCut(ProcessContext<T> context) {

    }

    /**
     * 环绕通知,流程节点执行前将结果发送到fundwall,视为执行过该节点
     * @param joinPoint
     * @param context
     * @return
     * @throws Throwable
     */
    @Around(value = "pointCut(context)", argNames = "joinPoint,context")
    public Object doAround(ProceedingJoinPoint joinPoint, ProcessContext<T> context) throws Throwable {
//        log.info("订单全生命周期切面执行,发送消息到fundwall,bizKey={}, bizSerial={}", context.getBizKey(), context.getBizSerial());
        // 订单生命周期-发送业务流节点状态,执行前
        Class<?> clazz = joinPoint.getTarget().getClass();
        StageOrderLifeCycleMsgBo msg = sendBeforeProcess(clazz, context);
        if (msg == null) {
            // 消息为空直接执行流程任务
            return joinPoint.proceed();
        }
        // 消息非空,执行任务并发送执行完成后消息
        long start = System.currentTimeMillis();
        //设置业务流节点执行时间进行落库
        msg.setBizExeTime(new Date(start));
        try {
            // 执行流程
            ProcessResult processResult = (ProcessResult) joinPoint.proceed();
            msg.getExtInfo().put("execStatus", processResult.getProcessExecStatus().name());
            msg.getExtInfo().put("execMsg", processResult.getMessage());
            return processResult;
        } catch (Throwable t) {
            msg.getExtInfo().put("errorMsg", t.getMessage());
            throw  t;
        } finally {
            // 订单生命周期-发送业务流节点状态,执行后
            msg.getExtInfo().put("execCost", System.currentTimeMillis() - start);
            sendAfterProcess(msg);
        }
    }

    /**
     * 流程执行前发送订单全生命周期状态消息
     * @author bazhandao
     * @date 2023-04-27
     * @param processContext
     * @return
     */
    private StageOrderLifeCycleMsgBo sendBeforeProcess(Class<?> clazz, ProcessContext<T> processContext) {
        StageOrderLifeCycleMsgBo msg = bizFlowProcessStatusService.buildStageOrderLifeCycleMsg(clazz, processContext);
        if (msg == null) {
            log.info("warning sendBeforeProcess StageOrderLifeCycleMsgBo is null!");
        }
        return msg;
    }

    /**
     * 流程执行后发送订单全生命周期状态消息
     * @author bazhandao
     * @date 2023-04-27
     * @param msg
     * @return
     */
    private void sendAfterProcess(StageOrderLifeCycleMsgBo msg) {
        // 发送执行后消息
        if (msg != null) {
            msg.setMsgPeriod("after");
            // 补全参数
            try {
                StageOrder stageOrder = stageOrderService.getStageOrderBizSerial(msg.getBizSerial());
                if (stageOrder != null) {
                    msg.setAssetId(stageOrder.getAssetId());
                    if (StringUtils.isNotBlank(stageOrder.getLoanReceiptNo())) {
                        msg.setLoanReceiptNo(stageOrder.getLoanReceiptNo());
                    }
                    msg.setStageOrderNo(stageOrder.getStageOrderNo());
                    msg.setBank(stageOrder.getFund());
                    msg.setAmount(stageOrder.getAmount());
                    msg.setTotalStage(stageOrder.getTotalStage());
                    msg.setHbStatus(stageOrder.getHbStatus());
                    msg.setFundStatus(stageOrder.getFundStatus());
                    msg.setTransSerial(stageOrder.getTransSerial());
                    msg.setBizDate(stageOrder.getBizDate());
                    msg.setOrderCreatedAt(stageOrder.getCreatedAt());
                    msg.setOrderUpdatedAt(stageOrder.getUpdatedAt());
                    msg.setAccountNo(stageOrder.getAccountNo());
                    msg.setFundAccountNo(stageOrder.getFundAccountNo());
                    msg.setLendCardNo(stageOrder.getLendCardNo());
                    msg.setCmsgNo(stageOrder.getCmsqNo());
                    msg.setLoanOrg(stageOrder.getLoanOrg());
                    if (fundConfigService.ifLightAsset(stageOrder.getFund(), stageOrder.getAssetId())) {
                        msg.setAssetAttribute("轻资产");
                    } else {
                        msg.setAssetAttribute("重资产");
                    }
                    CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                            .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                            .assetId(stageOrder.getAssetId()).build());
                    if (creditInfo != null) {
                        msg.setCreditCertNo(creditInfo.getCertNo());
                        msg.setCreditNo(creditInfo.getCreditNo());
                        msg.setCreditStatus(creditInfo.getCreditStatus());
                        msg.setCreditLimit(creditInfo.getCreditLimit());
                        msg.setCreditAvaliableLimit(creditInfo.getCreditAvailableLimit());
                        msg.setCreditBankAccountNo(creditInfo.getBankAccountNo());
                        msg.setCreditRsv1(creditInfo.getRsv1());
                        msg.setCreditRsv2(creditInfo.getRsv2());
                        msg.setCreditRsv3(creditInfo.getRsv3());
                        msg.setCreditAt(creditInfo.getCreditAt());
                        msg.setCreditCreatedAt(creditInfo.getCreatedAt());
                        msg.setCreditUpdatedAt(creditInfo.getUpdatedAt());
                    }
                }
            } catch (Exception e) {
                log.error("补全订单生命周期参数出错!", e);
            }
            bizFlowProcessStatusService.sendMsg(msg);
        }
    }

}
