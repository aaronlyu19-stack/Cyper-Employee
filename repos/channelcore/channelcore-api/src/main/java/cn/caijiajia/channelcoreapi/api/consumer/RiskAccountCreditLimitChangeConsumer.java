package cn.caijiajia.channelcoreapi.api.consumer;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCreditLimitChangeBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCreditLimitChangeBO.RiskAccountCreditLimitChangeDetailBO;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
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
 * 调额消息消费
 *
 * @author wangtaotao
 * @date 2025-02-28 11:20
 */
@Slf4j
@Component
public class RiskAccountCreditLimitChangeConsumer {

    /**
     * 调额来源
     */
    private static final String ADJUST_SOURCE = "ADJUST_LIMIT";

    @Autowired
    private UserService userService;
    @Autowired
    private CreditQueryService creditQueryService;
    @Autowired
    private RiskAccountOperationService riskAccountOperationService;

    /**
     * 处理消息
     *
     * @param riskAccountCreditLimitChangeBO 消息
     */
    public void receive(@Payload RiskAccountCreditLimitChangeBO riskAccountCreditLimitChangeBO) {
        try {
            final String source = riskAccountCreditLimitChangeBO.getSource();
            if (!ADJUST_SOURCE.equals(source)) {
                return;
            }
            final List<RiskAccountCreditLimitChangeDetailBO> riskAccountCreditLimitChangeDetailBOList = riskAccountCreditLimitChangeBO.getRiskAccountCreditLimitChangeDetailBOS();
            if (CollectionUtils.isEmpty(riskAccountCreditLimitChangeDetailBOList)) {
                return;
            }
            final List<RiskAccountCreditLimitChangeDetailBO> changesDomList = riskAccountCreditLimitChangeDetailBOList.stream()
                    // 调额或额度有效期变更场景
                    .filter(riskAccountCreditLimitChangeDetailBO -> riskAccountCreditLimitChangeDetailBO.getAdjustLimit() != 0
                            || riskAccountCreditLimitChangeDetailBO.getExpiredDate() != null)
                    // 产品要求可以额度大于0时才通知渠道
                    .filter(riskAccountCreditLimitChangeDetailBO -> riskAccountCreditLimitChangeDetailBO.getAvailableLimit() > 0)
                    // 渠道业务类型为api业务
                    .filter(riskAccountCreditLimitChangeDetailBO -> ApiBusinessTypeEnum.isApiAsset(riskAccountCreditLimitChangeDetailBO.getBusinessType()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(changesDomList)) {
                log.warn("非api业务调额,忽略");
                return;
            }

            final String uid = riskAccountCreditLimitChangeBO.getUid();
            if (StringUtils.isBlank(uid)) {
                return;
            }

            final List<UserMapping> userMappingList = userService.getListByUid(uid);
            if (CollectionUtils.isEmpty(userMappingList)) {
                log.warn("非api渠道用户,忽略");
                return;
            }
            final List<String> channelList = userMappingList.stream().map(UserMapping::getChannel).distinct().collect(Collectors.toList());
            for (RiskAccountCreditLimitChangeDetailBO changesDom : changesDomList) {
                if (userService.isClosed(uid, changesDom.getChannel())) {
                    log.warn("用户不存在或已注销,忽略");
                    continue;
                }
                final String businessType = changesDom.getBusinessType();
                // 重资产过滤渠道
                if (businessType.startsWith(ApiBusinessTypeEnum.API_ASSET.name())) {
                    channelList.stream()
                            .filter(businessType::contains)
                            .findFirst()
                            .ifPresent(changesDom::setChannel);
                }
                // 轻资产过滤渠道
                if (businessType.startsWith(ApiBusinessTypeEnum.API_LIGHT.name())) {
                    final List<CreditApplyRecord> creditApplyRecordList = creditQueryService.findAcceptListByUid(uid);
                    if (CollectionUtils.isEmpty(creditApplyRecordList)) {
                        log.warn("未找到对应的进件,忽略");
                        return;
                    }
                    creditApplyRecordList.stream()
                            .filter(creditApplyRecord -> StringUtils.isNotBlank(creditApplyRecord.getAssetBank()))
                            .filter(creditApplyRecord -> businessType.contains(creditApplyRecord.getAssetBank()))
                            .findFirst()
                            .ifPresent(creditApplyRecord -> {
                                changesDom.setChannel(creditApplyRecord.getChannel());
                                changesDom.setCuid(creditApplyRecord.getCuid());
                                changesDom.setChannelCreditSerial(creditApplyRecord.getRequestSerial());
                            });
                }
            }

            final List<RiskAccountCreditLimitChangeDetailBO> apiChangesDomList = changesDomList.stream().filter(changesDom -> StringUtils.isNotBlank(changesDom.getChannel())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(apiChangesDomList)) {
                log.warn("未找到对应的渠道,忽略");
                return;
            }
            // 调额通知
            riskAccountOperationService.creditLimitChange(apiChangesDomList);
        } catch (Exception e) {
            log.error("处理调额调价消息时发生异常", e);
        }
    }

}
