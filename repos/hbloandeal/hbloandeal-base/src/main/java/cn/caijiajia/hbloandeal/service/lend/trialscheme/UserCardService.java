package cn.caijiajia.hbloandeal.service.lend.trialscheme;

import cn.caijiajia.hbloandeal.common.bo.SupportBankBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.resp.CardInfoResp;
import cn.caijiajia.hbloandeal.service.card.QuerySupportCardList;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CardService;
import cn.caijiajia.paymentengine.feignclient.BankDataFeignClient;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @ClassName TrialUserCardService
 * @Description
 * @Author wangzhenbin
 * @Date 2019/3/19 1:57 PM
 * @Version 1.0
 **/
@Service
public class UserCardService {

    @Autowired
    private Configs configs;

    @Autowired
    private QuerySupportCardList querySupportCardList;

    @Autowired
    private LendV2CardService lendV2CardService;

    /**
     * 不支持的银行卡置灰
     *
     * @param repayCardList
     */
    public void filterUnSupportCard(List<CardInfoResp.CardInfo> repayCardList) {
        List<String> supportCardList = querySupportCardList.get(new QuerySupportCardList.Req());
        filterCardRule(repayCardList, supportCardList);
    }

    /**
     * 根据资方支持的银行卡列表进行置灰判断
     *
     * @param repayCardList
     */
    public void filterCardByBankAndAssetId(List<CardInfoResp.CardInfo> repayCardList, String bank, String assetId) {
        List<SupportBankBo> supportBankList = lendV2CardService.getSupportBankList(bank, assetId);
        if(CollectionUtils.isNotEmpty(supportBankList)){
            List<String> supportCardList = supportBankList.stream().map(SupportBankBo::getBankName).collect(Collectors.toList());
            filterCardRule(repayCardList, supportCardList);
        }
    }

    /**
     * 不可用原因
     * @param repayCardList 用户所拥有的卡
     * @param supportCardList 所支持的卡
     */
    private void filterCardRule(List<CardInfoResp.CardInfo> repayCardList, List<String> supportCardList) {
        repayCardList.forEach(cardInfo -> {
            if (CollectionUtils.isNotEmpty(supportCardList) && !supportCardList.contains(cardInfo.getBankName())) {
                cardInfo.setAvailable(false);
                cardInfo.setCardAvailableTips(configs.getUserCardListConfig().getUnSupportDebitCardMsg());
                cardInfo.setUnSupportCardFlag(true);
                if (BooleanUtils.isTrue(cardInfo.getSelected())) {
                    cardInfo.setSelected(false);
                }
            }
        });
    }
}
