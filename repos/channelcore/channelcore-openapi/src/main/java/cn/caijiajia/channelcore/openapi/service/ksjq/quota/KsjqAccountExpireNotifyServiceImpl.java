package cn.caijiajia.channelcore.openapi.service.ksjq.quota;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.service.ksqb.quota.KsqbAccountExpireNotifyServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 快手借钱账户过期回调服务
 * </pre>
 */
@Service
public class KsjqAccountExpireNotifyServiceImpl extends KsqbAccountExpireNotifyServiceImpl {

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }

}
