package cn.caijiajia.channelcore.service.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;

/**
 * <pre>
 * 签约服务
 * bizflow新流程
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/5
 */
public interface ISigningCardHandlerService {

    /**
     * 签约
     * @param cardRequest
     * @return
     */
    DefaultResponseBody handle(SigningCardRequest cardRequest);

    /**
     * 同步签约
     * @param cardRequest
     * @return
     */
    DefaultResponseBody handleSync(SigningCardRequest cardRequest);
}
