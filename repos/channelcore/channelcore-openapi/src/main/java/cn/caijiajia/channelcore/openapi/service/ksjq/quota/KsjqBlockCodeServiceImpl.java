package cn.caijiajia.channelcore.openapi.service.ksjq.quota;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.service.ksqb.quota.KsqbBlockCodeServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 快手借钱账户管制回调服务
 * </pre>
 */
@Service
public class KsjqBlockCodeServiceImpl extends KsqbBlockCodeServiceImpl {

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }

}
