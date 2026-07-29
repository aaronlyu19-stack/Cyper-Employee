package cn.caijiajia.channelcore.service.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;

/**
 * <pre>
 * 通用撞库服务
 * bizflow新流程
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/5
 */
public interface IAccessHandlerService {

    /**
     * 执行撞库
     *
     * @param accessExtendRequest
     * @return
     */
    DefaultResponseBody handle(AccessExtendRequest accessExtendRequest);
}
