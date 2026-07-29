package cn.caijiajia.hbloandeal.aspect.handler.repay.sensor;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.hbloandeal.aspect.handler.BaseBizAopHandler;
import cn.caijiajia.hbloandeal.bo.sensor.SensorMessageTopic;
import cn.caijiajia.hbloandeal.bo.sensor.repay.BaseRepaySensorMessage;
import cn.caijiajia.hbloandeal.bo.sensor.repay.LoadRepayDetailSensorMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/10/28.
 */
@Service
@Slf4j
public class LoadRepayDetailSensorHandler extends BaseBizAopHandler {

    @Override
    public void afterProceeded(Object[] args, Object result, CjjException exception) {
        if (args.length != 2 || !(args[1] instanceof String)) {
            log.error("统计加载借还详情切面失效", args);
            return;
        }

        String orderNo = (String) args[1];
        LoadRepayDetailSensorMessage message = LoadRepayDetailSensorMessage.builder().orderNo(orderNo).build();
        message.setRepayFrom(BaseRepaySensorMessage.RepayFrom.DETAIL_REPAY);
        message.fillBaseParams();
        message.fillExceptionInfo(exception);

        produceMessage(SensorMessageTopic.EXCHANGE_LOAD_REPAY_DETAIL, message);
    }
}
