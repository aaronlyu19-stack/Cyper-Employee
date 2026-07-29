package cn.caijiajia.channelcore.openapi.service.ksqb;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayPlanHandlerService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.channelcore.config.constants.RouteKey.REPAY_PLAN_NOTIFY;

/**
 * 还款计划
 * @author wuxiaoxing
 * @date 2024/5/13 20:11
 */
@Service
public class KsqbRepayPlanService {

    @Autowired
    private ConfigNotifyService configNotifyService;
    @Autowired
    private RepayPlanHandlerService repayPlanHandlerService;
    /**
     * 通知还款计划
     *
     * @param lendOrder 贷款订单信息，包含订单序列号和用户ID等关键信息
     * @param channelConfig 渠道配置信息，含有还款配置和渠道基础配置等
     * 该方法主要用于处理还款计划的通知，通过调用还款计划处理器服务获取还款计划响应，
     * 然后根据渠道配置，通过配置通知服务向相关渠道发送还款计划通知。
     */
    public void repayPlanNotify(LendOrder lendOrder, ChannelConfig channelConfig) {
        // 处理还款计划请求并获取还款计划响应
        RepayPlanResponse repayPlanResponse = repayPlanHandlerService.handle(RepayPlanRequest.builder()
                .thirdOrderNo(lendOrder.getSerial())
                .userId(lendOrder.getCuid())
                .build());
        // 从渠道配置中获取还款通知配置和出金别名
        String repayPlanNotify = channelConfig.getRepayConfig().getRepayPlanNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        // 向指定渠道发送还款计划通知
        configNotifyService.egressPost(lendOrder.getChannel(), egressAlias, REPAY_PLAN_NOTIFY, repayPlanNotify,
                JSON.toJSONString(repayPlanResponse), Maps.newHashMap(), null, true);
    }
}
