package cn.caijiajia.paymentengine.service.event.impl;

import cn.caijiajia.paymentengine.common.constant.EventType;
import cn.caijiajia.paymentengine.common.constant.PaymentengineConstant;
import cn.caijiajia.paymentengine.common.enums.DepositHandleStatusEnum;
import cn.caijiajia.paymentengine.common.enums.DepositHandleSubStatusEnum;
import cn.caijiajia.paymentengine.common.enums.ErrorRspCode;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositProcessRespBo;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositTradeBo;
import cn.caijiajia.paymentengine.repository.manager.IDepositTradeRepository;
import cn.caijiajia.paymentengine.service.base.DepositResolverFactory;
import cn.caijiajia.paymentengine.service.deposit.IDepositResolver;
import cn.caijiajia.tradecommon.tradeevent.bo.event.Event;
import cn.caijiajia.tradecommon.tradeevent.bo.event.HandleResult;
import cn.caijiajia.tradecommon.tradeevent.service.event.IEventHandler;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 14:48
 */
@Slf4j
@Service
public class DepositQueryHandler implements IEventHandler {
    @Autowired
    private IDepositTradeRepository depositTradeRepository;

    @Autowired
    private DepositResolverFactory depositResolverFactory;

    private static final String RETRYMSG = "扣款处理中，稍后重试";

    public static Event buildEvent() {
        return new Event(EventType.EVENTTYPE_DEPOSITY_QUERY, null, null, null, PaymentengineConstant.SYSTEM_NAME);
    }

    @Override
    public HandleResult handle(Event event) {
        Args.notNull(event, "event");
        Args.notNull(event.getBizSerial(), "bizSerial");
        if (!EventType.EVENTTYPE_DEPOSITY_QUERY.equals(event.getEventType())) {
            throw ExceptionUtils.innerError("当前handler无法处理此类型的事件：" + event.getEventType());
        }
        DepositTradeBo depositTradeBo = depositTradeRepository.selectByApplyNoOrBizSerial(event.getBizSerial(), null);
        if (Objects.isNull(depositTradeBo)) {
            throw ExceptionUtils.newServerException(ErrorRspCode.ENTITY_NOT_FOUND, "depositTradeBo:" + event.getBizSerial());
        }
        if (DepositHandleStatusEnum.isFinalStatus(depositTradeBo.getHandleStatus())) {
            log.warn("当前depositTrade已为最终状态，忽略处理 event:" + JSONObject.toJSONString(event));
            return HandleResult.success();
        }
        IDepositResolver resolver = depositResolverFactory.getDepositResolver(depositTradeBo.getDepositType());
        DepositProcessRespBo depositProcessRespBo = resolver.process(depositTradeBo);

        if (DepositHandleSubStatusEnum.isFinal(depositProcessRespBo.getHandleSubStatus())) {
            log.warn("当前deposit已为最终状态, event:" + JSONObject.toJSONString(event));
            return HandleResult.success();
        } else {
            return HandleResult.retry(RETRYMSG, null);
        }
    }

    @Override
    public String getEventType() {
        return EventType.EVENTTYPE_DEPOSITY_QUERY;
    }
}
