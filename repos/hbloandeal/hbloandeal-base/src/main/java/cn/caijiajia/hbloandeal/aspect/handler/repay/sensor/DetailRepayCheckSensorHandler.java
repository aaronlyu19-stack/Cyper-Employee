package cn.caijiajia.hbloandeal.aspect.handler.repay.sensor;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.hbloandeal.aspect.handler.BaseBizAopHandler;
import cn.caijiajia.hbloandeal.bo.sensor.SensorMessageTopic;
import cn.caijiajia.hbloandeal.bo.sensor.repay.BaseRepaySensorMessage;
import cn.caijiajia.hbloandeal.bo.sensor.repay.RepayCheckSensorMessage;
import cn.caijiajia.hbloandeal.common.constant.BaseEnum;
import cn.caijiajia.hbloandeal.common.req.RepayCheckReq;
import cn.caijiajia.hbloandeal.common.resp.RepayCheckResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/10/28.
 */
@Service
@Slf4j
public class DetailRepayCheckSensorHandler extends BaseBizAopHandler {

    @Override
    public void afterProceeded(Object[] args, Object result, CjjException exception) {
        if (args.length != 1 || !(args[0] instanceof RepayCheckReq)) {
            log.error("统计借还详情还款检查切面失效", args);
            return;
        }

        RepayCheckReq req = (RepayCheckReq)args[0];
        RepayCheckResp resp = (RepayCheckResp)result;
        if (resp == null) {
            resp = new RepayCheckResp();
        }

        RepayCheckSensorMessage message = RepayCheckSensorMessage.builder()
                .rejected(StringUtils.equals(resp.getStatus(), BaseEnum.FAILED.toString()))
                .rejectReason(resp.getMessage())
                .rejectErrorCode(resp.getErrorCode())
                .build();
        message.setRepayFrom(BaseRepaySensorMessage.RepayFrom.DETAIL_REPAY);
        message.setStageNoList(req.getStagePlanNoList());
        message.setAmount(resp.getRepayAmount());
        message.fillBaseParams();
        message.fillExceptionInfo(exception);

        produceMessage(SensorMessageTopic.EXCHANGE_DETAIL_REPAY_CHECK, message);
    }
}