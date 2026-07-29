package cn.caijiajia.channelcore.service.common.degradation;

import cn.caijiajia.channelcore.service.bo.degradation.ApiDegradationRequest;

/**
 * <pre>
 * api服务下线相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/13
 */
public interface IApiDegradationService {

    void checkDegradation(ApiDegradationRequest request);
}
