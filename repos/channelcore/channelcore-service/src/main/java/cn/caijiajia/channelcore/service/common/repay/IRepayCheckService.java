package cn.caijiajia.channelcore.service.common.repay;

import cn.caijiajia.channelcore.service.Repay;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.repayfront.common.resp.RepaymentCheckResp;

import java.util.List;

/**
 * 还款校验相关服务
 *
 * @author wangtaotao
 */
public interface IRepayCheckService extends Repay {

    /**
     * 还款校验(线上)
     *
     * @param channel       渠道
     * @param orderNo       订单号
     * @param stages        期数
     * @param orderInfoResp 订单信息
     * @return
     */
    void repayCheck(String channel, String orderNo, List<Integer> stages, OrderInfoResp orderInfoResp);

    /**
     * 执行还款检查
     *
     * @param channel 渠道号，表示不同的还款渠道
     * @param orderNo 订单号，用于标识特定的订单
     * @param stages 需要还款的期数列表
     * @param orderInfoResp 订单信息响应对象，包含订单的详细信息
     * @return 返回还款检查响应对象，包含还款检查的结果
     */
    RepaymentCheckResp doRepayCheck(String channel, String orderNo, List<Integer> stages, OrderInfoResp orderInfoResp);

}

