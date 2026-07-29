package cn.caijiajia.channelcore.openapi.service.ksjq.quota;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.service.ksqb.quota.KsqbCloseAccountNotifyServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 快手借钱账户注销回调服务
 * </pre>
 */
@Service
public class KsjqCloseAccountNotifyServiceImpl extends KsqbCloseAccountNotifyServiceImpl {

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }

}
