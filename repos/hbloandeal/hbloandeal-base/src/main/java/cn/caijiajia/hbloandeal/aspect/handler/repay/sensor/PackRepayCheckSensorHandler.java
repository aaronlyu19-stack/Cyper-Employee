package cn.caijiajia.hbloandeal.aspect.handler.repay.sensor;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.hbloandeal.aspect.handler.BaseBizAopHandler;
import cn.caijiajia.hbloandeal.bo.sensor.SensorMessageTopic;
import cn.caijiajia.hbloandeal.bo.sensor.repay.BaseRepaySensorMessage;
import cn.caijiajia.hbloandeal.bo.sensor.repay.RepayCheckSensorMessage;
import cn.caijiajia.hbloandeal.common.req.PackRepayCheckReq;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.StringUtils;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/10/28.
 */
@Service
@Slf4j
public class PackRepayCheckSensorHandler extends BaseBizAopHandler {
    @Override
    public void afterProceeded(Object[] args, Object result, CjjException exception) {
        if (args.length != 1 || !(args[0] instanceof PackRepayCheckReq)) {
            log.error("统计打包还款还款检查切面失效", args);
            return;
        }

        PackRepayCheckReq req = (PackRepayCheckReq)args[0];
        RepayCheckSensorMessage message;
        if ((exception instanceof CjjClientException)) {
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

        if (StringUtils.equals(req.getRepaymentType(), PendingRepaymentTypeEnum.THIRTY_DAY.toString())) {
            message.setStageNoList(req.getRepaymentList());
        } else {
            message.setOrderNoList(req.getRepaymentList());
        }

        message.setAmount(req.getTotalAmount());
        message.setRepayFrom(BaseRepaySensorMessage.RepayFrom.PACK_REPAY);
        message.fillBaseParams();

        produceMessage(SensorMessageTopic.EXCHANGE_PACK_REPAY_CHECK, message);
    }
}
