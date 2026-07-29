package cn.caijiajia.channelcore.service.defaults;

import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;

/**
 * <pre>
 * 绑卡服务
 * bizflow新流程
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/5
 */
public interface IBindCardHandlerService {

    /**
     * 绑卡
     * @param request
     * @return
     */
    BindCardResponse handle(BindCardRequest request);
}
