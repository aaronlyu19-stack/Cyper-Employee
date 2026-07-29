package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.constant.NotifyEventEnum;
import cn.caijiajia.payment.common.constant.NotifyWayEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * 发送通知信息
 */
@Setter
@Getter
public class SendNotifyInput {

    /**
     * 目前发送通知时没有指定通知方式，预留字段
     */
    private NotifyWayEnum notifyWayEnum;

    private NotifyEventEnum notifyEventEnum;

    private List<String> uidList;

    private Map<String, Object> messageData;

}
