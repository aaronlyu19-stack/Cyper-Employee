package cn.caijiajia.hbloandeal.aspect.handler.repay.sensor;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.hbloandeal.aspect.handler.BaseBizAopHandler;
import cn.caijiajia.hbloandeal.bo.sensor.SensorMessageTopic;
import cn.caijiajia.hbloandeal.bo.sensor.repay.BaseRepaySensorMessage;
import cn.caijiajia.hbloandeal.bo.sensor.repay.RepayCheckSensorMessage;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayInfoBo;
import cn.caijiajia.hbloandeal.repay.req.PendingRepayCheckSubmitReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/**
 * Created by Terry on 2019/10/28.
 */
@Service
@Slf4j
public class PackRepayV2CheckSensorHandler extends BaseBizAopHandler {
    @Override
    public void afterProceeded(Object[] args, Object result, CjjException exception) {
        if (args.length != 1 || !(args[0] instanceof PendingRepayCheckSubmitReq)) {
            log.error("统计打包还款还款检查切面失效", args);
            return;
        }

        PendingRepayCheckSubmitReq req = (PendingRepayCheckSubmitReq)args[0];
        RepayCheckSensorMessage message;
        if (exception instanceof CjjClientException) {
            CjjClientException clientException = (CjjClientException)exception;
            message = RepayCheckSensorMessage.builder()
                    .rejected(true)
                    .rejectReason(clientException.getMessage())
                    .rejectErrorCode(clientException.getCode())
                    .build();
        } else {
            message = RepayCheckSensorMessage.builder().build();
            message.fillExceptionInfo(exception);
        }

        if (CollectionUtils.isNotEmpty(req.getRepaymentList())) {
            message.setOrderNoList(req.getRepaymentList().stream().map(RepayInfoBo::getOrderNo).collect(Collectors.toList()));
        }

        message.setRepayFrom(BaseRepaySensorMessage.RepayFrom.PACK_REPAY);
        message.fillBaseParams();

        produceMessage(SensorMessageTopic.EXCHANGE_PACK_REPAY_CHECK, message);
    }
}
