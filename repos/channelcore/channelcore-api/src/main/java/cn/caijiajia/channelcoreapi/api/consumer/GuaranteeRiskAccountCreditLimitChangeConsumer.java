package cn.caijiajia.channelcoreapi.api.consumer;

import cn.caijiajia.channelcoreapi.api.controller.zhx.ZhxApiService;
import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.mq.riskaccount.GuaranteeCreditLimitAdjustmentMsg;
import cn.caijiajia.channelcoreapi.domain.mq.riskaccount.GuaranteeCreditLimitAdjustmentMsg.CreditLimitChangesDom;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 中禾信融担调额消息消费
 *
 * @author wangtaotao
 * @date 2025-02-28 11:20
 */
@Slf4j
@Component
public class GuaranteeRiskAccountCreditLimitChangeConsumer {

    /**
     * 中禾信担保
     */
    private static final String ZHX_API_CREDIT_GUARANTEE = "ZHX_API_CREDIT_GUARANTEE";

    @Autowired
    private UserService userService;
    @Autowired
    private ZhxApiService zhxApiService;

    /**
     * 处理消息
     *
     * @param guaranteeCreditLimitAdjustmentMsg 消息
     */
    public void receive(@Payload GuaranteeCreditLimitAdjustmentMsg guaranteeCreditLimitAdjustmentMsg) {
        try {
            if (!GuaranteeCreditLimitAdjustmentMsg.AdjustType.LIMIT_CHANGE.name().equals(guaranteeCreditLimitAdjustmentMsg.getAdjustType())) {
                log.warn("非调额类型,忽略");
                return;
            }
            final List<CreditLimitChangesDom> creditLimitChangesDomList = guaranteeCreditLimitAdjustmentMsg.getCreditLimitChangesDoms();
            if (CollectionUtils.isEmpty(creditLimitChangesDomList)) {
                log.warn("无调额信息,忽略");
                return;
            }
            final List<CreditLimitChangesDom> changesDomList = creditLimitChangesDomList.stream()
                    // 调额变更场景
                    .filter(it -> it.getAdjustCreditLimit() != 0)
                    // 渠道业务类型为融担业务
                    .filter(it -> it.getBusinessType().startsWith(ZHX_API_CREDIT_GUARANTEE))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(changesDomList)) {
                log.warn("非api业务调额,忽略");
                return;
            }

            final String uid = guaranteeCreditLimitAdjustmentMsg.getUid();
            if (StringUtils.isBlank(uid)) {
                log.warn("用户不存在,忽略");
                return;
            }

            final List<UserMapping> userMappingList = userService.getListByUid(uid);
            if (CollectionUtils.isEmpty(userMappingList)) {
                log.warn("非api渠道用户,忽略");
                return;
            }
            final List<String> channelList = userMappingList.stream().map(UserMapping::getChannel).distinct().collect(Collectors.toList());
            for (CreditLimitChangesDom changesDom : changesDomList) {
                final String businessType = changesDom.getNodeCode();
                // 中禾信融担过滤渠道
                channelList.stream()
                        .filter(businessType::contains)
                        .findFirst()
                        .ifPresent(changesDom::setChannel);
            }

            final List<AccountAdjustBO> accountAdjustList = changesDomList.stream()
                    .filter(changesDom -> StringUtils.isNotBlank(changesDom.getChannel()) && !userService.isClosed(uid, changesDom.getChannel()))
                    .map(changesDom -> RiskAccountMapping.INSTANCE.convertAccountAdjustBO(changesDom, guaranteeCreditLimitAdjustmentMsg))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(accountAdjustList)) {
                log.warn("未找到对应的渠道,忽略");
                return;
            }
            // 调额通知
            zhxApiService.accountAdjustApply(accountAdjustList);
        } catch (Exception e) {
            log.error("处理调额消息时发生异常", e);
        }
    }

}
