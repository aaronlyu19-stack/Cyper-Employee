package cn.caijiajia.payment.domain.bo.common.event;

import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.Data;

/**
 * @author houjun
 * @date 2018/6/5 13:37
 */
@Data
public class EventHandleResult {

    private EventHandleStatusEnum eventHandleStatus;
    private String handleMsg;


    public static EventHandleResult success() {
        EventHandleResult hr = new EventHandleResult();
        hr.setEventHandleStatus(EventHandleStatusEnum.SUCCESS);
        hr.setHandleMsg("处理成功");
        return hr;
    }
    public static EventHandleResult finish(String msg) {
        EventHandleResult hr = new EventHandleResult();
        hr.setEventHandleStatus(EventHandleStatusEnum.SUCCESS);
        hr.setHandleMsg(msg);
        return hr;
    }

    public static EventHandleResult retry(String handleMsg) {
        EventHandleResult hr = new EventHandleResult();
        hr.setEventHandleStatus(EventHandleStatusEnum.RETRY);
        hr.setHandleMsg(handleMsg);
        return hr;
    }

    public static EventHandleResult fail(String handleMsg) {
        EventHandleResult hr = new EventHandleResult();
        hr.setEventHandleStatus(EventHandleStatusEnum.FAILED);
        hr.setHandleMsg(TradeUtils.nvl(handleMsg, "处理失败"));
        return hr;
    }
}
