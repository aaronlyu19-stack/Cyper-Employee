package cn.caijiajia.channelcoreapi.api.consumer;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountExpireChangeBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAdjustBO;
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

/**
 * 风险调额调价消息消费
 *
 * @author wangtaotao
 * @date 2025-02-28 11:20
 */
@Slf4j
@Component
public class RiskAdjustConsumer {

    /**
     * 调整状态-成功
     */
    private static final String ADJUST_SUCCESS = "SUCCESS";
    /**
     * 额度有效期调整后缀
     */
    private static final String EXP_ADJ_SUFFIX = "_exp_adj";

    @Autowired
    private UserService userService;
    @Autowired
    private RiskAccountOperationService riskAccountOperationService;

    /**
     * 处理消息
     *
     * @param riskAdjustBO 额度过期变更消息
     */
    public void receive(@Payload RiskAdjustBO riskAdjustBO) {
        try {
            final String status = riskAdjustBO.getStatus();
            if (!ADJUST_SUCCESS.equals(status)) {
                log.warn("非成功状态,忽略");
                return;
            }

            final String uid = riskAdjustBO.getUid();
            final String businessType = riskAdjustBO.getBusinessType();
            if (StringUtils.isAnyBlank(uid, businessType)) {
                return;
            }
            if (!businessType.startsWith(ApiBusinessTypeEnum.API_ASSET.name()) && !businessType.startsWith(ApiBusinessTypeEnum.API_LIGHT.name())) {
                log.warn("非api业务管制码,忽略");
                return;
            }

            final List<UserMapping> userMappingList = userService.getListByUid(uid);
            if (CollectionUtils.isEmpty(userMappingList)) {
                log.warn("非api渠道用户,忽略");
                return;
            }

            // 只处理调价消息,调额结果已通过额度账户接口通知
            final List<RiskAdjustBO.AdjustPrice> adjustPriceList = riskAdjustBO.getAdjustPriceList();
            if (CollectionUtils.isEmpty(adjustPriceList)) {
                log.warn("无调价消息,忽略");
                return;
            }

            for (RiskAdjustBO.AdjustPrice adjustPrice : adjustPriceList) {
                adjustPrice.setUid(uid);
                adjustPrice.setBizSerial(riskAdjustBO.getBizSerialNo());
                adjustPrice.setBusinessType(businessType);
            }

            // 调额通知
            riskAccountOperationService.pricingChange(adjustPriceList);
        } catch (Exception e) {
            log.error("处理授信结果消息时发生异常", e);
        }
    }

}
