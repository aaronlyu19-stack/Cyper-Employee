package cn.caijiajia.channelcore.controller.mq.consumer;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.channelcore.components.api.RepayApiService;
import cn.caijiajia.channelcore.components.common.BizFlowCommonExeService;
import cn.caijiajia.channelcore.components.service.repay.RepayDbService;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.repository.entity.RepayOrder;
import cn.caijiajia.repayengine.common.api.msg.RepayResultMsg;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 功能描述：接受协议信息
 *
 * @author 刘豪
 * @date 2024/9/18 19:04
 */
@Component
@Slf4j
public class RepayEngineConsumer {

    @Autowired
    private RepayApiService repayApiService;

    @Resource
    private PlanBizSystemTriggerService planBizSystemTriggerService;


    @Resource
    private RepayDbService repayDbService;

    @Resource
    private BizFlowCommonExeService bizFlowCommonExeService;


    /**
     * 接收借款结果消息，重新唤起bizflow
     *
     * @param message 协议通过消息
     */
    public void receiveRepayResultMsg(@Payload RepayResultMsg message) {
        log.info("receive message: {}", JSON.toJSONString(message));
        List<RepayOrder> repayOrderList = repayDbService.listByChannelSerial(Constants.HB_ROUTENAME, message.getBizSerial());
        RepayOrderStatusEnum repayOrderStatus = repayApiService.getRepayOrderStatus(repayOrderList);
        if (RepayOrderStatusEnum.isFinalStatus(repayOrderStatus)) {
            return;
        }
        // 重新唤起bizflow
        String bizKey = bizFlowCommonExeService.getBizKey(BizSceneEnum.REPAY);
        planBizSystemTriggerService.rerunSystemPlanV2(bizKey, message.getBizSerial(), true);
    }

}
