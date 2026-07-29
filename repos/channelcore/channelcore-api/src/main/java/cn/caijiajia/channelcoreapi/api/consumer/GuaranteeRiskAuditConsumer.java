package cn.caijiajia.channelcoreapi.api.consumer;

import cn.caijiajia.channelcoreapi.constants.credit.RiskAccountOperationEnum;
import cn.caijiajia.channelcoreapi.domain.mq.riskbizcore.GuaranteeRiskAuditResultMsg;
import cn.caijiajia.channelcoreapi.domain.mq.riskbizcore.GuaranteeRiskAuditResultMsg.AuditResult;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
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
 * 融担风控业务审核结果通知消息消费
 *
 * @author wangtaotao
 * @date 2025-02-28 11:20
 */
@Slf4j
@Component
public class GuaranteeRiskAuditConsumer {

    @Autowired
    private UserService userService;
    @Autowired
    private RiskAccountOperationService riskAccountOperationService;

    /**
     * 处理消息
     *
     * @param riskAuditResult 消息
     */
    public void receive(@Payload GuaranteeRiskAuditResultMsg riskAuditResult) {
        try {
            if (!GuaranteeRiskAuditResultMsg.RiskType.TOB_RD_AL.name().equals(riskAuditResult.getRiskType())) {
                log.warn("非调额调价类型,忽略");
                return;
            }

            final AuditResult result = riskAuditResult.getResult();
            if (result == null) {
                log.warn("无审核结果,忽略");
                return;
            }

            final String uid = riskAuditResult.getUid();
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

            final String bizSerialNo = riskAuditResult.getBizSerialNo();
            for (String channel : channelList) {
                if (userService.isClosed(uid, channel)) {
                    log.warn("用户不存在或已注销,忽略");
                    continue;
                }
                // 批量调额
                AccountAdjustBO limitAccountAdjustBO = new AccountAdjustBO();
                limitAccountAdjustBO.setAdjustSerial(bizSerialNo);
                limitAccountAdjustBO.setOperation(RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE);
                limitAccountAdjustBO.setBizSerial(bizSerialNo);
                limitAccountAdjustBO.setAdjustStatus(result.getAdjustStatus());
                limitAccountAdjustBO.setChannel(channel);
                limitAccountAdjustBO.setUid(uid);
                riskAccountOperationService.updateRiskAccountOperationStatus(limitAccountAdjustBO);
                // 批量调价
                AccountAdjustBO pricingAccountAdjustBO = new AccountAdjustBO();
                pricingAccountAdjustBO.setAdjustSerial(bizSerialNo);
                pricingAccountAdjustBO.setOperation(RiskAccountOperationEnum.PRICING_CHANGE);
                pricingAccountAdjustBO.setBizSerial(bizSerialNo);
                pricingAccountAdjustBO.setAdjustStatus(result.getAdjustStatus());
                pricingAccountAdjustBO.setChannel(channel);
                pricingAccountAdjustBO.setUid(uid);
                riskAccountOperationService.updateRiskAccountOperationStatus(pricingAccountAdjustBO);
            }


        } catch (Exception e) {
            log.error("处理调额消息时发生异常", e);
        }
    }

}
