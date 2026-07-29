package cn.caijiajia.hbloandeal.service.impl;


import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.CardListShowInfoConfBo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryResultBo;
import cn.caijiajia.hbloandeal.bo.configs.VcodeConfig;
import cn.caijiajia.hbloandeal.common.bo.DebitCardListVo;
import cn.caijiajia.hbloandeal.common.constants.CardOperateConstants;
import cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.enums.DefaultCardTypeEnums;
import cn.caijiajia.hbloandeal.common.req.DefaultCardSetReq;
import cn.caijiajia.hbloandeal.common.resp.DefaultCardPageQueryResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CommonService;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.ICardManagerService;
import cn.caijiajia.hbloandeal.service.VcodeHandleService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.service.card.query.CardV2QueryDefaultRepayCardNode;
import cn.caijiajia.hbloandeal.service.card.query.CardV2QueryService;
import cn.caijiajia.hbloandeal.vo.UserCardListVo;
import cn.caijiajia.loanproduct.common.constant.LendTypeEnum;
import cn.caijiajia.loanproduct.common.constant.UserDefaultRepayCardStatusEnum;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.request.BindDefaultCardReq;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 卡相关
 *
 * @author wangtingting
 */
@Slf4j
@Service
public class CardManagerServiceImpl implements ICardManagerService {

    @Autowired
    private CardV2QueryService cardV2QueryService;

    @Autowired
    private Configs configs;

    @Autowired
    private CommonService commonService;

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private CardV2QueryDefaultRepayCardNode cardV2QueryDefaultRepayCardNode;

    @Autowired
    private BindCardFeignClient bindCardFeignClient;

    @Resource
    private CustomerSdkSupportService customerSdk;


    @Override
    public DebitCardListVo getDebitCardList(String assetId, String bank, String type, String productType,String queryScene) {
        String uid = ParameterThreadLocal.getUid();
        String key;
        if (LendTypeEnum.PRELOAN.toString().equals(type)) {
            key = CardOperateConstants.PRE_LOAN_DEBIT_CARD_LIST;
        } else {
            key = CardOperateConstants.DEBIT_CARD_LIST;
        }
        CardQueryResultBo resultBo;
        try {
            resultBo = cardV2QueryService.queryCardList(uid, key, bank, assetId, productType,queryScene);
        } catch (Exception e) {
            log.error("queryUserCardList error,requestId:" + ParameterThreadLocal.getRequestId(), e);
            throw new CjjClientException(e);
        }
        DebitCardListVo vo = doQueryDebitCardListResult(resultBo);
        // sprint10 添加新储蓄卡话术
        VcodeConfig vcodeConfig = configs.getVcodeConfig();
        if (vcodeConfig != null && !vcodeConfig.getBanks().isEmpty() && vcodeConfig.getBanks().contains(bank)) {
            String addDebitCardTip = vcodeConfig.getBindCardIssuerSend();
            vo.setAddDebitCardTip(addDebitCardTip);
        }
        //置灰不支持的银行卡
        cardManageService.filterUnSupportCard(vo.getDebitCardList());
        return vo;

    }

    /**
     * 处理查询储蓄卡列表异常
     */
    private DebitCardListVo doQueryDebitCardListResult(CardQueryResultBo resultBo) {
        if (null != resultBo.getE()) {
            log.error("queryDebitCardList error,requestId:" + ParameterThreadLocal.getRequestId(), resultBo.getE());
        }
        if (CardBindStatusEnum.FAILED == resultBo.getStatus()) {
            log.warn("queryDebitCardList fail,requestId is {}, result is {}", ParameterThreadLocal.getRequestId(), JSON.toJSONString(resultBo));
            if (resultBo.getErrorLevel() != null && resultBo.getErrorLevel() == 0) {
                throw new CjjClientException(resultBo.getCode(), resultBo.getMessage());
            }
            throw new CjjClientException(resultBo.getCode(), resultBo.getMessage());
        }

        //轻资产返回assetId和bank
        if (commonService.isSeamless(resultBo.getBank())) {
            resultBo.getDebitCardListVo().setAssetId(resultBo.getAssetId());
            resultBo.getDebitCardListVo().setBank(resultBo.getBank());
        }

        return resultBo.getDebitCardListVo();
    }


    @Override
    public DefaultCardPageQueryResp defaultCardPageQuery(String cardId) {

        // 根据cardid获取卡基础信息 客户中心sdk迁移
        CardWrapper cardWrapper = customerSdk.getCard(ParameterThreadLocal.getUid(), cardId);
        CardVo card = cardWrapper.getCard();

        String uid = ParameterThreadLocal.getUid();
        CardListShowInfoConfBo cardListShowInfoConf = configs.getCardListShowInfoConf();
        DefaultCardPageQueryResp defaultCardPageQueryResp = DefaultCardPageQueryResp
                .builder()
                .enjoyPayDefault(false)
                .hbDefault(false)
                .cardId(cardId)
                .shortCardNo(card.getCardNo().substring(card.getCardNo().length() - 4))
                .bankLogo(cardV2QueryService.getBankLogo(card.getBankName(), configs.getCardViewSettings()))
                .bankName(card.getBankName())
                .hbOrEnjoyPayDefaultCardTips(cardListShowInfoConf.getHbOrEnjoyPayDefaultCardTips())
                .assetCardTips(cardListShowInfoConf.getAssetCardTips())
                .interceptTips(cardListShowInfoConf.getInterceptTips())
                .pageTopTips(cardListShowInfoConf.getPageTopTips())
                .mobile(card.getMobile())
                .build();
        try {
            // 获取用户的默认卡（还呗还享花+资方）
            UserCardListVo.DefaultRepayCardInfo defaultRepayCardInfo = cardV2QueryDefaultRepayCardNode.getDefaultRepayCardInfo(uid);
            boolean hbDefault = false;
            boolean enjoyPayDefault = false;
            List<DefaultCardPageQueryResp.AssetDefault> assetDefaultCardList = Lists.newArrayList();
            List<UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard> defaultRepayCardList = defaultRepayCardInfo.getDefaultRepayCardList();
            if (CollectionUtils.isNotEmpty(defaultRepayCardInfo.getDefaultRepayCardList())) {
                // 判断当前获取卡列表是否存在还呗 还享花默认卡
                hbDefault = defaultRepayCardList.stream().anyMatch(defaultCardVo -> cardId.equals(defaultCardVo.getCardId())
                        && BusinessTypeEnum.BALANCE_TRANSFER.name().equals(defaultCardVo.getProductType())
                        && BankEnum.SELF.name().equals(defaultCardVo.getBank()));
                enjoyPayDefault = defaultRepayCardList.stream().anyMatch(defaultCardVo -> cardId.equals(defaultCardVo.getCardId())
                        && BusinessTypeEnum.ENJOY_PAY.name().equals(defaultCardVo.getProductType()));

                // 获取资方默认卡信息
                log.info("获取到的用户默认卡信息：{},{}", JSON.toJSONString(defaultRepayCardList), cardId);
                defaultRepayCardList.forEach(defaultRepayCard -> {
                    if (!BusinessTypeEnum.ENJOY_PAY.name().equals(defaultRepayCard.getProductType())
                            && !BankEnum.SELF.name().equals(defaultRepayCard.getBank())) {
                        boolean defaultCard = UserDefaultRepayCardStatusEnum.SETTED.equals(defaultRepayCard.getStatus())
                                && cardId.equals(defaultRepayCard.getCardId());
                        assetDefaultCardList.add(DefaultCardPageQueryResp.AssetDefault.builder()
                                .bankName(defaultRepayCard.getInstitutionName())
                                .assetBank(defaultRepayCard.getBank())
                                .assetId(defaultRepayCard.getAssetId())
                                .defaultCard(defaultCard)
                                .build());
                    }
                });
            }
            defaultCardPageQueryResp.setEnjoyPayDefault(enjoyPayDefault);
            defaultCardPageQueryResp.setHbDefault(hbDefault);
            defaultCardPageQueryResp.setAssetDefaultCardList(assetDefaultCardList);
            return defaultCardPageQueryResp;
        } catch (Exception e) {
            log.error("默认还款卡设置页展示信息组装失败", e);
            throw new CjjClientException(ErrorResponseConstants.CARD_PAGE_LOADING_ERR_CODE, ErrorResponseConstants.CARD_PAGE_LOADING_ERR_MSG);
        }
    }

    /**
     * 默认还款卡设置页展示信息
     *
     * @param defaultCardSetReq
     */
    public void defaultCardSet(DefaultCardSetReq defaultCardSetReq) {
        BindDefaultCardReq bindDefaultCardReq = new BindDefaultCardReq();
        bindDefaultCardReq.setCardId(defaultCardSetReq.getCardId());
        bindDefaultCardReq.setUid(defaultCardSetReq.getUid());
        bindDefaultCardReq.setRequestSource(ParameterThreadLocal.getRequestChannel());
        bindDefaultCardReq.setTransType(TransTypeEnum.DEFAULT_CARD);
        String defaultCardType = defaultCardSetReq.getDefaultCardType();
        if (DefaultCardTypeEnums.ASSET.name().equals(defaultCardType)) {
            bindDefaultCardReq.setAssetBank(BankEnum.valueOf(defaultCardSetReq.getAssetBank()));
            bindDefaultCardReq.setAssetId(defaultCardSetReq.getAssetId());
        } else if (DefaultCardTypeEnums.ENJOY_PAY.name().equals(defaultCardType)) {
            bindDefaultCardReq.setBusiType(BusinessTypeEnum.ENJOY_PAY);
        } else if (DefaultCardTypeEnums.HB.name().equals(defaultCardType)) {
            bindDefaultCardReq.setBusiType(BusinessTypeEnum.BALANCE_TRANSFER);
        }
        BaseResp baseResp = bindCardFeignClient.bindDefaultCard(bindDefaultCardReq);
        if (!VcodeHandleService.CONFIRM_NO_CODE_BIND_CARD_SUCC_CODE.equals(baseResp.getHbCode())) {
            throw new CjjClientException(ErrorResponseConstants.CARD_DEFAULT_SET_ERR_CODE, ErrorResponseConstants.CARD_DEFAULT_SET_ERR_MSG);
        }
    }
}
