package cn.caijiajia.payment.service.common.producer.bo;

import cn.caijiajia.payment.common.constant.NotifyEventEnum;
import lombok.Data;

import java.util.Map;

/**
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/5/8
 */
@Data
public class NotifyMsg {

    /**
     * 通知事件
     */
    private NotifyEventEnum notifyEventEnum;

    /**
     * 模板中参数
     */
    private Map<String, Object> msgData;

    private String userId;

}
