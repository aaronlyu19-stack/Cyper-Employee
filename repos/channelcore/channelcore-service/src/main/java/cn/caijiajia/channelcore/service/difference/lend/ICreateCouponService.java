package cn.caijiajia.channelcore.service.difference.lend;

import cn.caijiajia.channelcore.entity.mqdto.CreateCouponRabbitMqRequest;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;


/**
 * <pre>
 * API渠道发放优惠券回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/22
 */
public interface ICreateCouponService extends BaseRestFulService {

    @Override
    default String serviceId() {
        return RestFulServices.CREATE_COUPON.getServiceId();
    }

    /**
     * API渠道发放优惠券回调通知
     *
     * @param request
     */
    void createCouponNotify(CreateCouponRabbitMqRequest request);
}
