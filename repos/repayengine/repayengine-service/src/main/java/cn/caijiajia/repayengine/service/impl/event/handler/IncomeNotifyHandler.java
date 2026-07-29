package cn.caijiajia.repayengine.service.impl.event.handler;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.handler.HandleResult;
import cn.caijiajia.repayengine.service.event.handler.IEventHandler;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 入账结果通知
 *
 * @author liMingLiang
 * @date 2020/8/14
 */
@Slf4j
@Service
public class IncomeNotifyHandler implements IEventHandler {

    private static final RELog RE_LOG = RELog.of(log);
    private static final String KEY_INPUT = "input";

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    public static Event buildEvent(IncomeNotify incomeNotify) {
        Args.notNull(incomeNotify.getBizSerial(), "bizSerial");
        return new Event(EventType.EVENTTYPE_INCOME_RESULT_NOTIFY, buildEventData(incomeNotify), incomeNotify.getBizSerial(), incomeNotify.getBizSerial());
    }

    private static Map<String, String> buildEventData(IncomeNotify incomeNotify) {
        return TradeUtils.asMap(KEY_INPUT, JSON.toJSONString(incomeNotify));
    }

    @Override
    public HandleResult handle(Event event) {
        Args.notNull(event, "event");
        if (!EventType.EVENTTYPE_INCOME_RESULT_NOTIFY.equals(event.getEventType())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR, "当前handler无法处理此类型的事件：" + event.getEventType());
        }
        IncomeNotify incomeNotify = JSON.parseObject(event.getEventData().get(KEY_INPUT), IncomeNotify.class);
        //直接发送消息，如果消息发送失败，则下次等等重试
        try {
            bankGatewayProxyService.incomeNotify(incomeNotify);
            return HandleResult.success();
        } catch (Exception e) {
            RE_LOG.warn(e, "向BG推送入账结果数据，推送发生异常");
            return HandleResult.fail(e.getMessage());
        }
    }
}
