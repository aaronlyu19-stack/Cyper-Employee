package cn.caijiajia.channelcore.service.difference.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;

/**
 * <pre>
 * 还款计划
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/10
 */
public interface ILendOrderService extends BaseRestFulService {

    /**
     * 还款计划回调
     *
     * @return
     */
    @Override
    default String serviceId() {
        return RestFulServices.LEND_ORDER_NOTIFY.getServiceId();
    }

    /**
     * 还款计划回调
     *
     * @param lendOrder
     */
    void notifyExceed(LendOrder lendOrder);

    /**
     * 还款计划回调
     *
     * @param lendOrder
     */
    void notifyPayOff(LendOrder lendOrder);
}
