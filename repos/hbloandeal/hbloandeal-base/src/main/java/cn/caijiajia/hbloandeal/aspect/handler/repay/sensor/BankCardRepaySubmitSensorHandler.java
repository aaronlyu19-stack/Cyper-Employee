package cn.caijiajia.hbloandeal.aspect.handler.repay.sensor;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.hbloandeal.aspect.handler.BaseBizAopHandler;
import cn.caijiajia.hbloandeal.bo.sensor.SensorMessageTopic;
import cn.caijiajia.hbloandeal.bo.sensor.repay.BaseRepaySensorMessage;
import cn.caijiajia.hbloandeal.bo.sensor.repay.RepaySubmitSensorMessage;
import cn.caijiajia.hbloandeal.common.bo.RepaymentConfirmReq;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.StringUtils;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/10/29.
 */
@Service
@Slf4j
public class BankCardRepaySubmitSensorHandler extends BaseBizAopHandler {
    @Override
    public void afterProceeded(Object[] args, Object result, CjjException exception) {
        if (args.length != 1 && !(args[0] instanceof RepaymentConfirmReq)) {
            log.error("统计银行卡还款切面失败", args);
            return;
        }

        RepaymentConfirmReq req = (RepaymentConfirmReq)args[0];

        RepaySubmitSensorMessage message = RepaySubmitSensorMessage.builder()
                .amount(req.getRepayAmount())
                .repayBy(RepaySubmitSensorMessage.RepayBy.BANK_CARD)
                .build();
        message.fillExceptionInfo(exception);
        message.fillBaseParams();

        if (req.isPackRepayment()) {
            message.setRepayFrom(BaseRepaySensorMessage.RepayFrom.PACK_REPAY);
            if (StringUtils.equals(req.getRepaymentType(), PendingRepaymentTypeEnum.THIRTY_DAY.toString())) {
                message.setStageNoList(req.getStagePlanNoList());
            } else {
                message.setOrderNoList(req.getStagePlanNoList());
            }

            produceMessage(SensorMessageTopic.EXCHANGE_PACK_REPAY_SUBMIT, message);
        } else {
            message.setRepayFrom(BaseRepaySensorMessage.RepayFrom.DETAIL_REPAY);
            message.setStageNoList(req.getStagePlanNoList());

            produceMessage(SensorMessageTopic.EXCHANGE_DETAIL_REPAY_SUBMIT, message);
        }
    }
}
