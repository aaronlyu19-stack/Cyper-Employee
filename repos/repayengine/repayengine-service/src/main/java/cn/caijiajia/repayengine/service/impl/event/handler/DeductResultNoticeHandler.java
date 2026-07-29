package cn.caijiajia.repayengine.service.impl.event.handler;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.handler.HandleResult;
import cn.caijiajia.repayengine.service.event.handler.IEventHandler;
import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import cn.caijiajia.repayengine.service.monitor.channeldeduct.IChannelDeductMonitor;
import cn.caijiajia.repayengine.service.monitor.channeldeduct.dto.DeductResultNoticeInput;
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
 * 扣款结果通知
 *
 * @author liMingLiang
 * @date 2020/7/17
 */
@Slf4j
@Service
public class DeductResultNoticeHandler implements IEventHandler {

    private static final RELog RE_LOG = RELog.of(log);
    private static final String KEY_INPUT = "input";

    @Autowired
    private RepayPropertyValidator validator;

    @Autowired
    private IChannelDeductMonitor channelDeductMonitor;

    public static Event buildEvent(DeductResultNoticeInput input) {
        Args.notNull(input.getDeductSerial(), "deductBillNo");
        return new Event(EventType.EVENTTYPE_DEDUCT_RESULT_NOTICE, buildEventData(input), input.getDeductSerial(), input.getDeductSerial());
    }

    private static Map<String, String> buildEventData(DeductResultNoticeInput input) {
        return TradeUtils.asMap(KEY_INPUT, JSON.toJSONString(input));
    }

    @Override
    public HandleResult handle(Event event) {
        Args.notNull(event, "event");
        if (!EventType.EVENTTYPE_DEDUCT_RESULT_NOTICE.equals(event.getEventType())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR, "当前handler无法处理此类型的事件：" + event.getEventType());
        }
        DeductResultNoticeInput input = JSON.parseObject(event.getEventData().get(KEY_INPUT), DeductResultNoticeInput.class);
        validator.validate(input);
        //直接发送消息，如果消息发送失败，则下次等等重试
        try {
            channelDeductMonitor.deductResultNotice(input);
            return HandleResult.success();
        } catch (Exception e) {
            RE_LOG.warn(e, "向台账推送扣款成功数据，推送发生异常");
            return HandleResult.fail(e.getMessage());
        }
    }
}
