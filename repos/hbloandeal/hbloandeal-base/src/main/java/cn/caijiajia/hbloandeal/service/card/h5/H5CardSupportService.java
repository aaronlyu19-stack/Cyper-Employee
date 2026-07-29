package cn.caijiajia.hbloandeal.service.card.h5;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.hbloandeal.bo.card.CardView;
import cn.caijiajia.hbloandeal.common.resp.CardBriefResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.card.query.CardV2QueryService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.request.CardInfoReq;
import cn.caijiajia.paymentengine.common.response.CardInfoResp;
import cn.caijiajia.paymentengine.common.vo.CardInfoVo;
import cn.caijiajia.paymentengine.feignclient.CardDataFeignClient;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 功能描述：
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2022/3/8 11:14 AM
 */

@Slf4j
@Service
public class H5CardSupportService {


    @Autowired
    private CardDataFeignClient cardDataFeignClient;

    @Autowired
    private CardV2QueryService cardV2QueryService;

    @Autowired
    private Configs configs;

    /**
     * 获取卡列表
     *
     * @param uid      用户ID
     * @param channel  渠道
     * @param busiType 产品类型
     * @param bank     资方名称
     * @param assetId  资产包
     * @return 用户卡列表
     */
    public List<CardBriefResp> getCardList(String uid, String channel, BusinessTypeEnum busiType, BankEnum bank, String assetId) {
        CardInfoResp cardInfoResp = cardDataFeignClient.getCardInfoList(CardInfoReq.builder().uid(uid).cardChannel(Function.valueOf(channel)).busiType(busiType).assetBank(bank).assetId(assetId).build());
        return handleCardResult(cardInfoResp);
    }


    /**
     * 处理卡信息
     *
     * @param cardInfoResp 从paymentengine获取卡的列表
     * @return 用户卡列
     */
    private List<CardBriefResp> handleCardResult(CardInfoResp cardInfoResp) {

        List<CardBriefResp> cardBriefResps = Lists.newArrayList();
        List<CardInfoVo> cardList = cardInfoResp.getCardInfoList();
        if (CollectionUtils.isEmpty(cardList)) {
            return cardBriefResps;
        }
        for (CardInfoVo cardInfo : cardList) {
            Map<String, CardView> cardViewSettings = configs.getCardViewSettings();
            CardBriefResp card = new CardBriefResp();
            card.setAvailable(cardInfo.getSupported());
            card.setBankLogo(cardV2QueryService.getBankLogo(cardInfo.getBankName(), cardViewSettings));
            card.setBankName(cardInfo.getBankName());
            card.setCardId(cardInfo.getCardId());
            card.setStartColor(cardV2QueryService.getStartColor(cardInfo.getBankName(), cardViewSettings));
            card.setIsDefault(Boolean.TRUE.equals(cardInfo.getHbDefaultCard()) || Boolean.TRUE.equals(cardInfo.getBankDefaultCard()) ? 1 : 0);
            card.setShortCardNo(cardInfo.getCardNo().substring(cardInfo.getCardNo().length() > 4 ? cardInfo.getCardNo().length() - 4 : 0));
            card.setEndColor(cardV2QueryService.getEndColor(cardInfo.getBankName(), cardViewSettings));
            card.setCardType(cardInfo.getCardType());
            card.setMobile(StringUtil.stringHide(cardInfo.getBankMobile(),3,4));
            cardBriefResps.add(card);
        }

        return cardBriefResps;
    }

    /**
     * 获取默认卡卡号信息
     *
     * @param uid      用户ID
     * @param channel  渠道
     * @param busiType 产品类型
     * @param bank     资方名称
     * @param assetId  资产包
     * @return
     */
    public Set<String> getDefaultCards(String uid, String channel, BusinessTypeEnum busiType, BankEnum bank, String assetId) {
        CardInfoResp cardInfoResp = cardDataFeignClient.getCardInfoList(CardInfoReq.builder().uid(uid).cardChannel(Function.valueOf(channel)).busiType(busiType).assetBank(bank).assetId(assetId).build());
        Set<String> defaultDebitCardNos = Sets.newHashSet();
        List<CardInfoVo> cardList = cardInfoResp.getCardInfoList();
        if (CollectionUtils.isEmpty(cardList)) {
            return defaultDebitCardNos;
        }
        for (CardInfoVo cardInfo : cardList) {
            if (Boolean.TRUE.equals(cardInfo.getHbDefaultCard()) || Boolean.TRUE.equals(cardInfo.getBankDefaultCard())) {
                defaultDebitCardNos.add(cardInfo.getCardNo());
            }
        }
        return defaultDebitCardNos;
    }

}
