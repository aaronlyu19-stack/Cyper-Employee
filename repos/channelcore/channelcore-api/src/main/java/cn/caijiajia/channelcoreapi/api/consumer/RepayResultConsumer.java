package cn.caijiajia.channelcoreapi.api.consumer;

import cn.caijiajia.channelcoreapi.service.repay.RepayResultService;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 还款结果消息消费
 *
 * @author: wuqingwu
 * @create: 2025/02/19 19:46
 */
@Component
@Slf4j
public class RepayResultConsumer {

    @Autowired
    private RepayResultService repayResultService;

    public void receiveRepayResult(@Payload Object message) {
        log.info("收到还款结果消息内容:{}", message instanceof String ? message : JSON.toJSONString(message));

        RepayApplyResultMsg repayApplyResultMsg;
        if (message instanceof String) {
            repayApplyResultMsg = JSON.parseObject(String.valueOf(message), RepayApplyResultMsg.class);
        } else {
            repayApplyResultMsg = JSON.parseObject(JSON.toJSONString(message), RepayApplyResultMsg.class);
        }

        //消息处理
        repayResultService.consumerRepayResult(repayApplyResultMsg);
    }

}
