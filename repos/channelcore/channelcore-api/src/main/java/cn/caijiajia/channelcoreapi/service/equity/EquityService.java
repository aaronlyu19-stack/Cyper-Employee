package cn.caijiajia.channelcoreapi.service.equity;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.equity.EquitGrayRatioEnum;
import cn.caijiajia.channelcoreapi.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractListQueryBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityOrderInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquitySubItem;
import cn.caijiajia.channelcoreapi.domain.equity.EquityUserUrlInfoBO;
import cn.caijiajia.channelcoreapi.domain.lend.RightInfoChangeMessage;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.vip.IVipShipDelegator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Random;

/**
 * 权益相关
 *
 * @author liuchenglong
 * @date 2025-02-18 17:34
 */
@Slf4j
@Service("apiEquityService")
public class EquityService {

    @Autowired
    private DelegatorFactory delegatorFactory;
    /**
     * 获取权益信息
     *
     * @param channel             channel
     * @param uid                 uid
     * @param channelSupportEquityLend
     * @param lendConfig
     * @return
     */
    public  Indicator canUseEquityLend(String channel, String uid, Indicator channelSupportEquityLend, LendConfig lendConfig) {

        Indicator judgeEquityPermitByGrayConfig = judgeEquityPermitByGrayConfig(channelSupportEquityLend, lendConfig, uid);
        if (!Indicator.isTrue(judgeEquityPermitByGrayConfig)) {
            return Indicator.N;
        }
        // TODO 判断N天内是否有权益放款失败

        return Indicator.Y;
    }

    /**
     * 判断灰度
     *
     * @param channelSupportEquityLend 外部权益开关
     * @param lendConfig               渠道配置
     * @param uid                 uid
     * @return 权益开关
     */
    public Indicator judgeEquityPermitByGrayConfig(Indicator channelSupportEquityLend, LendConfig lendConfig, String uid) {
        if (Indicator.isTrue(channelSupportEquityLend) && lendConfig != null) {
            EquitGrayRatioEnum equityGrayType = lendConfig.getEquityGrayType();
            if (equityGrayType == null || equityGrayType == EquitGrayRatioEnum.RATIO) {
                Indicator equityGrayRatioIndicator = getIndicatorByEquityGrayRatio(lendConfig);
                if (equityGrayRatioIndicator == Indicator.Y) {
                    return Indicator.Y;
                }
            } else if (equityGrayType == EquitGrayRatioEnum.UID) {
                //  通过权益UID判断
                Indicator equityGrayRatioIndicator = getIndicatorByEquityGrayUid(lendConfig, uid);
                if (equityGrayRatioIndicator == Indicator.Y) {
                    return Indicator.Y;
                }
            }
        }
        return Indicator.N;
    }

    private static Indicator getIndicatorByEquityGrayRatio(LendConfig lendConfig) {
        BigDecimal equityGrayRatio = lendConfig.getEquityGrayRatio();
        if (equityGrayRatio == null || equityGrayRatio.compareTo(BigDecimal.ZERO) <= 0) {
            return Indicator.N;
        }
        // Generate random number between 0.00-99.99 with 2 decimal places
        BigDecimal randomValue = BigDecimal.valueOf(new Random().nextDouble() * 100)
                .setScale(2, RoundingMode.HALF_UP);

        // Compare with gray ratio (assuming equityGrayRatio is between 0.00-100.00)
        if (randomValue.compareTo(equityGrayRatio) <= 0) {
            return Indicator.Y;
        }
        return Indicator.N;
    }

    private static Indicator getIndicatorByEquityGrayUid(LendConfig lendConfig, String uid) {
        List<String> equityGrayUidList = lendConfig.getEquityGrayUidList();
        if (equityGrayUidList == null || equityGrayUidList.isEmpty() || StringUtils.isBlank(uid)) {
            return Indicator.N;
        }
        if (equityGrayUidList.stream().anyMatch(uid::startsWith)) {
            return Indicator.Y;
        }
        return Indicator.N;
    }


    /**
     * 获取权益订单信息
     * @param equityOrderNo 权益订单号
     * @return 权益订单信息
     */
    public EquityOrderInfoBO getEquityOrderInfo(String equityOrderNo) {
        final IVipShipDelegator vipShipDelegator = delegatorFactory.getDelegator(IVipShipDelegator.class);
        EquityOrderInfoBO equityOrderInfo = vipShipDelegator.getEquityOrderInfo(equityOrderNo);
        if (equityOrderInfo != null && equityOrderInfo.getEquityInfo() != null) {
            EquityInfoBO equityInfo = equityOrderInfo.getEquityInfo();
            List<EquitySubItem> equitySubItemList = equityInfo.getEquitySubItemList();
            EquitySubItem channelEquitySubItem = getChannelEquitySubItem(equitySubItemList);
            equityInfo.setChannelEquitySubItem(channelEquitySubItem);
        }
        return equityOrderInfo;
    }

    /**
     * 获取权益信息
     * @param channel  渠道名
     * @param uid 用户id
     * @param amount 金额
     * @return 权益信息
     */
    public EquityInfoBO getEquityInfoBO(String channel, String uid, Integer amount) {
        final IVipShipDelegator vipShipDelegator = delegatorFactory.getDelegator(IVipShipDelegator.class);
        EquityInfoBO equityInfoBO = vipShipDelegator.getEquityInfo(channel, uid, amount);
        if (equityInfoBO != null) {
            List<EquitySubItem> equitySubItemList = equityInfoBO.getEquitySubItemList();
            EquitySubItem channelEquitySubItem = getChannelEquitySubItem(equitySubItemList);
            equityInfoBO.setChannelEquitySubItem(channelEquitySubItem);
        }
        return equityInfoBO;
    }

    private EquitySubItem getChannelEquitySubItem(List<EquitySubItem> equitySubItemList) {
        if (equitySubItemList == null || equitySubItemList.isEmpty()) {
            return null;
        }
        return equitySubItemList.stream().filter(EquitySubItem::isExternalEquity).findFirst().orElse(null);
    }

    public void handleRightInfoChangeNotify(RightInfoChangeMessage rightInfoChangeMessage) {

    }

    /**
     * 获取权益合同列表
     * @param contractListQueryBO 获取权益合同列表参数
     * @return 权益合同列表
     */
    public List<ContractInfoBO> getEquityContractList(ContractListQueryBO contractListQueryBO) {
        final IVipShipDelegator vipShipDelegator = delegatorFactory.getDelegator(IVipShipDelegator.class);
        return vipShipDelegator.getEquityContractList(contractListQueryBO.getChannel(), contractListQueryBO.getAmount(), contractListQueryBO.getUid());
    }

    /**
     * 获取行权url
     * @param equityUserUrlInfoBO 获取行权url
     * @return 行权url
     */
    public void enhanceEquityUseUrl(EquityUserUrlInfoBO equityUserUrlInfoBO) {
        final IVipShipDelegator vipShipDelegator = delegatorFactory.getDelegator(IVipShipDelegator.class);
        String equityUseUrl = vipShipDelegator.getEquityUseUrl(equityUserUrlInfoBO);
        equityUserUrlInfoBO.setEquityUserUrl(equityUseUrl);
    }
}
