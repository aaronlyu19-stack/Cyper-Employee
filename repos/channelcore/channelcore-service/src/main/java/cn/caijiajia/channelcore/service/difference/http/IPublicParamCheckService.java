package cn.caijiajia.channelcore.service.difference.http;

import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;

/**
 * <pre>
 * 公参校验
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/3
 */
public interface IPublicParamCheckService extends BaseRestFulService {

    /**
     * 公参校验
     *
     * @return
     */
    @Override
    default String serviceId() {
        return RestFulServices.PUBLIC_PARAM_CHECK.getServiceId();
    }

    /**
     * 公参校验
     *
     * @param requestBody
     */
    void checkPublicParam(String requestBody);
}
