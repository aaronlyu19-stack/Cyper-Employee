package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.ChannelRouterConfig;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 使用默认配置
 * 1.使用兜底列表检查
 * 2.设置兜底渠道列表
 * 3.流程参数：可用渠道列表大小（channelListSize）
 * @date 2021-09-01 10:39
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400111)
public class UserPayBizFlow400111ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {

        PayRouterResultBo payRouterResult = userPayApplyContext.getPayRouterResultFullParam();

        // 1.是否可使用兜底渠道列表校验
        if (!Objects.isNull(payRouterResult)
                && !CollectionUtils.isEmpty(payRouterResult.getAvailableChannelList())) {
            // 不需要使用兜底配置
            return createSuccessProcessResult();
        }

        // 2.设置兜底渠道列表
        payRouterResult.setAvailableChannelList(defaultPayChannelList(userPayApplyContext));

        return createSuccessProcessResult();
    }

    @Override
    public void refreshFacts(UserPayApplyContext userPayApplyContext, ProcessContext<UserPayContext> processContext) {
        // 3.设置可用渠道数量参数 channelListSize
        addFactChannelListSize(userPayApplyContext, processContext.getFacts());
    }

    /**
     * 设置流程参数 channelListSize：可用渠道数量
     *
     * @param userPayApplyContext
     * @param factMap
     */
    private void addFactChannelListSize(UserPayApplyContext userPayApplyContext, Map<String, Object> factMap) {

        PayRouterResultBo payRouterResult = userPayApplyContext.getPayRouterResultFullParam();
        if (Objects.isNull(payRouterResult)
                || CollectionUtils.isEmpty(payRouterResult.getAvailableChannelList())) {
            factMap.put(BizFlowFactConstants.CHANNEL_LIST_SIZE, 0);
        }

        factMap.put(BizFlowFactConstants.CHANNEL_LIST_SIZE, payRouterResult.getAvailableChannelList().size());
    }

    /**
     * 使用兜底渠道列表
     *
     * @param userPayApplyContext
     * @return
     */
    private List<ThirdPartyChannel> defaultPayChannelList(UserPayApplyContext userPayApplyContext) {
        TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
        // 渠道列表
        List<ThirdPartyChannel> channelList = new ArrayList<>();
        if (!Objects.isNull(transInfoBo.getDesignatedChannelEnum())) {
            // 上游指定使用哪个渠道
            channelList.add(transInfoBo.getDesignatedChannelEnum());
            return channelList;
        }

        ChannelRouterConfig.DefaultConfig defaultConfig = paymentConfigs.getChannelRouterConfig().getPay();
        BankCardInfoBo bankCardInfoBo = userPayApplyContext.getBankCardInfo();
        String channelStr = defaultConfig.getSpecials().getOrDefault(bankCardInfoBo.getBankNameFullParam(), defaultConfig.getDefaultChannels());

        // 判断返回的渠道代码是否合法，不合法的移除
        String[] channelArrays = channelStr.split(",");
        for (String channel : channelArrays) {
            try {
                channelList.add(ThirdPartyChannel.valueOf(channel));
            } catch (Exception e) {
                log.warn("存在非法的渠道代码 -> 支付：{}", channel, e);
            }
        }

        return channelList;
    }
}
