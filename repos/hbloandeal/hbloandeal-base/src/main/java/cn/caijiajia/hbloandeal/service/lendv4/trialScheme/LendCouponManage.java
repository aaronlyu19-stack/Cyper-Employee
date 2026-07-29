package cn.caijiajia.hbloandeal.service.lendv4.trialScheme;

import cn.caijiajia.hbloandeal.bo.CouponBuildInfo;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import cn.caijiajia.hbloandeal.common.bo.LendCouponFeatureHubGrayBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.lend.v2.common.CouponDto;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v4.CouponItemBo;
import cn.caijiajia.hbloandeal.lend.v4.CouponLendConfigBo;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CouponService;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 借款4.0 优惠券管理类
 *
 * @author: gyk
 **/
@Slf4j
@Service
public class LendCouponManage {

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CouponService lendV2CouponService;

    @Autowired
    private LendRateManage lendRateManage;


    /**
     * 根据试算方案和优惠券信息，构建优惠券展示信息。
     *
     * @param trialSchemeV2Req 试算方案请求对象，包含试算相关的信息。
     * @param bizType          业务类型标识，用于配置区分不同的业务场景。
     * @param assetBank        资产方标识，用于区分不同资产方的优惠券策略。
     * @param assetProductId   资产产品标识，用于更精确的优惠券匹配。
     * @param tryLendV2Info    试算信息对象，包含用户的试算结果。
     * @return 返回构建好的优惠券展示信息对象。
     */
    public CouponBuildInfo couponLend(TrialSchemeV2Req trialSchemeV2Req, String bizType, String assetBank, String assetProductId, TryLendV2Info tryLendV2Info) {
        // useCoupon 前端的赋值逻辑：只有当用户主动选择不使用优惠券的时候传的才是 false，所以会员试算永远都不可能传false，因为会员试算的发起是勾选和取消这个动作，useCoupon = false是用户主动选择不使用优惠券这个动作，这两个动作永远都不可能同时触发
        CouponBuildInfo couponBuildInfo = new CouponBuildInfo();
        // 优惠券对客话术配置
        CouponLendConfigBo couponLendConfigBo = configs.getCouponLendConfigBo();

        // 获取优惠券列表；
        List<CouponBo> couponBoList = lendV2CouponService.obtainCouponListV2(trialSchemeV2Req, trialSchemeV2Req.getCouponId(), tryLendV2Info, couponBuildInfo, bizType, assetBank, assetProductId);
        LendV2PageBo lendV2PageBo = Optional.ofNullable(configs.getLendV2PageConfig()).map(e -> e.get(bizType)).orElse(new LendV2PageBo());

        // 无优惠券场景
        if (CollectionUtils.isEmpty(couponBoList)) {
            if (hitNotShow()) {
                return null;
            }
            CouponDto couponDto = CouponDto.builder()
                    .couponKey(lendV2PageBo.getCouponKey())
                    .couponNotice(lendV2PageBo.getCouponNotice())
                    .couponItem(couponLendConfigBo.getNoCouponMessage())
                    .couponBoList(null)
                    .newStyleFlag(true)
                    .build();
            couponBuildInfo.setCouponDto(couponDto);
            return couponBuildInfo;
        }

        CouponItemBo couponItemBo = obtainCouponItem(couponBoList, trialSchemeV2Req, couponLendConfigBo, false);
        couponBoList.forEach(x -> {
            if (StringUtil.isNotEmpty(x.getDiscountAmount())) {
                x.setDiscountAmountToC(MoneyUtil.fenInteger2YuanBigDecimal(Integer.parseInt(x.getDiscountAmount())).toPlainString());
            }
        });

        // 返回数据；
        CouponDto couponDto = CouponDto.builder()
                .couponKey(lendV2PageBo.getCouponKey())
                .couponNotice(lendV2PageBo.getCouponNotice())
                .couponItem(null != couponItemBo ? couponItemBo.getCouponItem() : null)
                .discountAmount(null != couponItemBo ? couponItemBo.getDiscountAmount() : null)
                .couponBoList(couponBoList)
                .newStyleFlag(true)
                .build();
        couponBuildInfo.setCouponDto(couponDto);
        return couponBuildInfo;
    }

    /**
     * 获取优惠券展示信息；
     * 1，展示的金额，来自于lendEngine的试算接口；
     *
     * @param couponBoList     优惠券列表；
     * @param trialSchemeV2Req
     * @return 返回优惠券展示信息；
     */
    public CouponItemBo obtainCouponItem(List<CouponBo> couponBoList, TrialSchemeV2Req trialSchemeV2Req, CouponLendConfigBo couponLendConfigBo, boolean v3Gray) {
        //无可用优惠券
        boolean allNotEffective = couponBoList.stream().allMatch(x -> BooleanUtils.isNotTrue(x.isEffective()));
        if (allNotEffective) {
            return CouponItemBo.builder().couponItem(couponLendConfigBo.getNoAvailableCouponMessage()).build();
        }
        //用户主动选择不使用优惠券
        if (BooleanUtils.isNotTrue(trialSchemeV2Req.getUseCoupon())) {
            return CouponItemBo.builder().couponItem(couponLendConfigBo.getNoUseMessage()).build();
        }
        // 获取用户选择的优惠总金额；
        int actualReductionByCoupon = 0;
        Optional<CouponBo> first = couponBoList.stream().filter(couponBo -> couponBo.getCouponId().equals(trialSchemeV2Req.getCouponId())).findFirst();
        if (first.isPresent()) {
            actualReductionByCoupon = Integer.parseInt(first.get().getDiscountAmount());
        }

        // 获取优惠券展示信息；
        if (actualReductionByCoupon > 0) {
            Optional<CouponBo> select = couponBoList.stream().filter(CouponBo::getSelected).findFirst();
            if (select.isPresent()) {
                CouponBo couponBo = select.get();
                if (BooleanUtils.isTrue(couponBo.isMaximumDiscount())) {
                    return CouponItemBo.builder().couponItem(couponLendConfigBo.getBestDiscountsMessage())
                            .discountAmount(MoneyUtil.fenInteger2YuanBigDecimal(actualReductionByCoupon).toPlainString()).build();
                }
                return CouponItemBo.builder().couponItem(couponLendConfigBo.getDiscountsMessage())
                        .discountAmount(MoneyUtil.fenInteger2YuanBigDecimal(actualReductionByCoupon).toPlainString()).build();
            }
        }
        // 用户有可用券，且用户没主动勾选券，击中默认不勾选优惠券
        if (couponBoList.stream().anyMatch(CouponBo::isEffective)) {
            int count = (int) couponBoList.stream().filter(CouponBo::isEffective).count();
            // 优惠券3.0灰度内，且配置了等待选择优惠券话术
            if (v3Gray && StringUtils.isNotBlank(couponLendConfigBo.getAwaitingSelectMessage())) {
                // 支持 %d 占位符填充可用券数量（REQ-34374）
                String msg = couponLendConfigBo.getAwaitingSelectMessage();
                if (msg.contains("%d")) {
                    msg = String.format(msg, count);
                }
                // 找到最大优惠的优惠券
                Optional<CouponBo> max = couponBoList.stream().filter(CouponBo::isEffective).findFirst();
                if (max.isPresent() && Integer.parseInt(max.get().getDiscountAmount()) > 0) {
                    // 返回话术和最大优惠的优惠券
                    return CouponItemBo.builder().couponItem(msg).couponBo(max.get()).build();
                } else if (StringUtil.isNotEmpty(couponLendConfigBo.getToUseMessage())) {
                    return CouponItemBo.builder().couponItem(couponLendConfigBo.getToUseMessage()).build();
                }
            }
            return CouponItemBo.builder().couponItem(String.format(couponLendConfigBo.getCountCouponMessage(), count)).build();
        }
        return null;
    }


    /**
     * 判断是否命中了不显示优惠券的灰度测试。
     * <p>
     * 本方法通过查询配置信息，结合灰度测试规则，来决定是否应该隐藏优惠券展示。
     * 它首先从配置中获取不显示优惠券的灰度配置信息，然后使用这些信息来检查是否命中了灰度测试规则。
     * 如果命中了灰度测试规则，并且配置指示应该隐藏优惠券，则方法返回true；否则返回false。
     *
     * @return 如果命中了灰度测试且应隐藏优惠券，则返回true；否则返回false。
     */
    private boolean hitNotShow() {
        // 从配置中获取不显示优惠券的灰度配置信息
        LendCouponFeatureHubGrayBo couponNotShowFeatureHubConfig = configs.getCouponNotShowFeatureHubConfig();
        // 根据灰度配置信息，检查是否命中了灰度测试规则
        boolean featureHubGray = lendRateManage.hitGrayByFeatureHub(couponNotShowFeatureHubConfig.getFeatureHubList(), couponNotShowFeatureHubConfig.getTimeOutTime());
        // 判断是否应该隐藏优惠券，并返回结果
        return 1 == configs.getCouponNotShowGrayConfig() && featureHubGray;
    }

}
