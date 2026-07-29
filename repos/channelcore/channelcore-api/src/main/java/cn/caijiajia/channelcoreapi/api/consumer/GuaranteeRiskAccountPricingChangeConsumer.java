package cn.caijiajia.channelcoreapi.api.consumer;

import cn.caijiajia.channelcoreapi.api.controller.zhx.ZhxApiService;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.mq.riskaccount.GuaranteePriceAdjustmentMsg;
import cn.caijiajia.channelcoreapi.domain.mq.riskaccount.GuaranteePriceAdjustmentMsg.PriceChangeInfo;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 中禾信融担调价消息消费
 *
 * @author wangtaotao
 * @date 2025-02-28 11:20
 */
@Slf4j
@Component
public class GuaranteeRiskAccountPricingChangeConsumer {

    @Autowired
    private UserService userService;
    @Autowired
    private ZhxApiService zhxApiService;
    @Autowired
    private ChannelConfigService channelConfigService;

    /**
     * 处理消息
     *
     * @param guaranteePriceAdjustmentMsg 消息
     */
    public void receive(@Payload GuaranteePriceAdjustmentMsg guaranteePriceAdjustmentMsg) {
        try {
            if (!GuaranteePriceAdjustmentMsg.EventType.ADJUST_PRICING.name().equals(guaranteePriceAdjustmentMsg.getEventType())) {
                log.warn("非调价消息,忽略");
                return;
            }

            final List<PriceChangeInfo> adjustPriceList = guaranteePriceAdjustmentMsg.getPriceChangeInfoList();
            if (CollectionUtils.isEmpty(adjustPriceList)) {
                log.warn("调额列表为空,忽略");
                return;
            }

            List<AccountAdjustBO> accountAdjustList = Lists.newArrayList();
            for (PriceChangeInfo priceChangeInfo : adjustPriceList) {
                // 用户判断
                final String uid = priceChangeInfo.getUid();
                if (StringUtils.isBlank(uid)) {
                    log.warn("用户为空,忽略");
                    continue;
                }

                final UserBO userInfo = userService.getUserInfoUidAndChannel(uid, priceChangeInfo.getChannel());
                if (userInfo == null || userService.isUserUnavailable(userInfo)) {
                    log.warn("用户不存在或已注销,忽略");
                    continue;
                }

                final List<UserMapping> userMappingList = userService.getListByUid(uid);
                if (CollectionUtils.isEmpty(userMappingList)) {
                    log.warn("非api渠道用户,忽略");
                    continue;
                }

                // 过滤渠道
                final List<String> channelList = userMappingList.stream().map(UserMapping::getChannel).distinct().collect(Collectors.toList());
                if (!channelList.contains(priceChangeInfo.getChannel())) {
                    log.warn("非api渠道,忽略");
                    continue;
                }

                // 处理分期定价, 先按渠道支持期数过滤，取最高的定价
                final LendConfig lendConfig = channelConfigService.getLendConfig(priceChangeInfo.getChannel());
                final GuaranteePriceAdjustmentMsg.PriceChangeDetail priceChangeDetail = priceChangeInfo.getPriceChangeDetailList().stream()
                        .filter(stageDetail -> lendConfig.getLendStageList().contains(stageDetail.getStageNo()))
                        .max(Comparator.comparing(GuaranteePriceAdjustmentMsg.PriceChangeDetail::getFeeValue))
                        .orElse(null);
                if (priceChangeDetail == null) {
                    log.warn("{}:{}-未找到对应的渠道支持的期数,忽略", priceChangeInfo.getChannel(), priceChangeInfo.getBatchNo());
                    continue;
                }

                final AccountAdjustBO accountAdjustBO = RiskAccountMapping.INSTANCE.convertAccountAdjustBO(priceChangeInfo, priceChangeDetail);
                accountAdjustList.add(accountAdjustBO);
            }
            // 调价通知
            if (CollectionUtils.isEmpty(accountAdjustList)) {
                log.warn("无调价信息,忽略");
                return;
            }
            zhxApiService.accountAdjustApply(accountAdjustList);

        } catch (Exception e) {
            log.error("处理调价消息时发生异常", e);
        }
    }

}
