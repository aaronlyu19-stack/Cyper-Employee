package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BusinessStatusEnum;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.common.bo.ChannelInfo;
import cn.caijiajia.hbloandeal.common.bo.MainPageInfo;
import cn.caijiajia.hbloandeal.common.constant.StageOrderStatusEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.mainpage.UserLimitHandler;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountShiftService;
import cn.caijiajia.hbloandeal.vo.configs.CardTemplateConfig;
import cn.caijiajia.hbloandeal.vo.configs.MainPageChannelConfig;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.limit.common.req.ChannelLimitQueryReq;
import cn.caijiajia.limit.common.resp.ChannelLimitQueryResp;
import cn.caijiajia.limit.feignclient.LimitChannelFeignClient;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.BusinessTypeEnum;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.tradecommon.tradebase.enums.BizTypeCode;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author shehong
 * @date 2019/2/18
 */

@Slf4j
@Service
public class MainPageInfoService {

    private static final String APP_CONFIG_PREFIX = "${app_limit}";

    private static final String H5_CONFIG_PREFIX = "${h5_limit}";

    private static final String CHANNEL_CONFIG_PREFIX = "${channel}";

    private static final String H5_MICROCREDIT = "H5_MICROCREDIT";

    @Autowired
    private UserLimitHandler userLimitHandler;

    @Autowired
    private LoanFeignClientProxy loanStageOrderDelegator;

    @Autowired
    private Configs configs;

    @Autowired
    private LimitChannelFeignClient limitChannelFeignClient;

    @Autowired
    private AccountShiftService accountShiftService;

    /**
     * 获取首页信息
     *
     * @return
     */
    public MainPageInfo getMainPage() {
        String uid = ParameterThreadLocal.getUid();
        LimitDetailResp limitDetailResp = userLimitHandler.getUserLimit(uid);
        MainPageInfo.LimitInfo limitInfo = getLimitInfo(limitDetailResp);
        MainPageInfo.RepayInfo repayInfo = getRepayInfo(uid);
        List<MainPageInfo.Card> assetCards = getAssetCards(uid, limitDetailResp);
        return MainPageInfo.builder().limitInfo(limitInfo).repayInfo(repayInfo).cardList(assetCards).build();
    }

    private MainPageInfo.LimitInfo getLimitInfo(LimitDetailResp limitDetailResp) {
        Integer totalAvalibleLimit = calculateTotalLimit(limitDetailResp);
        String totalAvalibleLimitStr = TradeUtils.decimalFormatFromFen(totalAvalibleLimit);
        return MainPageInfo.LimitInfo.builder().primaryInfo("总可用额度").secondaryInfo(totalAvalibleLimitStr).build();
    }

    private Integer calculateTotalLimit(LimitDetailResp limitDetailResp) {
        if (limitDetailResp == null || MapUtils.isEmpty(limitDetailResp.getBizTypeLimitMap())) {
            return 0;
        }
        BizTypeLimit btLimit = limitDetailResp.getBizTypeLimitMap().get(BusinessTypeEnum.BALANCE_TRANSFER.name());
        BizTypeLimit cashLimit = limitDetailResp.getBizTypeLimitMap().get(BusinessTypeEnum.CASH.name());
        Integer btHeavyAvailableLimit = 0;
        Integer btLightAvailableLimit = 0;
        Integer cashHeavyAvailableLimit = 0;
        Integer cashLightAvailableLimit = 0;
        if (btLimit != null) {
            btHeavyAvailableLimit = btLimit.getHeavyLimit() == null ? 0 : Math.max(btLimit.getHeavyLimit().getAvailableLimit(), 0);
            btLightAvailableLimit = btLimit.getLightLimit() == null ? 0 : Math.max(btLimit.getLightLimit().getAvailableLimit(), 0);
        }
        if (cashLimit != null) {
            cashHeavyAvailableLimit = cashLimit.getHeavyLimit() == null ? 0 : Math.max(cashLimit.getHeavyLimit().getAvailableLimit(), 0);
            cashLightAvailableLimit = cashLimit.getLightLimit() == null ? 0 : Math.max(cashLimit.getLightLimit().getAvailableLimit(), 0);
        }
        Integer availableLimit = Math.max(btHeavyAvailableLimit, cashHeavyAvailableLimit) + btLightAvailableLimit + cashLightAvailableLimit;
        return availableLimit;
    }


    private MainPageInfo.RepayInfo getRepayInfo(String uid) {
        String buttonName = "";
        String buttonUrl = "";
        boolean exceedStatus = false;
        List<StageOrderResp> orderResps = (List<StageOrderResp>) loanStageOrderDelegator.getStageOrderByUid(uid);
        if (CollectionUtils.isNotEmpty(orderResps)) {
            buttonName = "去还款";
            buttonUrl = "huanbei://lc/repaymentList";
            for (StageOrderResp orderResp : orderResps) {
                if (StageOrderStatusEnum.EXCEED.name().equals(orderResp.getStatus())) {
                    exceedStatus = true;
                    break;
                }
            }
        }
        return MainPageInfo.RepayInfo.builder()
                .buttonName(buttonName)
                .buttonUrl(buttonUrl)
                .exceedStatus(exceedStatus)
                .build();
    }


    private List<MainPageInfo.Card> getAssetCards(String uid, LimitDetailResp limitDetailResp) {
        ArrayList<MainPageInfo.Card> cardList = Lists.newArrayList();
        List<String> bizTypeList = Arrays.asList(
                BizTypeCode.BALANCE_TRANSFER.name());
        for (String bizType : bizTypeList) {
            MainPageInfo.Card card = buildAssetCard(uid, limitDetailResp, bizType);
            if (card != null) {
                cardList.add(card);
            }
        }
        return cardList;
    }


    private MainPageInfo.Card buildAssetCard(String uid, LimitDetailResp limitDetailResp, String bizType) {
        Integer appAvalibleLimit = 0;
        Integer h5AvalibleLimit = 0;
        Boolean hasAuditAcceptedByApp = false;
        Boolean hasAuditAcceptedByH5 = false;
        BusinessStatusEnum businessStatus;
        if (limitDetailResp != null && MapUtils.isNotEmpty(limitDetailResp.getBizTypeLimitMap())) {
            BizTypeLimit bizTypeLimit = limitDetailResp.getBizTypeLimitMap().get(bizType);
            if (bizTypeLimit != null) {
                hasAuditAcceptedByApp = true;
                appAvalibleLimit = bizTypeLimit.getTotalLimit().getAvailableLimit() > 0 ? bizTypeLimit.getTotalLimit().getAvailableLimit() : 0;
            }
        }
        ChannelLimitQueryReq req = new ChannelLimitQueryReq();
        req.setUid(uid);
        req.setBusinessType(cn.caijiajia.loanutil.enums.BusinessTypeEnum.valueOf(bizType));
        req.setChannel(HbloandealCommonConstant.CHANNEL_NAME_H5_CHANNEL);
//        ChannelLimitQueryResp channelLimitResp = channelLimitRpc.queryAvailableLimit(req);
        if (configs.getLimitShiftSwitch() != null && configs.getLimitShiftSwitch() == 1) {
            List<GetLimitResp> limitRespList = accountShiftService.limitInfo(uid, Lists.newArrayList(H5_MICROCREDIT));
            if (CollectionUtils.isNotEmpty(limitRespList)) {
                hasAuditAcceptedByH5 = true;
                h5AvalibleLimit = limitRespList.get(0).getRiskAvailableAcl() > 0 ? limitRespList.get(0).getRiskAvailableAcl() : 0;
            }
        } else {
            ChannelLimitQueryResp channelLimitResp = limitChannelFeignClient.queryAvailableLimit(req);
            if (channelLimitResp != null) {
                hasAuditAcceptedByH5 = true;
                h5AvalibleLimit = channelLimitResp.getChannelAvailableLimit() > 0 ? channelLimitResp.getChannelAvailableLimit() : 0;
            }
        }

        if (hasAuditAcceptedByApp) {
            if (hasAuditAcceptedByH5) {
                businessStatus = BusinessStatusEnum.APP_ACCEPT_H5_ACCEPT;
            } else {
                businessStatus = BusinessStatusEnum.APP_ACCEPT_H5_NOT_ACCEPT;
            }
        } else {
            businessStatus = BusinessStatusEnum.APP_NOT_ACCEPT;
        }
        CardTemplateConfig cardTemplateConfig = configs.getCardTemplateConfig();
        Map<String, Map<String, CardTemplateConfig.AccountCard>> accountCardMap = cardTemplateConfig.getAccountCardMap();

        if (MapUtils.isNotEmpty(accountCardMap)) {
            if (MapUtils.isNotEmpty(accountCardMap.get(bizType))) {
                MainPageInfo.Card card = MainPageInfo.Card.builder().build();
                String appAvalibleLimitStr = TradeUtils.decimalFormatFromFen(appAvalibleLimit);
                String h5AvalibleLimitStr = TradeUtils.decimalFormatFromFen(h5AvalibleLimit);
                String channel = ParameterThreadLocal.getTrackingCampaign();
                CardTemplateConfig.AccountCard accountCard = accountCardMap.get(bizType).get(businessStatus.name());
                BeanUtils.copyProperties(accountCard, card);
                if (businessStatus == BusinessStatusEnum.APP_ACCEPT_H5_ACCEPT) {
                    card.setSecondaryInfo(accountCard.getSecondaryInfo().replace(H5_CONFIG_PREFIX, h5AvalibleLimitStr));
                    card.setContent(accountCard.getContent().replace(APP_CONFIG_PREFIX, appAvalibleLimitStr));
                } else if (businessStatus == BusinessStatusEnum.APP_ACCEPT_H5_NOT_ACCEPT) {
                    card.setSecondaryInfo(accountCard.getSecondaryInfo().replace(APP_CONFIG_PREFIX, appAvalibleLimitStr));
                    card.setButtonUrl(accountCard.getButtonUrl().replace(CHANNEL_CONFIG_PREFIX, channel));
                } else {
                    card.setButtonUrl(accountCard.getButtonUrl().replace(CHANNEL_CONFIG_PREFIX, channel));
                }
                Integer minAvailableLimit = configs.getMinAvailableLimit();
                if (minAvailableLimit != null && h5AvalibleLimit < minAvailableLimit * 100) {
                    card.setPromptBoxBool(true);
                } else {
                    card.setPromptBoxBool(false);
                }
                return card;
            }
        }
        return null;
    }

    public ChannelInfo getChannelInfo() {
        MainPageChannelConfig channelConfig = configs.getChannelConfig();
        if (channelConfig == null) {
            return null;
        }

        Map<String, MainPageChannelConfig.MainPageChannel> channelMap = channelConfig.getChannelMap();
        if (channelMap == null) {
            return null;
        }

        String channel = ParameterThreadLocal.getTrackingCampaign();
        if (channel == null) {
            return null;
        }

        MainPageChannelConfig.MainPageChannel mainPageChannel = channelMap.get(channel);
        if (mainPageChannel == null) {
            return null;
        }

        String url = mainPageChannel.getUrl();
        String imageUrl = mainPageChannel.getImageUrl();
        return ChannelInfo.builder()
                .imageUrl(imageUrl)
                .url(url)
                .build();
    }
}
