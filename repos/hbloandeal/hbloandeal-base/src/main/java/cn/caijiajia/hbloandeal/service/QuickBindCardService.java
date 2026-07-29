package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.bo.card.CardSupportedBankBo;
import cn.caijiajia.hbloandeal.bo.card.QuickBankInfoResp;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.SwitchConstant;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardBankListReq;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardBankListResp;
import cn.caijiajia.paymentengine.feignclient.OneClickBindCardFeignClient;
import cn.caijiajia.switchs.starter.core.SwitchContext;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.service
 * @BelongsProject: hbloandeal
 * @Description：快捷绑卡
 * @date 9/12/23 4:26 PM
 * @Version 1.0
 */
@Service
@Slf4j
public class QuickBindCardService {

    @Autowired
    private OneClickBindCardFeignClient oneClickBindCardFeignClient;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private SwitchContext switchContext;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private SwitchConfigService switchConfigService;

    private static final String SUPPORTED_BANK_MAP = "oneClickBindCardSupportedBankMap";

    /**
     * 查询当前支持的银行卡列表
     *
     * @return
     */
    public QuickBankInfoResp querySupportBankList(String loanLifeToken, String processKey, String bank) {
        QuickBankInfoResp quickBankInfoResp = new QuickBankInfoResp();
        quickBankInfoResp.setQuickBindGray(true);
        //一键绑卡-灰度控制
        if (grayControl(loanLifeToken, processKey, bank)) {
            quickBankInfoResp.setQuickBindGray(false);
            return quickBankInfoResp;
        }

        //查询实时支持的银行
        try {
            OneClickBindCardBankListResp bankListResp = getOneClickBindCardBankList();
            //缓存查询结果
            if (Objects.nonNull(bankListResp) && CollectionUtils.isNotEmpty(bankListResp.getBankInfoList())) {
                cacheService.set(HbloandealConstants.QUICK_BIND_CARD_BANK_LIST, JSON.toJSONString(bankListResp.getBankInfoList()), configs.getQuickBindCardCommonConfig().getBankListCacheTime(), TimeUnit.MILLISECONDS);
            }
            //补充支持的银行卡部分信息
            quickBankInfoResp.setQuickBankInfoList(buildBankList(bankListResp));
            return quickBankInfoResp;
        } catch (Exception e) {
            log.error("querySupportBankList error", e);
            List<QuickBankInfoResp.QuickBankInfoList> quickBankInfoLists = buildBankList(JSON.parseObject(cacheService.get(HbloandealConstants.QUICK_BIND_CARD_BANK_LIST), OneClickBindCardBankListResp.class));
            quickBankInfoResp.setQuickBankInfoList(quickBankInfoLists);
            return quickBankInfoResp;
        }
    }


    /**
     * 查询实时支持的银行卡列表
     *
     * @return
     */
    public OneClickBindCardBankListResp getOneClickBindCardBankList() {
        try {
            OneClickBindCardBankListReq request = OneClickBindCardBankListReq.builder()
                    .subTransTypeList(Arrays.asList(SignCardTypeEnum.ONE_CLICK_BIND))
                    .payChannel(PayChannelEnum.BAIDUFULLCARDPAY)
                    .transType(TransTypeEnum.BIND_CARD)
                    .build();
            return oneClickBindCardFeignClient.getOneClickBindCardBankList(request);
        } catch (Exception e) {
            log.error("getOneClickBindCardBankList execute error", e);
        }
        return null;
    }


    /**
     * 补充支持的银行卡部分信息
     *
     * @return
     */
    private List<QuickBankInfoResp.QuickBankInfoList> buildBankList(OneClickBindCardBankListResp bankListResp) {
        if (Objects.isNull(bankListResp) || CollectionUtils.isEmpty(bankListResp.getBankInfoList())) {
            return Collections.emptyList();
        }
        List<QuickBankInfoResp.QuickBankInfoList> collect = bankListResp.getBankInfoList().stream().map(bankInfoVo -> {
            QuickBankInfoResp.QuickBankInfoList bankInfoTemp = new QuickBankInfoResp.QuickBankInfoList();
            BeanUtils.copyProperties(bankInfoVo, bankInfoTemp);
            return bankInfoTemp;
        }).collect((Collectors.toList()));

        List<QuickBankInfoResp.QuickBankInfoList> quickBankInfoLists = new ArrayList<>();
        Map<String, CardSupportedBankBo> stringCardSupportedBankBoMap = configs.getPaymentEngineBindCardSupportedBank().get(SUPPORTED_BANK_MAP);
        if (stringCardSupportedBankBoMap == null) {
            return quickBankInfoLists;
        }

        List<CardSupportedBankBo> cardSupportedBankBoArrayList = new ArrayList<>();
        for (Map.Entry<String, CardSupportedBankBo> next : stringCardSupportedBankBoMap.entrySet()) {
            cardSupportedBankBoArrayList.add(next.getValue());
        }

        for (QuickBankInfoResp.QuickBankInfoList quickBankInfo : collect) {
            for (CardSupportedBankBo cardSupportedBankBo : cardSupportedBankBoArrayList) {
                if (quickBankInfo.getBankCode().equals(cardSupportedBankBo.getBankCode())) {
                    quickBankInfo.setIconUrl(cardSupportedBankBo.getIconUrl());
                    quickBankInfo.setBankOrder(cardSupportedBankBo.getBankOrder());
                    quickBankInfoLists.add(quickBankInfo);
                }
            }
        }
        quickBankInfoLists.sort(Comparator.comparing(QuickBankInfoResp.QuickBankInfoList::getBankOrder));
        return quickBankInfoLists;
    }

    /**
     * 一键绑卡-灰度控制
     *
     * @param bank
     * @param processKey
     * @param loanLifeToken
     */
    public boolean grayControl(String loanLifeToken, String processKey, String bank) {
        if ((HbloandealConstants.REPAY.equals(processKey) && !configs.getQuickBindCardNotShowAssetBank().contains(bank))) {
            Integer quickBind = switchContext.getSwitch(SwitchConstant.REPAY_QUICK_BIND_CARD_CONTROL, Integer.class, SwitchConstant.OFF);
            boolean lightAssetBankRepay = assetBankConfigService.lightAssetBank(bank);
            return quickBind == 0 || lightAssetBankRepay;
        } else if (HbloandealConstants.LEND.equals(processKey)) {
            Integer quickBind = switchContext.getSwitch(SwitchConstant.QUICK_BIND_CARD_CONTROL, Integer.class, SwitchConstant.OFF);
            boolean lightAssetBankLend = lendV2CacheService.isLightAssetBankLend(loanLifeToken);
            return quickBind == 0 || lightAssetBankLend;
        } else if (HbloandealConstants.OPEN.equals(processKey)) {
            return 0 == switchContext.getSwitch(SwitchConstant.OPEN_QUICK_BIND_CARD_CONTROL, Integer.class, SwitchConstant.OFF);
        } else if (HbloandealConstants.WALLET.equals(processKey)) {
            return 0 == switchContext.getSwitch(SwitchConstant.WALLET_QUICK_BIND_CARD_CONTROL, Integer.class, SwitchConstant.OFF);
        } else if (HbloandealConstants.PRE_LEND_ONE_KEY_BIND.equals(processKey)) {
            return !switchConfigService.preLoanTrialSchemeOptimizeSwitch(HbloandealConstants.PRE_LEND_ONE_KEY_BIND);
        }
        return true;
    }

}
