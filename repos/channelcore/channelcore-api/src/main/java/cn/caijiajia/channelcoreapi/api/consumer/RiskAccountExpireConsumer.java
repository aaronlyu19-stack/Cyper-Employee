package cn.caijiajia.channelcoreapi.api.consumer;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountExpireChangeBO;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * 额度过期消息消费
 *
 * @author wangtaotao
 * @date 2025-02-28 11:20
 */
@Slf4j
@Component
public class RiskAccountExpireConsumer {

    /**
     * 额度状态-失效
     */
    private static final String ACCOUNT_STATUS_INACTIVE = "INACTIVE";

    @Autowired
    private UserService userService;
    @Autowired
    private RiskAccountOperationService riskAccountOperationService;

    /**
     * 处理消息
     *
     * @param riskAccountExpireChangeBO 额度过期变更消息
     */
    public void receive(@Payload RiskAccountExpireChangeBO riskAccountExpireChangeBO) {
        try {
            final String activatedStatus = riskAccountExpireChangeBO.getActivatedStatus();
            if (!ACCOUNT_STATUS_INACTIVE.equals(activatedStatus)) {
                log.warn("非失效状态,忽略");
                return;
            }

            final String uid = riskAccountExpireChangeBO.getUid();
            final String businessType = riskAccountExpireChangeBO.getBusinessType();
            final String channel = riskAccountExpireChangeBO.getChannel();
            if (StringUtils.isAnyBlank(uid, businessType, channel)) {
                return;
            }
            if (!businessType.startsWith(ApiBusinessTypeEnum.API_ASSET.name()) && !businessType.startsWith(ApiBusinessTypeEnum.API_LIGHT.name())) {
                log.warn("非api业务管制码,忽略");
                return;
            }

            final UserMapping userMapping = userService.getUserMapping(channel, uid);
            if (userMapping == null) {
                log.warn("非api渠道用户,忽略");
                return;
            }

            // 调额通知
            riskAccountOperationService.accountExpireChange(riskAccountExpireChangeBO);
        } catch (Exception e) {
            log.error("处理额度过期消息时发生异常", e);
        }
    }

}
