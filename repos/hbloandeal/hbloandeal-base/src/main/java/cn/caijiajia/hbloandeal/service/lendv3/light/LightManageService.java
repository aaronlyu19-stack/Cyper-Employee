package cn.caijiajia.hbloandeal.service.lendv3.light;

import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.bo.CouponLevelInfoConfig;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.bo.lendv2.NoticeInfo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.v2.common.*;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.BankLightBorrowInfo;
import cn.caijiajia.hbloandeal.lend.v3.CouponMarket;
import cn.caijiajia.hbloandeal.lend.v3.RepayPlanLightInfo;
import cn.caijiajia.hbloandeal.service.cms.CMSLightLendService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CardService;
import cn.caijiajia.hbloandeal.service.lendv2.trylend.LendRouteResolver;
import cn.caijiajia.hbloandeal.service.lendv3.bo.BankInfoBo;
import cn.caijiajia.hbloandeal.service.lendv3.bo.LendMatchBo;
import cn.caijiajia.hbloandeal.service.lendv3.bo.StageBo;
import cn.caijiajia.hbloandeal.service.lendv4.LoanAmountService;
import cn.caijiajia.hbloandeal.service.magicquery.MagicQueryInvokeService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.hbloandeal.util.util.LendAmountUtils;
import cn.caijiajia.lendengine.common.constant.BankStatusEnum;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 功能描述：轻资产优化新流程管理类
 *
 * @author 郭永康
 * @date 2021/04/12
 */
@Service
@Slf4j
public class LightManageService {

    @Autowired
    private LendRouteResolver lendRouteResolver;

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private LendV2CardService lendV2CardService;

    @Autowired
    private MagicQueryInvokeService magicQueryInvokeService;

    @Autowired
    private CMSLightLendService cmsLightLendService;

    @Autowired
    private LoanAmountService loanAmountService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private LendUpgradeConfigs upgradeConfigs;

    private static final String STAGE_TEXT = "%s个月";

    private static final String DEFAULT_KEY = "default";

    private static final String Y = "Y";

    /**
     * @param req
     * @return lendInfo       借款信息
     * accountType 资产类型
     * assetBank 从首页进入带进的资方
     * uid             用户ID
     * bizType         业务类型
     * loanLifeToken   借款生命周期
     */
    public TryLendV2Info buildLendInfo(LendMatchBo lendMatchBo, TryLendV2Req req) {
        Map<String, LendV2PageBo> lendConfig = configs.getLendV2PageConfig();
        String bizType = req.getBizType();
        String loanLifeToken = req.getLoanLifeToken();
        Boolean lendV5Flag = req.getLendV5Flag();
        //新借款单位
        Integer minAmountUnit = loanAmountService.buildAmountUnit(loanLifeToken,bizType);
        LendV2PageBo tryLendBo = lendConfig.get(bizType) != null ? lendConfig.get(bizType) : lendConfig.get(DEFAULT_KEY);
        //轻资产页面配置
        Map<String, String> lightLendPageConfig = configs.getLightLendPageConfig();
        TryLendV2Info lendInfo = new TryLendV2Info();
        lendInfo.setLendAmountPlaceholder(tryLendBo.getLendAmountPlaceholder());
        lendInfo.setTitle(lightLendPageConfig.get("title"));
        lendInfo.setMinUnit(minAmountUnit);
        lendInfo.setLendType(lendMatchBo.getLendType());
        lendInfo.setLoanLifeToken(loanLifeToken);
        lendInfo.setNeedReroute(false);
        lendInfo.setBizType(bizType);

        //是否使用储蓄卡借款
        lendInfo.setUseDebitCardLend(lendV2CardService.useDebitOnly(bizType, req.getAssetBank()));

        //借款公告信息
        NoticeInfo noticeInfo = Optional.ofNullable(configs.getNoticeInfoConfig().get(bizType)).orElse(configs.getNoticeInfoConfig().get(DEFAULT_KEY));
        lendInfo.setLendNotice(noticeInfo.getLendNotice());
        lendInfo.setLendNoticeUrl(noticeInfo.getLendNoticeUrl());

        //轻资产借款优惠券营销组件
        if (1 == configs.getLightLendCouponMarketSwitchConfig() && AccountType.ACCOUNT_TYPE_LIGHT.equals(req.getAccountType())) {
            CouponMarket couponMarket = buildLendCouponMarket(req, lendMatchBo);
            lendInfo.setCouponMarket(couponMarket);
            log.debug("借款3.0轻资产-第一步接口-营销优惠券:{}", JSON.toJSONString(couponMarket));
        }

        //客户端埋点
        String trackName = buildLightTrackName(bizType);
        lendInfo.setTrackName(trackName);
        //缓存轻资产标识，试算环节会通过此标识来判断是否路由
        cacheService.cacheLightAssetBankLend(loanLifeToken, true);
        cacheService.cacheAccountType(loanLifeToken, req.getAccountType());
        cacheService.cacheBizType(loanLifeToken, bizType);
        //轻资产资方卡片
        BankLightBorrowInfo bankLightBorrowInfo = banksInfoManage(lendV5Flag, lendMatchBo, bizType, req.getUid(), lightLendPageConfig, loanLifeToken);
        // 借款5.0排序
        if (BooleanUtils.isTrue(lendV5Flag)){
            List<BankLightBorrowInfo.BankInfo> banksInfo = bankLightBorrowInfo.getBanksInfo();
            bankLightBorrowInfo.setBanksInfo(sortBanks(banksInfo));
        }

        // 初始化轻资产试算历史（排序后初始化，确保顺序与客户端一致）
        cacheService.initLightAssetTrialHistory(loanLifeToken, req.getUid(), bankLightBorrowInfo);

        lendInfo.setBankBorrowInfo(bankLightBorrowInfo);
        lendInfo.setLoanTyingSwitch(configs.getLoanTyingSwitch());
        lendInfo.setVipMemberCallOnTrialSwitch(1 == configs.getVipMemberCallOnTrialSwitch());
        return lendInfo;
    }

    /**
     * 对银行信息列表进行排序。
     * 排序规则首先依据是否为默认银行，其次是银行是否可用。
     * 默认银行优先级最高，然后是可用银行优先于不可用银行。
     *
     * @param bankInfoResult 银行信息列表，待排序。
     * @return 排序后的银行信息列表。
     */
    public List<BankLightBorrowInfo.BankInfo> sortBanks(List<BankLightBorrowInfo.BankInfo> bankInfoResult) {
        // 使用三路比较器来处理排序逻辑
        Comparator<BankLightBorrowInfo.BankInfo> sortBySelectedThenEnabled = Comparator
                // 选中的排在前面
                .comparingInt((BankLightBorrowInfo.BankInfo bi) -> bi.isDefaultBank() ? 1 : 0)
                // 未选中的，可用的排在不可用的前面
                .thenComparingInt(bi -> bi.isEnable() ? 1 : 0).reversed();
        return bankInfoResult.stream()
                .sorted(sortBySelectedThenEnabled)
                .collect(Collectors.toList());
    }

    /**
     * 借款第一步营销位
     *
     * @param req
     * @param lendMatchBo
     * @return
     */
    public CouponMarket buildLendCouponMarket(TryLendV2Req req, LendMatchBo lendMatchBo) {
        //根据标签灰度过滤
        if (needShowLightLendCouponMarket(req.getUid())) {
            return null;
        }

        BankInfoBo bankInfoBo;
        StageBo chooseStage;
        List<BankInfoBo> banksInfo = lendMatchBo.getBanksInfo();

        //返回的轻资产资方全是不可用，取第一个资方的对客拒绝原因抛出对客异常
        boolean allFalse = banksInfo.stream().anyMatch(BankInfoBo::isEnable);
        if (!allFalse) {
            throw new CjjClientException(ErrorResponseConstants.LIGHT_LEND_COUPON_MARKET, banksInfo.get(0).getRefuseReason());
        }


        //借款第一步首页卡片进来资方为空，特定资方卡片进来有资方。试算有资方。
        if (StringUtils.isNotEmpty(req.getAssetBank())) {
            bankInfoBo = banksInfo.stream().filter(bankInfo -> req.getAssetBank().equals(bankInfo.getBank())).findFirst().orElse(null);
            if (bankInfoBo == null) {
                return null;
            }
            if (!bankInfoBo.isEnable() || CollectionUtils.isEmpty(bankInfoBo.getStageBos())) {
                return null;
            }

            chooseStage = bankInfoBo.getStageBos().stream().filter(stageBo -> BooleanUtils.isTrue(stageBo.isEnable()))
                    .sorted(Comparator.comparing(StageBo::getStage).reversed())
                    .collect(Collectors.toList()).get(0);
        } else {
            Optional<BankInfoBo> first = banksInfo.stream().filter(BankInfoBo::isEnable).findFirst();
            if (!first.isPresent()) {
                return null;
            }
            bankInfoBo = first.get();
            chooseStage = bankInfoBo.getStageBos().stream().filter(stageBo -> BooleanUtils.isTrue(stageBo.isEnable()))
                    .sorted(Comparator.comparing(StageBo::getStage).reversed())
                    .collect(Collectors.toList()).get(0);
        }

        //借款第一步，无lendAmount
        CouponLevelInfoConfig lightLendMarketingConfigs = configs.getLightLendMarketingConfigs();
        CouponLevelInfoConfig.CouponLevelInfo tryLend = lightLendMarketingConfigs.getTryLend();
        return CouponMarket.builder().lendAmount(LendAmountUtils.floorBai(bankInfoBo.getAvailableLimit())).stage(chooseStage.getStage()).message(tryLend.getMessage()).buttonText(tryLend.getButtonName()).build();
    }


    public boolean needShowLightLendCouponMarket(String uid) {
        if (1 == configs.getLendCouponMarketMockConfig()) {
            return false;
        }

        List<String> lendCouponMarkets = configs.getLightLendCouponMarketConfig();
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(lendCouponMarkets)) {
            for (String key : lendCouponMarkets) {
                if (magicQueryInvokeService.lendCouponUserTagsByMagic(uid, key)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 轻资产资方卡片
     *
     * @param lendV5Flag  借款5.0标识
     * @param lendMatchBo 路由返回信息
     * @param bizType     业务类型
     * @param uid         uid
     * @return BankLightBorrowInfo 资方卡片信息
     */
    private BankLightBorrowInfo banksInfoManage(Boolean lendV5Flag, LendMatchBo lendMatchBo, String bizType, String uid, Map<String, String> lightLendPageConfig,String loanLifeToken) { // NOSONAR 注释
        //获取默认资金包
        String bank = lendMatchBo.getAssetBank();
        String assetId = lendMatchBo.getAssetProductId();

        //最小金额单位配置
        Integer minAmountUnit = loanAmountService.buildAmountUnit(loanLifeToken,bizType);
        List<BankLightBorrowInfo.BankInfo> bankInfoResult = Lists.newArrayList();

        Optional.ofNullable(lendMatchBo.getBanksInfo()).map(bankInfoList -> {
            bankInfoList.stream().map(bankInfo -> {
                BankLightBorrowInfo.BankInfo resultBank = new BankLightBorrowInfo.BankInfo();
                resultBank.setDefaultBank(buildDefaultBank(bank, assetId, bankInfo));
                resultBank.setLightOfBankAndAssetId(bankInfo.getBank() + "#" + bankInfo.getAssetId());
                resultBank.setBank(bankInfo.getBank());
                resultBank.setCornerMark(bankInfo.getCornerMark());
                resultBank.setConfirmInfo(buildConfirmInfo(bankInfo.getRefuseReason(), bankInfo.getStatus()));
                resultBank.setMinUnit(minAmountUnit);
                resultBank.setTitle(lightLendPageConfig.get("lightBankTitle"));
                resultBank.setApplying(BankStatusEnum.AUDITING.name().equals(bankInfo.getStatus()));
                resultBank.setEnable(bankInfo.isEnable());
                resultBank.setAvailableAmount(LendAmountUtils.floorBai(bankInfo.getAvailableLimit()));
                resultBank.setShowCardAmount(LendAmountUtils.floorYuan(bankInfo.getAvailableLimit()));
                resultBank.setAnnualFeeRate(bankInfo.getAnnualFeeRate());
                resultBank.setRepayPlanWay(bankInfo.getRepayPlanWay());
                resultBank.setBankName(assetBankConfigService.getDisplayNameToGuest(bankInfo.getBank(), bankInfo.getAssetId()));
                //分期列表
                if (CollectionUtils.isNotEmpty(bankInfo.getStageBos())) {
                    resultBank.setStageInfo(buildLightStageInfo(bankInfo.getStageBos(), lightLendPageConfig));
                }
                //还款方式
                resultBank.setRepayPlanLightInfo(buildRepayPlanLightInfo(bankInfo.getRepayType(), lightLendPageConfig));
                //金额上下限&借款金额下方提示&推荐借款金额:借款键盘上方的猜您会借
                buildAmountAndTips(lendV5Flag, uid, bizType, bankInfo.getMinLoanAmount(), queryDefaultStageMaxAmount(bankInfo), resultBank,loanLifeToken);
                // 借款5.0 构建资方名称
                buildAssetBankName(lendV5Flag, bankInfo.getBank(), bankInfo.getAssetId(), loanLifeToken, resultBank);
                bankInfoResult.add(resultBank);
                return bankInfoResult;
            }).collect(Collectors.toList());
            return bankInfoResult;
        });

        // 借款5.0排序

        //所有资方可用额度之和
        Integer totalAmount = bankInfoResult.stream().mapToInt(BankLightBorrowInfo.BankInfo::getShowCardAmount).sum();
        String title = buildTitle(bankInfoResult, lendV5Flag, lightLendPageConfig, totalAmount);
        boolean appLayout = Y.equals(lendMatchBo.getAppLayout());
        return BankLightBorrowInfo.builder().banksInfo(bankInfoResult).title(title).appLayout(appLayout).build();
    }






    /**
     * 获取默认分期的最大可借金额
     *
     * @param bankInfo 轻资产资方列表
     * @return Integer 最大可借金额
     */
    private Integer queryDefaultStageMaxAmount(BankInfoBo bankInfo){
        // 获取银行信息中的分期信息列表
        List<StageBo> stageBos = bankInfo.getStageBos();
        // 如果分期信息列表为空，直接返回可用额度
        if (CollectionUtils.isEmpty(stageBos)){
            return bankInfo.getAvailableLimit();
        }
        // 从分期信息列表中筛选出默认分期，如果不存在则返回null
        StageBo stageBo = stageBos.stream().filter(x -> BooleanUtils.isTrue(x.isDefaultStage())).findFirst().orElse(null);
        // 如果找不到默认分期，同样返回可用额度
        if (null == stageBo){
            return bankInfo.getAvailableLimit();
        }
        // 如果找到默认分期，返回该分期的最大可借款金额
       return stageBo.getMax();
    }



    /**
     * 组装分期
     *
     * @param stageBos 对应资方的分期列表
     * @return StageInfo 分期信息
     */
    private StageInfo buildLightStageInfo(List<StageBo> stageBos, Map<String, String> lightLendPageConfig) {
        // 过滤不支持的期数
        List<StageBo> stageBoV2s = stageBos.stream().filter(stageBo -> {
            // 期数不可用
            if (!stageBo.isEnable()) {
                return false;
            }
            return true;
        }).collect(Collectors.toList());
        // 可用最大分期
        Integer maxEnableStage = stageBoV2s.stream().mapToInt(StageBo::getStage).max().orElse(0);
        // 如果默认分期为 0 (无可用默认分期),重置默认分期
        Integer defaultStage = stageBoV2s.stream().filter(StageBo::isDefaultStage).mapToInt(StageBo::getStage).findFirst().orElse(0);
        if (defaultStage == 0) {
            defaultStage = maxEnableStage;
        }
        List<StageInfo.StageDetail> stageDetails = Lists.newArrayList();
        StageInfo stageInfo = new StageInfo();
        for (StageBo stageBo : stageBoV2s) {
            Integer currentStage = stageBo.getStage();
            StageInfo.StageDetail stageDetail = StageInfo.StageDetail.builder()
                    .text(String.format(STAGE_TEXT, currentStage))
                    .defaultFlag(defaultStage.equals(currentStage))
                    .enable(stageBo.isEnable())
                    .key(currentStage)
                    .build();
            stageDetails.add(stageDetail);
        }
        stageInfo.setStageList(stageDetails);
        stageInfo.setStageKey(lightLendPageConfig.get("stageKey"));
        return stageInfo;

    }

    /**
     * 借款第一步 获取还款方式列表
     *
     * @param repayType 对应资方的还款方式
     * @return repayPlanLightInfo 还款方式列表
     */
    public RepayPlanLightInfo buildRepayPlanLightInfo(String repayType, Map<String, String> lightLendPageConfig) {
        RepayPlanLightInfo repayPlanLightInfo = new RepayPlanLightInfo();
        RepayPlanLightInfo.RepaymentMethodLightInfo repaymentMethodLightInfo = new RepayPlanLightInfo.RepaymentMethodLightInfo();
        List<RepayPlanLightInfo.RepaymentMethodLightInfo> repaymentMethodLightList = Lists.newArrayList();
        repaymentMethodLightInfo.setTitle("PLAN_REPAY".equals(repayType) ? "分期还款" : "");
        repaymentMethodLightInfo.setRepaymentWayType(repayType);
        repaymentMethodLightInfo.setDefaultSelected(true);
        repaymentMethodLightList.add(repaymentMethodLightInfo);
        repayPlanLightInfo.setRepayPlanKey(lightLendPageConfig.get("repayPlanKey"));
        repayPlanLightInfo.setRepaymentMethodLightList(repaymentMethodLightList);
        return repayPlanLightInfo;
    }

    private void buildAmountAndTips(Boolean lendV5Flag, String uid, String bizType, Integer minLend, Integer maxLend, BankLightBorrowInfo.BankInfo resultBank,String loanLifeToken) {
        //状态是不可用的资方，不会返回minLend
        if (null == minLend || minLend == 0) {
            minLend = 50000;
        }
        //新借款单位
        Integer minAmountUnit = loanAmountService.buildAmountUnit(loanLifeToken,bizType);
        //金额上下限
        LendRouteResolver.MaxMinAmount maxMinAmount = lendRouteResolver.obtainMaxMinAmount(minLend, maxLend,minAmountUnit);
        resultBank.setMaxAmount(LendAmountUtils.floorBai(maxMinAmount.getMaxAmount()));
        resultBank.setMinAmount(LendAmountUtils.floorBai(maxMinAmount.getMinAmount()));
        //借款金额下方提示
        Map<String, LendTipInfo> lendTipInfoMap = lendRouteResolver.buildLendTipInfo(lendV5Flag, uid, bizType, maxMinAmount.getMinAmountUnitStr(), maxMinAmount.getMaxAmountStr(), maxMinAmount.getMinAmountStr());
        resultBank.setLendTipMarkdownMap(lendTipInfoMap);
        //推荐借款金额:借款键盘上方的猜您会借
        RecommendAmountInfo recommendAmountInfo = lendRouteResolver.buildRecommendAmountInfo(bizType, minLend, maxLend,loanLifeToken);
        resultBank.setRecommendAmountInfo(recommendAmountInfo);
    }

    private ConfirmInfo buildConfirmInfo(String message, String status) {
        if (BankStatusEnum.AUDITING.name().equals(status)) {
            message = "有借款正在审核中，暂不支持借款";
        }
        if (BankStatusEnum.REFUSE.name().equals(status) && StringUtil.isNullOrEmpty(message)) {
            message = "当前资方暂不可用，请选择其他资方借款";
        }
        if (BankStatusEnum.REFUSE.name().equals(status) && StringUtil.isNotEmpty(message)) {
            ConfirmInfo.PositiveInfo positiveInfo = new ConfirmInfo.PositiveInfo();
            positiveInfo.setText("立即申请");
            positiveInfo.setUrl(cmsLightLendService.buildUrl(false, null, null, null));
            ConfirmInfo.NegativeInfo negativeInfo = new ConfirmInfo.NegativeInfo();
            negativeInfo.setText("取消");
            negativeInfo.setUrl(null);
            return ConfirmInfo.builder().message(message).positiveInfo(positiveInfo).negativeInfo(negativeInfo).build();
        }
        if (StringUtil.isNullOrEmpty(message)) {
            return null;
        }
        ConfirmInfo.PositiveInfo positiveInfo = new ConfirmInfo.PositiveInfo();
        positiveInfo.setText("我知道了");
        positiveInfo.setUrl(null);
        return ConfirmInfo.builder().message(message).positiveInfo(positiveInfo).build();

    }

    public boolean buildDefaultBank(String bank, String assetId, BankInfoBo bankInfoBo) {
        if (bank.equals(bankInfoBo.getBank()) && assetId.equals(bankInfoBo.getAssetId())) {
            return true;
        }
        return false;
    }

    /**
     * 轻资产重构-获取客户端埋点
     *
     * @param bizType 业务类型
     * @return trackName 埋点
     */
    public String buildLightTrackName(String bizType) {
        Map<String, String> trackNameBizTypeMap = configs.getTrackNameBizType();
        bizType = trackNameBizTypeMap.get(bizType) == null ? "" : trackNameBizTypeMap.get(bizType);
        return bizType + "V3_轻资产";
    }

    /**
     * 获取所有可用轻资产资方
     */
    public List<String> getAllLightBanks(LendMatchResponse lendRoute) {
        List<String> banks = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(lendRoute.getBanksInfo())) {
            banks = lendRoute.getBanksInfo().stream().filter(x -> BooleanUtils.isTrue(x.isEnable())).map(cn.caijiajia.lendfacade.common.bo.BankInfoBo::getBank).collect(Collectors.toList());
        }
        return banks;
    }

    /**
     * 根据bank获取LE返回的具体的轻资产资方信息
     */
    public cn.caijiajia.lendfacade.common.bo.BankInfoBo getBankInfoByBank(LendMatchResponse lendRoute, String bank) {
        if (CollectionUtils.isNotEmpty(lendRoute.getBanksInfo())) {
            return lendRoute.getBanksInfo().stream().filter(x -> bank.equals(x.getBank())).findFirst().orElse(null);
        }
        return null;
    }

    /**
     * 根据bank获取LE返回的具体的轻资产资方信息（新撮合）
     */
    public cn.caijiajia.lendengine.common.bo.BankInfoBo getBankInfoByBankV2(LendMatchV2Resp lendMatchV2Resp,String bank) {
        if (null != lendMatchV2Resp && null != lendMatchV2Resp.getLightLendInfo() && CollectionUtils.isNotEmpty(lendMatchV2Resp.getLightLendInfo().getBanksInfo())){
            if (StringUtil.isNullOrEmpty(bank)){
                return lendMatchV2Resp.getLightLendInfo().getBanksInfo().stream().filter(x -> lendMatchV2Resp.getLightLendInfo().getAssetBank().equals(x.getBank())).findFirst().orElse(null);
            }
            return lendMatchV2Resp.getLightLendInfo().getBanksInfo().stream().filter(x -> bank.equals(x.getBank())).findFirst().orElse(null);
        }
        return null;
    }

    /**
     * 获取所有可用轻资产资方（新撮合）
     */
    public List<String> getAllLightBanksV2(LendMatchV2Resp lendMatchV2Resp) {
        List<String> banks = Lists.newArrayList();
        if (null != lendMatchV2Resp && null != lendMatchV2Resp.getLightLendInfo() && CollectionUtils.isNotEmpty(lendMatchV2Resp.getLightLendInfo().getBanksInfo())){
            banks = lendMatchV2Resp.getLightLendInfo().getBanksInfo().stream().filter(x -> BooleanUtils.isTrue(x.isEnable())).map(cn.caijiajia.lendengine.common.bo.BankInfoBo::getBank).collect(Collectors.toList());
        }
        return banks;
    }

    /**
     * 根据传入的参数构建资产方名称。
     * 此方法主要用于处理资方名称的显示问题，根据不同的条件从不同的来源获取资产ID，并设置到结果对象中。
     * 如果不满足条件，则直接返回，不进行任何操作。
     *
     * @param lendV5Flag    标志位，决定是否使用V5版本的逻辑。
     * @param assetBank     资产方代码。
     * @param assetId       资产ID。
     * @param loanLifeToken 令牌，用于获取缓存中的资产ID。
     * @param resultBank    结果对象，用于存储构建后的资方名称。
     */
    public void buildAssetBankName(Boolean lendV5Flag, String assetBank, String assetId,
                                    String loanLifeToken, BankLightBorrowInfo.BankInfo resultBank) {
        try {
            // 如果不使用V5版本的逻辑，则直接返回。
            if (BooleanUtils.isNotTrue(lendV5Flag)) {
                return;
            }
            if (StringUtil.isNullOrEmpty(assetId)) {
                assetBank = cacheService.getAssetBank(loanLifeToken);
                assetId = cacheService.getAssetProductId(loanLifeToken);
            }
            resultBank.setFixedTipMarkdown(assetBankConfigService.getDisplayNameToGuest(assetBank, assetId));
        } catch (Exception e) {
            // 捕获异常，并记录日志。
            log.warn("轻资产构建资方名称异常: 流水-{}", loanLifeToken, e);
        }
    }

    /**
     * 根据配置信息和借款金额构建页面标题。
     * <p>
     * 此方法用于决定显示哪个版本的标题，基于lendV5Flag的值以及可用的配置信息。
     * 如果是V5版本，则使用升级后的配置；否则，使用传统的配置。
     * 如果没有任何配置可用，则返回一个默认的标题。
     *
     * @param bankInfoResult      资方列表
     * @param lendV5Flag          指示是否使用V5版本的布尔值。
     * @param lightLendPageConfig 传统版本的页面配置。
     * @param totalAmount         总借款金额
     * @return 根据配置和借款金额生成的页面标题。
     */
    private String buildTitle(List<BankLightBorrowInfo.BankInfo> bankInfoResult, Boolean lendV5Flag, Map<String, String> lightLendPageConfig, Integer totalAmount) {
        // 根据lendV5Flag选择配置
        if (BooleanUtils.isTrue(lendV5Flag)) {
            Map<String, String> config = upgradeConfigs.getLightLendV5PageConfig();
            return String.format(config.get("comment"), totalAmount / 100, bankInfoResult.size());
        }
        return formatComment(lightLendPageConfig, totalAmount);
    }

    /**
     * 根据配置格式化标题
     * <p>
     * 此方法通过使用传入的配置映射来格式化评论文本。配置映射中应包含一个键为“comment”的条目，
     * 其值为评论的格式字符串，该字符串使用占位符来指示插入的地方。
     *
     * @param config      包含评论格式的映射。必须包含键为"comment"的条目。
     * @param totalAmount 总金额，用于计算评论中插入的值。金额被除以100，以适应格式化的需要。
     * @return 格式化后的标题
     */
    private String formatComment(Map<String, String> config, Integer totalAmount) {
        return String.format(config.get("comment"), totalAmount / 100);
    }

}
