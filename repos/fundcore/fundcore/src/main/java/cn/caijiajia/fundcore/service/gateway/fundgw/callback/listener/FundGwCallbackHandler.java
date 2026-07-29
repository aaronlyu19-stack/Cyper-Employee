package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener;

import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;

/**
 * 回调事件处理器
 *
 * @Author wangjingyuan
 * @Date 2019-12-16 10:12
 * @Version 1.0
 **/
public interface FundGwCallbackHandler {

    /**
     * 处理回调事件
     *
     * @param event
     * @return
     */
    String handle(FundGwCallbackEvent event);
}
