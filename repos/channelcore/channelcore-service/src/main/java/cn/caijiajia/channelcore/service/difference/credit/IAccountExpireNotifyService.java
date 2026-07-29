package cn.caijiajia.channelcore.service.difference.credit;

import cn.caijiajia.channelcore.entity.mqdto.AccountExpireRabbitMqRequest;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;

/**
 * <pre>
 * 重资产账户有效期过期回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/25
 */
public interface IAccountExpireNotifyService extends BaseRestFulService {

    /**
     * 重资产账户有效期过期回调
     *
     * @return
     */
    @Override
    default String serviceId() {
        return RestFulServices.ACCOUNT_EXPIRE.getServiceId();
    }

    /**
     * 重资产账户有效期过期回调
     *
     * @param request
     */
    void notify(AccountExpireRabbitMqRequest request);
}
