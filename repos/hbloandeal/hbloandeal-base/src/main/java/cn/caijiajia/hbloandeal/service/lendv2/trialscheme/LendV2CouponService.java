package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.couponfront.common.constant.enums.UseCouponBusinessTypeEnum;
import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.CouponBuildInfo;
import cn.caijiajia.hbloandeal.bo.configs.H5LendPageConfig;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.lend.v2.common.CouponDto;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.component.transfer.CouponFrontListResp2CouponListTransfer;
import cn.caijiajia.hbloandeal.service.lendv4.trialScheme.LendCouponManage;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.feignclient.LECouponFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * LendVCouponService - 借款2.0优惠券服务类，处理优惠券相关的行为；
 *
 * @author: huang_jiangling
 * @date: 2019/11/13
 **/
@Slf4j
@Component
public class LendV2CouponService {
    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private LendCouponManage lendCouponManage;

    @Autowired
    private LECouponFeignClient leCouponFeignClient;

    @Autowired
    private CouponFrontListResp2CouponListTransfer couponFrontListResp2CouponListTransfer;

    @Autowired
    private LendUpgradeConfigs lendUpgradeConfigs;

    @Autowired
    private VipAutoCouponService vipAutoCouponService;

    @Autowired
    private LendV3CouponService v3CouponService;

    private static final String ZERO = "0";

    /**
     * 根据试用方案获取优惠券详情信息。
     * 此方法用于根据传入的试用方案和相关配置，构建并返回优惠券的信息。
     * 它支持优惠券系统的升级迭代，可以通过配置切换不同的优惠券生成逻辑。
     *
     * @param trialSchemeV2Req 试用方案请求对象，包含试用方案的相关信息。
     * @param bizType          业务类型标识，用于区分不同业务场景下的优惠券配置。
     * @param assetBank        资产方标识，用于区分不同资产方的优惠券。
     * @param assetProductId   资产产品标识，用于更精确地定位资产产品相关的优惠券。
     * @param tryLendV2Info    尝试借款的信息对象，可能包含与借款相关的优惠券信息。
     * @return 返回优惠券构建信息对象，其中包含优惠券的展示信息和详细列表。
     */
    public CouponBuildInfo obtainCouponDetailBoV2(TrialSchemeV2Req trialSchemeV2Req, String bizType, String assetBank, String assetProductId, TryLendV2Info tryLendV2Info) {
        // 借款5.0走新样式
        if (BooleanUtils.isTrue(trialSchemeV2Req.getLendV5Flag())) {
            return v3CouponService.couponLendV3(trialSchemeV2Req, bizType, assetBank, assetProductId, tryLendV2Info);
        }
        // 优惠券升级一期
        if (1 == configs.getCouponUpgradeGrayConfig()) {
            // 优惠券升级三期
            if (1 == lendUpgradeConfigs.getCouponUpgradeGrayConfigV3()) {
                return v3CouponService.couponLendV3(trialSchemeV2Req, bizType, assetBank, assetProductId, tryLendV2Info);
            }
            return lendCouponManage.couponLend(trialSchemeV2Req, bizType, assetBank, assetProductId, tryLendV2Info);
        }
        CouponBuildInfo couponBuildInfo = new CouponBuildInfo();
        String couponId = trialSchemeV2Req.getCouponId();

        // 获取优惠券列表；
        List<CouponBo> couponBoList = obtainCouponListV2(trialSchemeV2Req, couponId, tryLendV2Info, couponBuildInfo, bizType, assetBank, assetProductId);
        // 没有优惠券列表，直接返回；
        if (CollectionUtils.isEmpty(couponBoList)) {
            //是否是H5借款
            if (1 == configs.getH5LendGraySwitchConfig()) {
                LendV2PageBo lendV2PageBo = Optional.ofNullable(configs.getLendV2PageConfig()).map(e -> e.get(bizType)).orElse(new LendV2PageBo());
                H5LendPageConfig h5LendConfig = configs.getH5LendConfig();
                CouponDto couponDto = CouponDto.builder()
                        .couponKey(lendV2PageBo.getCouponKey())
                        .couponNotice(lendV2PageBo.getCouponNotice())
                        .couponItem(StringUtil.isNullOrEmpty(h5LendConfig.getH5couponItem()) ? "暂无优惠券" : h5LendConfig.getH5couponItem())
                        .couponBoList(null)
                        .build();
                couponBuildInfo.setCouponDto(couponDto);
                return couponBuildInfo;
            }
            return null;
        }

        // 获取优惠券展示信息；
        String couponItem = obtainCouponItemV2(couponBoList, trialSchemeV2Req);

        // 返回数据；
        LendV2PageBo lendV2PageBo = Optional.ofNullable(configs.getLendV2PageConfig()).map(e -> e.get(bizType)).orElse(new LendV2PageBo());
        CouponDto couponDto = CouponDto.builder()
                .couponKey(lendV2PageBo.getCouponKey())
                .couponNotice(lendV2PageBo.getCouponNotice())
                .couponItem(couponItem)
                .couponBoList(couponBoList)
                .build();
        couponBuildInfo.setCouponDto(couponDto);
        return couponBuildInfo;
    }


    /**
     * 获取优惠券列表并进行数据转换；
     *
     * @param tryLendV2Info
     * @param bizType
     * @param assetBank
     * @param assetProductId
     * @return 返回List<CouponBo>；
     */
    public List<CouponBo> obtainCouponListV2(TrialSchemeV2Req trialSchemeV2Req, String couponId, TryLendV2Info tryLendV2Info, CouponBuildInfo couponBuildInfo, String bizType, String assetBank, String assetProductId) {
        List<CouponInfoVo> couponInfoVos = requestCouponFrontList(trialSchemeV2Req.getUid(), bizType, assetBank, assetProductId, trialSchemeV2Req.getStage(), trialSchemeV2Req.getLendAmount(), tryLendV2Info.getAvailableMaxLend(), tryLendV2Info.getProductCd(), trialSchemeV2Req.getRepaymentWayType(), trialSchemeV2Req.getLoanLifeToken(),trialSchemeV2Req.getHasSelectedEquity());

        //类型转换
        List<CouponBo> couponBoList = couponFrontListResp2CouponListTransfer.transfer(couponInfoVos, trialSchemeV2Req.getStage(), trialSchemeV2Req.getLendAmount(), tryLendV2Info.getAvailableMaxLend());
        if (CollectionUtils.isEmpty(couponBoList)) {
            couponBuildInfo.setCouponInfoVos(null);
            return couponBoList;
        } else {
            // 下游返回的优惠券列表是经过排序了的，所以这里直接取第一张打上最大优惠标识
            couponBoList.get(0).setMaximumDiscount(true);
            couponBuildInfo.setCouponInfoVos(couponInfoVos);
        }
        if (1 == configs.getVipTrialSchemeUseCoupon() && BooleanUtils.isTrue(trialSchemeV2Req.getHasSelectedVip())) {
            // REQ-34460 委托VipAutoCouponService执行增强的自动用券逻辑
            vipAutoCouponService.selectVipBestCoupon(trialSchemeV2Req, couponBoList, couponId);
        } else if (isSetCouponId(trialSchemeV2Req)) {
            //帮用户选择最优券，改变试算入参couponId
            selectCouponId(trialSchemeV2Req, couponBoList, couponId);
        }

        // 勾选优惠券；
        for (CouponBo each : couponBoList) {
            each.setSelected(each.isEffective() && StringUtils.equals(trialSchemeV2Req.getCouponId(), each.getCouponId()));
        }

        return couponBoList;
    }

    /**
     * 会员勾选时帮用户勾选最优会员券
     *
     * @param req          试算参数
     * @param couponBoList 获取到的优惠券列表
     */
    private void selectVipBestCoupon(TrialSchemeV2Req req, List<CouponBo> couponBoList, String couponId) {
        try {

            // 获取当前是否有可用的会员优惠券，如果没有则直接返回
            List<CouponBo> vipCoupons = couponBoList.stream().filter(coupon -> HbLoandealConstants.CAMPAIGN_CODE_VIP_SHIP.equals(coupon.getCampaignCode()) && BooleanUtils.isTrue(coupon.isEffective())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(vipCoupons)) {
                return;
            }

            // 会员券排序
            List<CouponBo> sortedVipCoupons = vipCoupons.stream()
                    .sorted(Comparator
                            .comparing((CouponBo coupon) -> StringUtils.isBlank(coupon.getDiscountAmount()) ? 0 : Integer.parseInt(coupon.getDiscountAmount()), Comparator.reverseOrder()) // 按优惠金额倒序
                            .thenComparing(CouponBo::getEffectiveFrom, Comparator.reverseOrder())  // 按生效时间倒序
                    )
                    .collect(Collectors.toList());

            // 如果当前流程没有带券试算，则帮用户选择最优会员券
            CouponBo bestVipCoupon = sortedVipCoupons.get(0);
            if (StringUtils.isBlank(couponId)) {
                req.setCouponId(bestVipCoupon.getCouponId());
            } else {
                // 获取当前勾选的优惠券券信息
                CouponBo currCoupon = couponBoList.stream().filter(couponBo -> StringUtils.equals(couponBo.getCouponId(), couponId) && BooleanUtils.isTrue(couponBo.isEffective())).findFirst().orElse(null);
                if (Objects.isNull(currCoupon)) {
                    req.setCouponId(bestVipCoupon.getCouponId());
                } else {
                    // 判断优惠金额，如果当前选的优惠金额大于会员券，则用当前券，否则用会员券
                    int bestVipCouponDiscount = StringUtils.isNotBlank(bestVipCoupon.getDiscountAmount()) ? Integer.parseInt(bestVipCoupon.getDiscountAmount()) : 0;
                    int currCouponDiscount = StringUtils.isNotBlank(currCoupon.getDiscountAmount()) ? Integer.parseInt(currCoupon.getDiscountAmount()) : 0;
                    if (currCouponDiscount < bestVipCouponDiscount) {
                        req.setCouponId(bestVipCoupon.getCouponId());
                    }
                }
            }
        } catch (Exception e) {
            log.error("会员勾选时帮用户勾选最优会员券处理异常,{}", JSON.toJSONString(req), e);
        }
    }


    /**
     * 帮用户选择最优券，改变试算入参couponId
     *
     * @param trialSchemeV2Req 试算入参请求
     * @param couponBoList     couponFront返回的优惠券列表
     * @param couponId         客户端入参优惠券id
     */
    private void selectCouponId(TrialSchemeV2Req trialSchemeV2Req, List<CouponBo> couponBoList, String couponId) {
        //第一个可用的优惠券；
        Optional<cn.caijiajia.hbloandeal.common.bo.CouponBo> firstEffectiveCoupon = couponBoList.stream().filter(cn.caijiajia.hbloandeal.common.bo.CouponBo::isEffective).findFirst();

        // 勾选了会员栏位，直接帮用户选择最优券
        if (BooleanUtils.isTrue(trialSchemeV2Req.getSelectVipProduct()) && BooleanUtils.isTrue(trialSchemeV2Req.getShowRepayVipItem())) {
            setCouponId(firstEffectiveCoupon, trialSchemeV2Req);
            return;
        }

        // 当useCoupon为true且couponId为空或者为0，使用第一个作为默认优惠券；
        if (Objects.nonNull(trialSchemeV2Req.getUseCoupon()) && trialSchemeV2Req.getUseCoupon() && (StringUtils.isEmpty(couponId) || ZERO.equals(couponId))) {
            setCouponId(firstEffectiveCoupon, trialSchemeV2Req);
        } else if (Objects.nonNull(trialSchemeV2Req.getUseCoupon()) && trialSchemeV2Req.getUseCoupon()) {
            //是否需要帮用户选择最优券
            boolean couponIdChoice = couponIdChoice(cacheService.getCouponId(trialSchemeV2Req.getLoanLifeToken()), couponId, couponBoList);
            if (couponIdChoice) {
                setCouponId(firstEffectiveCoupon, trialSchemeV2Req);
            }
        }
    }

    /**
     * 是否需要帮用户选择优惠券，包含第一次选择
     *
     * @param req 试算入参请求
     * @return 是否需要帮用户选择优惠券
     */
    private boolean isSetCouponId(TrialSchemeV2Req req) {
        // 借款营销优惠券栏位触发试算,需要帮用户选择最优券
        if (req.getScene() != null && LendSchemeSceneEnum.LEND_COUPON_MARKET.name().equals(req.getScene().name())) {
            return true;
        }

        // 极速借款需要帮用户选择最优券
        if (req.getScene() != null && LendSchemeSceneEnum.isConvenientLend(req.getScene().name())) {
            return true;
        }

        // 会员试算需要帮用户选择最优券
        if (BooleanUtils.isTrue(req.getSelectVipProduct()) && BooleanUtils.isTrue(req.getShowRepayVipItem())) {
            return true;
        }

        return false;
    }


    /**
     * @param routeCouponId 上次试算缓存的优惠券id
     * @param couponId      本次试算优惠券id
     * @param couponBoList  优惠券列表
     * @return 用户选择的优惠券不可用或本次非用户主动选择优惠券
     */
    private boolean couponIdChoice(String routeCouponId, String couponId, List<cn.caijiajia.hbloandeal.common.bo.CouponBo> couponBoList) {
        if (routeCouponId == null && couponId == null) {
            return true;
        }

        if (org.apache.commons.lang3.StringUtils.equals(couponId, routeCouponId)) {
            return true;
        }

        Optional<cn.caijiajia.hbloandeal.common.bo.CouponBo> firstMatchCoupon = couponBoList.stream().filter(cn.caijiajia.hbloandeal.common.bo.CouponBo::isEffective).filter(e -> org.apache.commons.lang3.StringUtils.equals(e.getCouponId(), couponId)).findFirst();
        return !firstMatchCoupon.isPresent();
    }

    public void setCouponId(Optional<cn.caijiajia.hbloandeal.common.bo.CouponBo> firstEffectiveCoupon, TrialSchemeV2Req req) {
        if (firstEffectiveCoupon.isPresent()) {
            req.setCouponId(firstEffectiveCoupon.get().getCouponId());
            log.info("第一次试算获取到的couponId：{},uid:{}", firstEffectiveCoupon.get().getCouponId(), ParameterThreadLocal.getUid());
        } else {
            req.setCouponId(null);
            log.info("置空couponId,uid:{}", ParameterThreadLocal.getUid());
        }
    }

    /**
     * 获取优惠券展示信息；
     * 1，展示的金额，来自于lendEngine的试算接口；
     *
     * @param couponBoList     优惠券列表；
     * @param trialSchemeV2Req
     * @return 返回优惠券展示信息；
     */
    private String obtainCouponItemV2(List<CouponBo> couponBoList, TrialSchemeV2Req trialSchemeV2Req) {
        // 获取优惠总金额；
        Integer actualReductionByCoupon = 0;
        Optional<CouponBo> first = couponBoList.stream().filter(couponBo -> couponBo.getCouponId().equals(trialSchemeV2Req.getCouponId())).findFirst();
        if (first.isPresent()) {
            actualReductionByCoupon = Integer.valueOf(first.get().getDiscountAmount());
        }

        // 获取优惠券展示信息；
        if (actualReductionByCoupon > 0) {
            for (CouponBo couponBo : couponBoList) {
                if (couponBo.getSelected()) {
                    return StringUtil.colorfulTextBuild("-" + MoneyUtil.fenInteger2YuanBigDecimal(actualReductionByCoupon) + "元", "14", "FF673F", false) +
                            " " + StringUtil.colorfulTextBuild(StringUtils.isNotEmpty(couponBo.getLendPageTitle()) ? couponBo.getLendPageTitle() : couponBo.getName(), "14", "333E45", false);
                }
            }
        } else if (CollectionUtils.isNotEmpty(couponBoList)) {
            Map<String, String> lendOptimizeConfig = configs.getLendOptimizeConfig();
            if (MapUtils.isNotEmpty(lendOptimizeConfig) && AppVersionConfig.supported(AppVersionEnum.LEND_OPTIMIZE, configs) && couponBoList.stream().anyMatch(CouponBo::isEffective)) {
                return String.format(lendOptimizeConfig.get(CommonConstants.COUPON_NO_USE_CONTENT),
                        (int) couponBoList.stream().filter(CouponBo::isEffective).count());
            } else {
                return StringUtil.colorfulTextBuild("不使用优惠券", "14", "333E45", false);
            }
        }
        return "";
    }

    /**
     * 获取优惠券列表
     *
     * @param uid              用户id；
     * @param bizType          业务类型；
     * @param assetBank        资方；
     * @param assetId          产品；
     * @param stage            期数；
     * @param lendAmount       借款金额；
     * @param repaymentWayType 还款方式
     * @param productCd
     * @return CouponFront返回的优惠券列表；
     */
    public List<CouponInfoVo> requestCouponFrontList(String uid, String bizType, String assetBank, String assetId, Integer stage, Integer lendAmount, Integer maxAmount, String productCd, String repaymentWayType, String loanLifeToken, Boolean hasUsedEquity) {
        //针对product做处理
        if (StringUtil.isNotEmpty(loanLifeToken)) {
            Map<String, String> productCdMap = cacheService.queryLendMatchProductCd(loanLifeToken);
            if (MapUtils.isNotEmpty(productCdMap)) {
                String cacheProductCd = productCdMap.get(repaymentWayType);
                if (StringUtil.isNotEmpty(cacheProductCd)) {
                    productCd = cacheProductCd;
                }
            }
        }
        List<CouponInfoBo> couponInfoBoList = leCouponFeignClient.availableCouponFilter(cn.caijiajia.lendengine.common.req.CouponFilterReq.builder()
                .uid(uid)
                .businessType(bizType)
                .bizType(UseCouponBusinessTypeEnum.HB_PAY.name())
                .transAmount(lendAmount)
                .transStage(stage)
                .assetBank(assetBank)
                .assetProductId(assetId)
                .type(configs.getCouponListCouponTypes())
                .maxAmount(maxAmount)
                .repaymentWayType(repaymentWayType)
                .productCd(productCd)
                .loanLifeToken(loanLifeToken)
                .hasUsedEquity(hasUsedEquity)
                .build());
        return JSON.parseArray(JSON.toJSONString(couponInfoBoList), CouponInfoVo.class);
    }

    /**
     * 当用户选择的优惠券不可用的时候，置为空
     *
     * @param trialSchemeV2Req 拭算入参；
     * @param couponDto        实时算出来的优惠券信息
     */
    public void dealUserCouponId(TrialSchemeV2Req trialSchemeV2Req, CouponDto couponDto) {
        if (null != couponDto && CollectionUtils.isNotEmpty(couponDto.getCouponBoList())) {
            String couponId = StringUtil.isNotEmptyToString(trialSchemeV2Req.getCouponId());
            couponDto.getCouponBoList().stream().filter(x -> couponId.equals(x.getCouponId()) && BooleanUtils.isNotTrue(x.isEffective())).findFirst().ifPresent(couponBo -> trialSchemeV2Req.setCouponId(null));
        }
    }
}
