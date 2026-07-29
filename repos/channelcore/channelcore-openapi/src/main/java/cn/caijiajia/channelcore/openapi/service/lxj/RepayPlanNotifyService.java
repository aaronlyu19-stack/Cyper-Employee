package cn.caijiajia.channelcore.openapi.service.lxj;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendQueryV2HandlerService;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayPlanHandlerService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.config.constants.RouteKey.REPAY_PLAN_NOTIFY;

/**
 * 还款计划
 * @author wuxiaoxing
 * @date 2024/5/13 20:11
 */
@Service
public class RepayPlanNotifyService {

    @Autowired
    private ConfigNotifyService configNotifyService;
    @Autowired
    private LendQueryV2HandlerService lendQueryV2HandlerService;

    @Resource
    private ILendBasicService lendBasicService;
    /**
     * 通知还款计划
     *
     * @param orderNo 贷款订单信息，包含订单序列号和用户ID等关键信息
     * @param channelConfig 渠道配置信息，含有还款配置和渠道基础配置等
     * 该方法主要用于处理还款计划的通知，通过调用还款计划处理器服务获取还款计划响应，
     * 然后根据渠道配置，通过配置通知服务向相关渠道发送还款计划通知。
     */
    public void repayPlanNotify(String orderNo, ChannelConfig channelConfig) {
        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo,channelConfig.getChannel());
        HttpReqContextLocal.get().refreshArgument("serviceDataOrder", lendOrder);
        // 处理还款计划请求并获取还款计划响应
        // 处理并获取放款查询响应
        LendQueryResponse lendQueryResponse = lendQueryV2HandlerService.handle(LendQueryRequest.builder()
                .thirdOrderNo(lendOrder.getSerial())
                .userId(lendOrder.getCuid()).build());
        // 从渠道配置中获取还款通知配置和出金别名
        String repayPlanNotify = channelConfig.getRepayConfig().getRepayPlanNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        // 向指定渠道发送还款计划通知
        configNotifyService.egressPost(lendOrder.getChannel(), egressAlias, REPAY_PLAN_NOTIFY, repayPlanNotify,
                JSON.toJSONString(lendQueryResponse), Maps.newHashMap(), null, true);
    }
}
