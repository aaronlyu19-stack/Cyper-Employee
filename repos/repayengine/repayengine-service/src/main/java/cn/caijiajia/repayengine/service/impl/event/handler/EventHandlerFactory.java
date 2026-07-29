package cn.caijiajia.repayengine.service.impl.event.handler;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.handler.IEventHandler;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author guoxijin
 * @date 2018/6/5 18:32
 */
@Component
public class EventHandlerFactory {

    private static final Map<String, IEventHandler> HANDLER_MAP = new HashMap<>();

    @Resource(name = "repayRefundHandler")
    private RepayRefundHandler repayRefundHandler;
    @Resource(name = "repayRebateHandler")
    private RepayRebateHandler repayRebateHandler;
    @Resource(name = "repayResultMsgHandler")
    private RepayResultMsgHandler repayResultMsgHandler;
    @Autowired
    private DeductResultNoticeHandler deductResultNoticeHandler;
    @Autowired
    private IncomeNotifyHandler incomeNotifyHandler;
    @Autowired
    private PushIncomeResultToAsHandler pushIncomeResultToAsHandler;
    @Autowired
    private CommonCompensateHandler commonCompensateHandler;

    @PostConstruct
    public void start() {
        HANDLER_MAP.put(EventType.EVENTTYPE_REPAY_REFUND, repayRefundHandler);
        HANDLER_MAP.put(EventType.EVENTTYPE_REPAY_REBATE, repayRebateHandler);
        HANDLER_MAP.put(EventType.EVENTTYPE_MSG_REPAY_RESULT, repayResultMsgHandler);
        HANDLER_MAP.put(EventType.EVENTTYPE_DEDUCT_RESULT_NOTICE, deductResultNoticeHandler);
        HANDLER_MAP.put(EventType.EVENTTYPE_INCOME_RESULT_NOTIFY, incomeNotifyHandler);
        HANDLER_MAP.put(EventType.EVENTTYPE_INCOME_RESULT_TO_AS, pushIncomeResultToAsHandler);
        HANDLER_MAP.put(EventType.EVENTTYPE_COMMON_COMPENSATE, commonCompensateHandler);
    }

    public IEventHandler getEventHandler(String eventType) {
        Args.notNull(eventType, "eventType");
        IEventHandler handler = HANDLER_MAP.get(eventType);
        if (handler == null) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR,
                    "没有找到事件类型为" + eventType +
                            "的处理类。");
        }
        return handler;
    }
}
