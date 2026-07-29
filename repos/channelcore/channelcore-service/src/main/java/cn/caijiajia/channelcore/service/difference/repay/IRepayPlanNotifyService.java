package cn.caijiajia.channelcore.service.difference.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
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
public interface IRepayPlanNotifyService extends BaseRestFulService {

    /**
     * 还款计划回调
     *
     * @return
     */
    @Override
    default String serviceId() {
        return RestFulServices.REPAY_PLAN_NOTIFY.getServiceId();
    }

    /**
     * 还款计划回调
     *
     * @param lendOrder
     */
    void notify(LendOrder lendOrder, OrderInfoResp orderInfoResp);
}
