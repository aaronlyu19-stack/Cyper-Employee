package cn.caijiajia.channelcore.service.common.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;

/**
 * 还款结果通知
 * @author wuxiaoxing
 * @date 2022/11/6 17:07
 */
public interface IRepayResultNotifyService {
    String getCreditChannel();

    /**
     * 处理还款结果通知
     * 当还款订单处理完成后，此方法用于构建详细的还款信息并通知借贷平台
     *
     * @param repayOrder 还款订单信息，包含还款结果和详细信息
     * @param lendOrder 借贷订单信息，与还款订单关联
     * @param orderInfoResp 订单信息响应，可能包含额外的订单详情
     */
    void repayResultNotify(RepayOrder repayOrder, LendOrder lendOrder, OrderInfoResp orderInfoResp);

}
