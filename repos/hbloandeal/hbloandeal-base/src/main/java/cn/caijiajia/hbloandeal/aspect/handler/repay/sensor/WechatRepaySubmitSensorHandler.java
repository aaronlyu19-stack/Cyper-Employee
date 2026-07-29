package cn.caijiajia.hbloandeal.aspect.handler.repay.sensor;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.hbloandeal.aspect.handler.BaseBizAopHandler;
import cn.caijiajia.hbloandeal.bo.sensor.SensorMessageTopic;
import cn.caijiajia.hbloandeal.bo.sensor.repay.RepaySubmitSensorMessage;
import cn.caijiajia.hbloandeal.common.req.PrePayReq;
import cn.caijiajia.hbloandeal.util.LPUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;

/**
 * Created by Terry on 2019/10/29.
 */
@Service
@Slf4j
public class WechatRepaySubmitSensorHandler extends BaseBizAopHandler {
    private static final String CONNECTOR = ",";

    @Override
    public void afterProceeded(Object[] args, Object result, CjjException exception) {
        if (args.length != 1 && !(args[0] instanceof PrePayReq)) {
            log.error("统计微信还款切面失败", args);
            return;
        }

        PrePayReq req = (PrePayReq)args[0];
        String orderId = LPUtils.nvl(req.getOrderId(), "");
        String stageOrderIds = LPUtils.nvl(req.getStageOrderIdList(), "");

        RepaySubmitSensorMessage message = RepaySubmitSensorMessage.builder()
                .amount(req.getRepayAmount())
                .repayBy(RepaySubmitSensorMessage.RepayBy.WECHAT)
                .orderNoList(Arrays.asList(orderId.split(CONNECTOR)))
                .stageNoList(Arrays.asList(stageOrderIds.split(CONNECTOR)))
                .build();
        message.fillBaseParams();
        message.fillExceptionInfo(exception);

        if (BooleanUtils.isTrue(req.getIsPackPay())) {
            produceMessage(SensorMessageTopic.EXCHANGE_PACK_REPAY_SUBMIT, message);
        } else {
            produceMessage(SensorMessageTopic.EXCHANGE_DETAIL_REPAY_SUBMIT, message);
        }
    }
}
