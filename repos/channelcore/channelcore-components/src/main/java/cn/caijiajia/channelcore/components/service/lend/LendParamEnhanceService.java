package cn.caijiajia.channelcore.components.service.lend;

import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.utils.Checker;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.function.BiConsumer;

/**ø
 * 借款参数加强
 */
@Service
public class LendParamEnhanceService {
    @Autowired
    @Setter
    private ConfigIntegrationService configIntegrationService;

    /**
     * 增强bank和assetId
     *
     * @param jointLoan 是否联合贷
     * @param channel   渠道
     * @param bank      资方
     * @param assetId   资金包
     * @param consumer  回调函数
     */
    public void enhanceBankAndAssetId(Indicator jointLoan, String channel,
                                      String bank,
                                      String assetId,
                                      BiConsumer<String, String> consumer) {
        // 联合贷取外部的bank和assetId
        if (Indicator.isTrue(jointLoan)) {
            Checker.checkTrueThrowSeverException(StringUtils.isNoneBlank(bank, assetId), ChannelBusinessErrorEnum.PARAM_ERROR, "bank,assetId参数不能为空");
            return;
        }

        // 获取资方映射配置
        ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(channel);
        final Map<String, ChannelConfigBo.ChannelAssetConfig> channelAssetConfigMap = channelConfigBo.getChannelAssetConfigMap();
        if (channelAssetConfigMap != null && channelAssetConfigMap.containsKey(assetId)) {
            ChannelConfigBo.ChannelAssetConfig channelAssetConfig = channelAssetConfigMap.get(assetId);
            consumer.accept(channelAssetConfig.getBank(), channelAssetConfig.getAssetId());
            return;
        }

        // 兜底渠道资方映射配置
        consumer.accept(channelConfigBo.getBank(), channelConfigBo.getAssetId());
    }
}
