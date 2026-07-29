package cn.caijiajia.channelcore.service.difference.lend;

import cn.caijiajia.channelcore.entity.mqdto.BlockCodeRabbitMqRequest;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;

/**
 * @author wuxiaoxing
 * @date 2023/2/6 15:56
 */
public interface IBlockCodeService extends BaseRestFulService {
    @Override
    default String serviceId() {
        return RestFulServices.BLOCK_CODE.getServiceId();
    }

    void blockCodeNotify(BlockCodeRabbitMqRequest request);
}
