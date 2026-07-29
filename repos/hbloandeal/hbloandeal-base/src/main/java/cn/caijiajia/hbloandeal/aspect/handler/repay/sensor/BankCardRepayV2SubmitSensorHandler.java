package cn.caijiajia.hbloandeal.aspect.handler.repay.sensor;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.hbloandeal.aspect.handler.BaseBizAopHandler;
import cn.caijiajia.hbloandeal.bo.sensor.SensorMessageTopic;
import cn.caijiajia.hbloandeal.bo.sensor.repay.BaseRepaySensorMessage;
import cn.caijiajia.hbloandeal.bo.sensor.repay.RepaySubmitSensorMessage;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayInfoBo;
import cn.caijiajia.hbloandeal.repay.req.PendingRepaySubmitReq;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by Terry on 2019/10/29.
 */
@Service
@Slf4j
public class BankCardRepayV2SubmitSensorHandler extends BaseBizAopHandler {

    @Autowired
    private CacheService cacheService;

    @Override
    public void afterProceeded(Object[] args, Object result, CjjException exception) {
        if (args.length != 1 && !(args[0] instanceof PendingRepaySubmitReq)) {
            log.error("统计银行卡还款切面失败", args);
            return;
        }

        PendingRepaySubmitReq req = (PendingRepaySubmitReq)args[0];

        List<RepayInfoBo> repayInfoBoList = Lists.newArrayList();
        if (!"ENJOY_PAY".equalsIgnoreCase(req.getProductType()) && cacheService.get(req.getRepayToken()) != null) {
            repayInfoBoList = JSONObject.parseArray(cacheService.get(req.getRepayToken()), RepayInfoBo.class);
        }

        RepaySubmitSensorMessage message = RepaySubmitSensorMessage.builder()
                .repayBy(RepaySubmitSensorMessage.RepayBy.BANK_CARD)
                .build();
        message.fillExceptionInfo(exception);
        message.fillBaseParams();

        message.setRepayFrom(BaseRepaySensorMessage.RepayFrom.PACK_REPAY);
        if (CollectionUtils.isNotEmpty(repayInfoBoList)) {
            message.setOrderNoList(repayInfoBoList.stream().map(RepayInfoBo::getOrderNo).collect(Collectors.toList()));
        }

        produceMessage(SensorMessageTopic.EXCHANGE_PACK_REPAY_SUBMIT, message);
    }
}
