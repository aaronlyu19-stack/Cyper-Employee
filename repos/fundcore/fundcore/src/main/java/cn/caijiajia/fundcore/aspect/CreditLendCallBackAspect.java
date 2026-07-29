package cn.caijiajia.fundcore.aspect;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.info.StageOrderLifeCycleMsgBo;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.sunline.common.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;


/**
 * @desc ：授信放款回调增加切点发送消息到fundwall，落库life_cycle
 * @author ：liugaochao
 * @date ：2025/03/10
 **/
@Slf4j
@Aspect
@Component
public class CreditLendCallBackAspect {

    @Resource
    private BankDockingProducer bankDockingProducer;

    @Resource
    private Configs configs;

    @Pointcut(value = "execution(* cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.FundGwCallbackHandler.handle(..)) && args(event)")
    public void pointcutCallBackEventHandle(FundGwCallbackEvent event) {}

    /**
     * 环绕通知,流程节点执行前将结果发送到fundwall,视为执行过该节点
     * @param event    FundGwCallbackEvent
     * @throws Throwable Throwable
     */
    @Around(value = "pointcutCallBackEventHandle(event)", argNames = "joinPoint,event")
    public Object doAround(ProceedingJoinPoint joinPoint, FundGwCallbackEvent event) throws Throwable {
        // 订单生命周期-发送业务流节点状态,执行前--包装消息体
        log.info("订单全生命周期切面执行,资方回调,切面event={}", event);
        //回调消息体没有资方,业务类型,报文,直接执行
        if (event == null || event.getBank() == null || event.getContent() == null || event.getBizSupport() == null) {
            return joinPoint.proceed();
        }

        //配置化
        //业务类型不属于授信回调,放款回调,直接执行 BizSupportEnum.LEND_NOTIFY  BizSupportEnum.CREDIT_NOTIFY_BY_LEND  BizSupportEnum.CREDIT_NOTIFY
        List<String> fundCallBackSendMsgBizTypeList = configs.getFundCallBackSendMsgBizType();
        if (Objects.isNull(fundCallBackSendMsgBizTypeList) ||
                fundCallBackSendMsgBizTypeList.isEmpty() ||
                !fundCallBackSendMsgBizTypeList.contains(event.getBizSupport().name())) {
            return joinPoint.proceed();
        }

        StageOrderLifeCycleMsgBo msgBo = new StageOrderLifeCycleMsgBo();

        // 消息非空,执行任务并发送执行完成后消息
        long start = System.currentTimeMillis();

        msgBo.setBizExeTime(new Date(start));
        Map<String, Object> extInfo = new HashMap<>();
        extInfo.put("_retryTimes", 1);
        msgBo.setExtInfo(extInfo);

        try {
            // 执行流程
            return joinPoint.proceed();
        } catch (Throwable t) {
            log.info("订单全生命周期切面执行,资方回调错误,event={},error={}", event, t.toString());
            msgBo.getExtInfo().put("errorMsg", t.getMessage());
            throw  t;
        } finally {
            // 订单生命周期-发送业务流节点状态,执行后
            sendAfterCallBackProcess(event, msgBo);
        }
    }

    /**
     * 回调执行后,包装msgBo并且 发送lifeCycle消息体
     * @param event event
     * @param msgBo msgBo
     */
    private void sendAfterCallBackProcess(FundGwCallbackEvent event, StageOrderLifeCycleMsgBo msgBo) {
        //设置业务回调时间进行落库
        if (StringUtils.isBlank(event.getBizSerial())) {
            log.info("订单全生命周期切面执行,资方回调,没有拿到对应的biz_serial,不发送MQ,event={}", event);
            return;
        }
        //checkResult 如果checkResult 为false,不会拉起业务流,此种情况,接口处理的时候都是直接响应success给资方,所以这时候不发送MQ到fundwall
        if (!event.getNotifyCheckResult().equals(Boolean.TRUE)) {
            log.info("订单全生命周期切面执行,资方回调,checkResult为false,不发送MQ, event={}", event);
            return;
        }
        String lifeCycleStatus = getLifeCycleStatus(event);
        msgBo.setStatus(lifeCycleStatus);

        msgBo.setBank(event.getBank().name());
        msgBo.setBizSerial(event.getBizSerial());
        msgBo.setMsgPeriod("after");
        msgBo.setMsgId(UuidUtils.getUuid());

        msgBo.getExtInfo().put("execCost", System.currentTimeMillis() - msgBo.getBizExeTime().getTime());
        //
        log.info("订单全生命周期切面执行,资方回调发送消息到fundwall,msgBo={}", msgBo);

        bankDockingProducer.sendBizFlowStatusMsg(msgBo);
    }

    /**
     * 回调执行前,构建lifeCycle消息体
     * @param event FundGwCallbackEvent
     * @return StageOrderLifeCycleMsgBo
     */
    private String getLifeCycleStatus(FundGwCallbackEvent event) {
        String status = "CREDIT_CALLBACK";
        if (event.getBizSupport().equals(BizSupportEnum.LEND_NOTIFY)) {
            status = "LEND_CALLBACK";
        }
        return status;
    }


    //切点如果放在此处,后面拿biz_serial会很麻烦,需要改动的内容比较多,综合考虑,往里进一步,时间影响就是解析报文的一个时间,可大致忽略
    //@Pointcut(value = "execution(* cn.caijiajia.fundcore.service.gateway.fundgw.callback.FundGatewayCallbackService.handle(..)) && args(request, headerMap)", argNames = "request,headerMap")
    //public void pointcutCallBackHandle(GateWayMessageRequest request, Map<String, String> headerMap) {}
}
