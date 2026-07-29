package cn.caijiajia.repayengine.consumer;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.msg.PaymentDeductResultMsg;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import cn.caijiajia.repayengine.service.repay.IRepayApplyBizFlowService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/03/01 16:38
 */
@Component
@Slf4j
public class QueueConsumer {

    @Autowired
    private IRepayApplyBizFlowService repayApplyBizFlowService;
    @Autowired
    private IGrayRouteService grayRouteService;
    /**
     * 接受资金还款回灌消息
     * @param message
     */
    public void receiveRepayApply(@Payload Object message) {
        log.info("还款引擎收到还款回灌消息内容：{}", message instanceof String ? message : JSONObject.toJSONString(message));
        RepayApplySubmitReq repayApplySubmitReq = null;
        if (message instanceof String) {
            repayApplySubmitReq = JSONObject.parseObject(String.valueOf(message), RepayApplySubmitReq.class);
        } else {
            repayApplySubmitReq = JSONObject.parseObject(JSONObject.toJSONString(message), RepayApplySubmitReq.class);
        }
        //资方批扣回灌添加试算模式
        repayApplySubmitReq.fetchExtInfoMap().put(Constant.TRIAL_MODE, Constant.RECHARGE_TRIAL);
        //进行还款提交流程。
        grayRouteService.preRepayApply(repayApplySubmitReq);
        RepayApplySubmitResp resp = repayApplyBizFlowService.repayApply(repayApplySubmitReq);
        if(resp != null && RepayStatus.isInitAbort(resp.getStatus())){
            log.warn("还款引擎消费还款回灌消息异常,提交还款失败,返回:{}",JSONObject.toJSONString(resp));
        }
    }


    /**
     * 接受payment扣款结果消息
     * @param message
     */
    public void receiveDeductResult(@Payload Object message) {
        log.info("还款引擎收到扣款结果消息内容:{}", message instanceof String ? message : JSONObject.toJSONString(message));
        PaymentDeductResultMsg paymentDeductResultMsg = null;
        if (message instanceof String) {
            paymentDeductResultMsg = JSONObject.parseObject(String.valueOf(message), PaymentDeductResultMsg.class);
        } else {
            paymentDeductResultMsg = JSONObject.parseObject(JSONObject.toJSONString(message), PaymentDeductResultMsg.class);
        }
        if(paymentDeductResultMsg == null || StringUtils.isBlank(paymentDeductResultMsg.getBizSerial())){
            log.warn("还款引擎消费扣款结果消息异常,消息体必要参数为空");
        }
        repayApplyBizFlowService.restoreBizFlow(paymentDeductResultMsg);
    }
}
