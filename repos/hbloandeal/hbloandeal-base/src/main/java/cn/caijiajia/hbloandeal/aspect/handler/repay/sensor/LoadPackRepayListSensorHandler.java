package cn.caijiajia.hbloandeal.aspect.handler.repay.sensor;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.hbloandeal.aspect.handler.BaseBizAopHandler;
import cn.caijiajia.hbloandeal.bo.sensor.SensorMessageTopic;
import cn.caijiajia.hbloandeal.bo.sensor.repay.BaseRepaySensorMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/10/28.
 */
@Service
@Slf4j
public class LoadPackRepayListSensorHandler extends BaseBizAopHandler {
    @Override
    public void afterProceeded(Object[] args, Object result, CjjException exception) {
        BaseRepaySensorMessage message = new BaseRepaySensorMessage();
        message.setRepayFrom(BaseRepaySensorMessage.RepayFrom.PACK_REPAY);
        message.fillExceptionInfo(exception);
        message.fillBaseParams();
        produceMessage(SensorMessageTopic.EXCHANGE_LOAD_PACK_REPAY_LIST, message);
    }
}