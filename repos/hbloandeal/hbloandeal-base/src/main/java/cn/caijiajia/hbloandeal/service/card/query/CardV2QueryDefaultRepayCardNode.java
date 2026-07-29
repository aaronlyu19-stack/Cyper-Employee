package cn.caijiajia.hbloandeal.service.card.query;

import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.req.DefaultDebitCardListReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardListResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.CardListShowInfoConfBo;
import cn.caijiajia.hbloandeal.bo.UserAuditStatusInfo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryBo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryResultBo;
import cn.caijiajia.hbloandeal.bo.card.CardView;
import cn.caijiajia.hbloandeal.bo.card.DisplayDefaultCardBo;
import cn.caijiajia.hbloandeal.bo.configs.UserCardListConfig;
import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.HbapplycollectFeignClient;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.service.card.SupportSetDefaultCardService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.util.ParameterThreadLocalUtils;
import cn.caijiajia.hbloandeal.vo.UserCardListVo;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.AuditStatusEnum;
import cn.caijiajia.loanproduct.common.constant.StageOrderStatus;
import cn.caijiajia.loanproduct.common.constant.UserDefaultRepayCardStatusEnum;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CardV2QueryDefaultRepayCardNode implements ICardQueryNode {

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private HbapplycollectFeignClient hbapplycollectFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private AccountService accountService;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private SupportSetDefaultCardService supportSetDefaultCardService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Autowired
    private SwitchConfigService switchConfigService;


    @Override
    public CardQueryResultBo queryCardList(CardQueryBo cardQueryBo) throws Exception {
        CardQueryResultBo resultBo = cardQueryBo.getResultBo();
        resultBo.setNodeName("CardV2QueryFromCardBinNode");
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        String uid = cardQueryBo.getUid();
        UserCardListVo userCardListVo = resultBo.getUserCardListVo();
        try {
            // 获取默认还款卡
            UserCardListVo.DefaultRepayCardInfo defaultRepayCardInfo = getDefaultRepayCardInfo(uid);
            userCardListVo.setDefaultRepayCardInfo(defaultRepayCardInfo);
            resultBo.setUserCardListVo(userCardListVo);
        } catch (
                Exception e) {
            cardManageService.doException(e, resultBo);
        }
        return resultBo;
    }

    /**
     * 构建默认还款卡
     *
     * @param uid
     * @return
     * @throws ExecutionException
     * @throws InterruptedException
     */
    @NotNull
    public UserCardListVo.DefaultRepayCardInfo getDefaultRepayCardInfo(String uid) throws ExecutionException, InterruptedException {
        UserCardListConfig userCardListConfig = configs.getUserCardListConfig();
        UserCardListVo.DefaultRepayCardInfo defaultRepayCardInfo = new UserCardListVo.DefaultRepayCardInfo();
        DefaultDebitCardListReq defaultDebitCardListReq = new DefaultDebitCardListReq();
        defaultDebitCardListReq.setUid(uid);
        List<DisplayDefaultCardBo> lightAsset = Lists.newArrayList();
        UserAuditStatusInfo userInfo = hbapplycollectFeignClient.getUserAuditStatusInfo(uid);
        boolean isAccepted = AuditStatusEnum.ACCEPTED.toString().equals(userInfo.getAuditStatus());
        List<DefaultDebitCardListReq.AssetBankComponent> bankComponentList = Lists.newArrayList();
        defaultDebitCardListReq.setAssetBankComponentList(bankComponentList);
        // 是否有未结清的订单 - 获取需要查询默认卡的资方
        Future<List<OrdersInfo>> orderInfoListFuture = getProgressingOrderList(uid);
        handleDisplayBank(bankComponentList, orderInfoListFuture, uid, lightAsset);
        if (CollectionUtils.isNotEmpty(lightAsset)) {
            bankComponentList.addAll(lightAsset.stream().map(displayDefaultCardBo -> DefaultDebitCardListReq.AssetBankComponent.builder()
                    .assetBank(displayDefaultCardBo.getBank()).assetProductId(displayDefaultCardBo.getAssetProductId()).build()).collect(Collectors.toList()));
        }
        // 将换呗默认卡加入查询
        if (isAccepted) {
            DefaultDebitCardListReq.AssetBankComponent assetBankComponent = new DefaultDebitCardListReq.AssetBankComponent();
            assetBankComponent.setAssetBank(BankEnum.SELF.name());
            bankComponentList.add(assetBankComponent);
        }

        // 从 paymentEngine 查询默认卡
        boolean isShowEnjoyPay = AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY, configs);
        if (isShowEnjoyPay) {
            defaultDebitCardListReq.setQueryEnjoyPay(true);
        }
        List<UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard> defaultRepayCardList = Lists.newArrayList();
        DefaultDebitCardListResp defaultDebitCardListResp = signDebitCardFeignClient.fetchDefaultDebitCardList(defaultDebitCardListReq);
        List<UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard> enjoyPayAndHbCard = getEnjoyPayAndHbCard(defaultDebitCardListResp, defaultRepayCardList);
        UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard hbDefaultDebitCard = enjoyPayAndHbCard.get(0);

        // 卡信息处理
        for (DefaultDebitCardListReq.AssetBankComponent assetBankComponent : bankComponentList) {
            if (Boolean.TRUE.equals(isDisPlayByBankName(assetBankComponent.getAssetProductId(), defaultRepayCardList))) {
                DisplayDefaultCardBo defaultCardBo = configs.getBankEntranceMappingV2().stream().filter(bankInfo -> assetBankComponent.getAssetProductId().equalsIgnoreCase(bankInfo.getAssetProductId())).findFirst().orElse(new DisplayDefaultCardBo());
                String bankDisplayName = defaultCardBo.getInstitutionName();
                //如果有相同名称的只添加一个
                if (defaultRepayCardList.stream().anyMatch(defaultRepayCard -> bankDisplayName.equals(defaultRepayCard.getInstitutionName()))) {
                    break;
                }
                defaultRepayCardList.add(UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard.builder()
                        .institutionName(bankDisplayName)
                        .status(UserDefaultRepayCardStatusEnum.NOT_SET)
                        .bank(assetBankComponent.getAssetBank())
                        .assetId(assetBankComponent.getAssetProductId())
                        .assetType(defaultCardBo.getAssetType())
                        .build());
            }
        }

        if (!isAccepted) {
            hbDefaultDebitCard = UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard.builder()
                    .bank(BankEnum.SELF.toString())
                    .institutionName(userCardListConfig.getHbInstitutionName())
                    .status(UserDefaultRepayCardStatusEnum.NOT_AVAILABLE)
                    .build();
        } else if (hbDefaultDebitCard == null) {
            hbDefaultDebitCard = UserCardListVo.DefaultRepayCardInfo
                    .DefaultRepayCard.builder()
                    .bank(BankEnum.SELF.toString())
                    .institutionName(userCardListConfig.getHbInstitutionName())
                    .status(UserDefaultRepayCardStatusEnum.NOT_SET)
                    .build();
        }
        defaultRepayCardList.add(hbDefaultDebitCard);

        if (isDisPlayByEnjoyPayAccount(uid) && !ParameterThreadLocalUtils.isDsXdb()) {
            if (null != enjoyPayAndHbCard.get(1)) {
                defaultRepayCardList.add(enjoyPayAndHbCard.get(1));
            } else {
                if (isShowEnjoyPay) {
                    defaultRepayCardList.add(UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard.builder()
                            .institutionName(userCardListConfig.getEnjoyPayInstitutionName())
                            .status(UserDefaultRepayCardStatusEnum.NOT_SET)
                            .productType(BizTypeCode.ENJOY_PAY.name())
                            .build());
                }
            }
        }


        //有2家以上放款机构，设置提示话术
        if (defaultRepayCardList.size() > 1) {
            defaultRepayCardInfo.setHintMsg(userCardListConfig.getDefaultRepayCardHintMsg());
        }

        defaultRepayCardInfo.setDefaultRepayCardList(defaultRepayCardList);
        return defaultRepayCardInfo;
    }


    /**
     * 整理获取到的默认卡列表，找出还呗系统和还享花默认卡并返回
     *
     * @param defaultDebitCardListResp
     * @param defaultRepayCardList     会改变这个值，把中原消金之类卡放进去
     * @return
     */
    private List<UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard> getEnjoyPayAndHbCard(DefaultDebitCardListResp defaultDebitCardListResp, List<UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard> defaultRepayCardList) {
        Map<String, CardView> cardViewSettings = configs.getCardViewSettings();
        UserCardListConfig userCardListConfig = configs.getUserCardListConfig();
        UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard hbDefaultDebitCard = null;
        UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard enjoyPayDefaultDebitCard = null;
        Iterator<DefaultDebitCardListResp.DefaultDebitCard> iterator = defaultDebitCardListResp.getDefaultDebitCardList().iterator();
        while (iterator.hasNext()) {
            DefaultDebitCardListResp.DefaultDebitCard defaultDebitCard = iterator.next();
            UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard defaultRepayCard = UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard.builder()
                    .bank(defaultDebitCard.getAssetBank() == null ? null : defaultDebitCard.getAssetBank().name())
                    .assetId(defaultDebitCard.getAssetProductId() == null ? null : defaultDebitCard.getAssetProductId())
                    .institutionName(defaultDebitCard.getAssetBank() == null ? null : defaultDebitCard.getAssetBank().getBankName())
                    .cardBankName(defaultDebitCard.getCardBankName())
                    .status(UserDefaultRepayCardStatusEnum.SETTED)
                    .shortCardNo(getCardNoLast4(defaultDebitCard.getCardNo()))
                    .cardBankLogo(getBankLogo(defaultDebitCard.getCardBankName(), cardViewSettings))
                    .cardId(defaultDebitCard.getCardId())
                    .productType(defaultDebitCard.getBizType() == null ? null : defaultDebitCard.getBizType().name())
                    .build();
            if (defaultDebitCard.getAssetBank() == BankEnum.SELF) {
                hbDefaultDebitCard = defaultRepayCard;
                hbDefaultDebitCard.setInstitutionName(userCardListConfig.getHbInstitutionName());
                iterator.remove();
            } else if (BizTypeCode.ENJOY_PAY.equals(defaultDebitCard.getBizType())) {
                enjoyPayDefaultDebitCard = defaultRepayCard;
                enjoyPayDefaultDebitCard.setInstitutionName(userCardListConfig.getEnjoyPayInstitutionName());
                iterator.remove();
            } else {
                if (Boolean.TRUE.equals(isDisPlayByAssertId(defaultDebitCard.getAssetProductId()))) {
                    String assetType = configs.getBankEntranceMappingV2().stream().filter(bankInfo -> defaultDebitCard.getAssetProductId().equalsIgnoreCase(bankInfo.getAssetProductId())).findFirst().get().getAssetType();
                    defaultRepayCard.setAssetType(assetType);
                    defaultRepayCardList.add(defaultRepayCard);
                }
            }
        }
        // 默认卡设置角标
        CardListShowInfoConfBo cardListShowInfoConfBo = configs.getCardListShowInfoConf();
        if (Objects.nonNull(hbDefaultDebitCard)) {
            hbDefaultDebitCard.setCornerMarkDesc(cardListShowInfoConfBo.getHbDefaultCard().getDesc());
            hbDefaultDebitCard.setCornerMarkStyle(cardListShowInfoConfBo.getHbDefaultCard().getStyle());
        }
        return Lists.newArrayList(hbDefaultDebitCard, enjoyPayDefaultDebitCard);
    }

    private String getBankLogo(String bankName, Map<String, CardView> cardViewSettings) {
        if (null == cardViewSettings.get(bankName)) {
            return null;
        }
        return cardViewSettings.get(bankName).getLogo();
    }

    private String getCardNoLast4(String cardNo) {
        int length = cardNo.length();
        return cardNo.substring(length > 4 ? length - 4 : 0);
    }

    public boolean isDisPlayByEnjoyPayAccount(String uid) {
        //获取账户额度信息
        AccountResp account = accountService.getAccountLimit(uid, BusinessTypeEnum.ENJOY_PAY.name());
        if (null != account) {
            return true;
        }
        return false;
    }

    public Future<List<OrdersInfo>> getProgressingOrderList(String uid) {

        final Map<String, Object> allParamsMap = cn.caijiajia.hbloandeal.util.component.ParameterThreadLocalUtils.getAllParamsMap();
        return CompletableFuture.supplyAsync(() -> {
            cn.caijiajia.hbloandeal.util.component.ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            List<String> businessTypeEnumList = Lists.newArrayList();
            businessTypeEnumList.add(cn.caijiajia.loanproduct.common.constant.BusinessTypeEnum.BALANCE_TRANSFER.toString());
            businessTypeEnumList.add(cn.caijiajia.loanproduct.common.constant.BusinessTypeEnum.CASH.toString());
            businessTypeEnumList.add(cn.caijiajia.loanproduct.common.constant.BusinessTypeEnum.CREDIT_TRANSACTION.toString());
            if (0 == configs.getLightCardGraySwitch()) {
                businessTypeEnumList.add(cn.caijiajia.loanutil.enums.BusinessTypeEnum.TT_CASH.toString());
                businessTypeEnumList.add(cn.caijiajia.loanutil.enums.BusinessTypeEnum.TRAFFIC_TRANSFER.toString());
            }
            StageOrdersResp ordersResp = loanFeignClient.getOrdersInfo(uid, businessTypeEnumList, null, null, false, false);
            List<OrdersInfo> orders = null != ordersResp ? ordersResp.getOrdersInfoList() : Lists.newArrayList();

            List<OrdersInfo> progressingOrders = Lists.newArrayList();
            for (OrdersInfo orderInfoResp : orders) {
                if (StageOrderStatus.LENDING.toString().equals(orderInfoResp.getLendStatus()) ||
                        StageOrderStatus.THIRD_PAYING.toString().equals(orderInfoResp.getLendStatus()) ||
                        StageOrderStatus.EXCEED.toString().equals(orderInfoResp.getLendStatus())) {
                    progressingOrders.add(orderInfoResp);
                }
            }
            return progressingOrders;
        });

    }

    /**
     * 根据银行名称获得是否需要现实入口
     *
     * @param assetProductId
     * @return
     */
    private Boolean isDisPlayByBankName(String assetProductId, List<UserCardListVo.DefaultRepayCardInfo.DefaultRepayCard> defaultRepayCardList) {
        if (null == assetProductId) {
            return false;
        }
        boolean shouldDisplay = null != configs.getBankEntranceMappingV2() && configs.getBankEntranceMappingV2().stream().anyMatch(bankInfo -> assetProductId.equalsIgnoreCase(bankInfo.getAssetProductId()));
        if (defaultRepayCardList.isEmpty()) {
            return shouldDisplay;
        }
        return shouldDisplay && defaultRepayCardList.stream().noneMatch(defaultRepayCard -> {
            if (null != defaultRepayCard.getAssetId()) {
                return defaultRepayCard.getAssetId().equals(assetProductId);
            }
            return false;
        });
    }

    /**
     * 根据银行资产包 判断是否需要现实入口
     *
     * @param assetProductId
     * @return
     */
    private Boolean isDisPlayByAssertId(String assetProductId) {
        if (null == assetProductId) {
            return false;
        }
        return null != configs.getBankEntranceMappingV2() && configs.getBankEntranceMappingV2().stream().anyMatch(bankInfo -> assetProductId.equalsIgnoreCase(bankInfo.getAssetProductId()));
    }

    /**
     * 处理未结清订单中的资方是否需要展示默认还款卡
     *
     * @param bankComponentList
     * @param orderInfoList
     */
    private void handlePendingOrderUser(List<DefaultDebitCardListReq.AssetBankComponent> bankComponentList, List<OrdersInfo> orderInfoList) {
        // 有未接清洁订单，且在前置配置 hbloandeal_card_call_bankgateway_bank_list
        if (CollectionUtils.isNotEmpty(orderInfoList)) {
            Map<String, String> bankMap = Maps.newHashMap();
            for (OrdersInfo orderInfoResp : orderInfoList) {
                String bank = orderInfoResp.getBank();
                String assetProductId = orderInfoResp.getAssetId();
                if (null == orderInfoResp.getAssetId()) {
                    assetProductId = transLogService.getAssetIdByOrderNo(orderInfoResp.getOrderNo());
                }
                log.warn("before assetProductId {}; after assetProductId is {}", orderInfoResp.getAssetId(), assetProductId);
                if (!bankMap.containsKey(bank) && supportSetDefaultCardService.isOutDefaultCard(bank, assetProductId)) {
                    bankMap.put(bank, assetProductId);
                    DefaultDebitCardListReq.AssetBankComponent assetBankComponent = new DefaultDebitCardListReq.AssetBankComponent();
                    assetBankComponent.setAssetBank(bank);
                    assetBankComponent.setAssetProductId(assetProductId);
                    if (BankEnum.BOC.name().equals(bank) && StringUtils.isEmpty(assetProductId)) {
                        assetBankComponent.setAssetProductId("BOC-WF");
                    }
                    bankComponentList.add(assetBankComponent);
                }
            }
        }
    }

    /**
     * 获取要展示的默认卡处理
     * 1。获取未结清订单处理
     * 2。并行的获取轻资方授信
     *
     * @param bankComponentList
     * @param orderInfoListFuture
     * @param uid
     * @param lightCreditedAssets
     * @throws ExecutionException
     * @throws InterruptedException
     */
    private void handleDisplayBank(List<DefaultDebitCardListReq.AssetBankComponent> bankComponentList, Future<List<OrdersInfo>> orderInfoListFuture, String uid, List<DisplayDefaultCardBo> lightCreditedAssets) throws ExecutionException, InterruptedException {
        List<DisplayDefaultCardBo> lightAssets = configs.getBankEntranceMappingV2().stream().filter(displayDefaultCardBo -> "light".equalsIgnoreCase(displayDefaultCardBo.getAssetType())).collect(Collectors.toList());
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
        Future<Map<String, Boolean>> resultMap = taskExecutor.submit(() -> {
            commonReqParams.applyToCurrentThread();
            return assetBankConfigService.filterCreditedBanks(uid, lightAssets);
        });

        List<OrdersInfo> ordersInfoList = orderInfoListFuture.get();
        handlePendingOrderUser(bankComponentList, ordersInfoList);
        Map<String, Boolean> lightStatusMap = resultMap.get();

        for (DisplayDefaultCardBo displayDefaultCardBo : lightAssets) {
            String assertId = displayDefaultCardBo.getAssetProductId();
            try {
                if (Boolean.TRUE.equals(lightStatusMap.get(assertId))) {
                    lightCreditedAssets.add(displayDefaultCardBo);
                }
            } catch (Exception e) {
                log.warn("查询还款结果失败, :{}", assertId, e);
            }
        }
    }


}
