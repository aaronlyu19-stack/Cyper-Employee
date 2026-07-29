package cn.caijiajia.channelcore.service.common.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;

/**
 * 出让结清服务
 * @author wuxiaoxing
 * @date 2022/11/6 17:07
 */
public interface ISoldPayOffNotifyService {
    /**
     * 渠道
     * @return String 返回渠道信息，即RouteName_Code常量的值
     */
    String getChannel();

    /**
     * 出让结清通知
     *
     * @param orderInfoResp 订单信息响应对象，包含订单的详细信息
     * @param lendOrder 借款订单对象，表示借款相关的订单信息
     */
    void soldPayOffNotify(OrderInfoResp orderInfoResp, LendOrder lendOrder);

}
