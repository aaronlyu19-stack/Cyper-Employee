package cn.caijiajia.hbloandeal.aspect.handler.repay.sensor;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.hbloandeal.aspect.handler.BaseBizAopHandler;
import cn.caijiajia.hbloandeal.bo.sensor.SensorMessageTopic;
import cn.caijiajia.hbloandeal.bo.sensor.repay.BaseRepaySensorMessage;
import cn.caijiajia.hbloandeal.bo.sensor.repay.RepaySubmitSensorMessage;
import cn.caijiajia.hbloandeal.domain.RepayLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/10/29.
 */
@Service
@Slf4j
public class RepayResultSensorHandler extends BaseBizAopHandler {
    @Override
    public void afterProceeded(Object[] args, Object result, CjjException exception) {
        if (args.length < 1 || !(args[0] instanceof RepayLog)) {
            log.error("统计还款结果切面失败", args);
            return;
        }

        RepayLog repayLog = (RepayLog)args[0];
        RepaySubmitSensorMessage message = RepaySubmitSensorMessage.messageFromRepayLog(repayLog);
        if (message.getRepayFrom() == BaseRepaySensorMessage.RepayFrom.DETAIL_REPAY) {
            produceMessage(SensorMessageTopic.EXCHANGE_DETAIL_REPAY_RESULT, message);
        } else {
            produceMessage(SensorMessageTopic.EXCHANGE_PACK_REPAY_RESULT, message);
        }
    }
}
