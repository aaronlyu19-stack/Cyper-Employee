package cn.caijiajia.payment.service.common;

import cn.caijiajia.payment.domain.bo.common.SendNotifyInput;
import cn.caijiajia.payment.domain.bo.common.SendNotifyOutput;

/**
 * 通知服务
 */
public interface INotifyService {

    /**
     * 发送通知
     *
     * @param sendNotifyInput
     * @return
     */
    SendNotifyOutput send(SendNotifyInput sendNotifyInput);

}
