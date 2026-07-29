package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.hbloandeal.bo.CouponBuildInfo;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.lend.v2.common.CouponDto;
import cn.caijiajia.hbloandeal.lend.v2.common.CouponVipBo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v4.CouponItemBo;
import cn.caijiajia.hbloandeal.lend.v4.CouponLendConfigBo;
import cn.caijiajia.hbloandeal.service.lendv4.trialScheme.LendCouponManage;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 优惠券三期
 *
 * @author: 郭永康
 * @date 2024-06-11 14:49
 */
@Slf4j
@Component
public class LendV3CouponService {

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CouponService lendV2CouponService;

    @Autowired
    private LendUpgradeConfigs upgradeConfigs;

    @Autowired
    private LendCouponManage lendCouponManage;

    private static final String COUPON_TIME_TYPE_LOT = "timeslot";

    private static final String COUPON_TIME_TYPE_COUNTDOWN = "countdown";

    /**
     * 构建优惠券三期信息
     *
     * @param req            试用方案请求对象，包含试用方案的相关信息
     * @param bizType        业务类型，用于区分不同业务场景下的优惠券配置
     * @param assetBank      资产方标识，用于区分不同资产方的优惠券
     * @param assetProductId 资产产品标识，用于更精确地定位资产产品对应的优惠券
     * @param tryLendV2Info  试用信息对象，包含试用的相关细节
     * @return 返回构建好的优惠券信息对象
     */
    public CouponBuildInfo couponLendV3(TrialSchemeV2Req req, String bizType, String assetBank, String assetProductId, TryLendV2Info tryLendV2Info) {
        // 初始化返回
        CouponBuildInfo result = new CouponBuildInfo();

        // 优惠券配置
        CouponLendConfigBo configBo = configs.getCouponLendConfigBo();
        LendV2PageBo pageBo = Optional.ofNullable(configs.getLendV2PageConfig()).map(e -> e.get(bizType)).orElse(new LendV2PageBo());

        // 获取优惠券列表；
        List<CouponBo> couponBoList = lendV2CouponService.obtainCouponListV2(req, req.getCouponId(), tryLendV2Info, result, bizType, assetBank, assetProductId);

        // 无优惠券场景
        if (CollectionUtils.isEmpty(couponBoList)) {
            return noCouponResult(result, configBo, pageBo);
        }

        // 优惠券栏位外层对客信息
        CouponItemBo itemBo = lendCouponManage.obtainCouponItem(couponBoList, req, configBo, true);

        // 加工优惠券列表
        dealCouponList(couponBoList, configBo);

        // 优惠券填充参数
        Map<String, Object> itemParseParam = buildItemParseParam(itemBo, couponBoList);

        // 返回数据
        return buildResult(pageBo, itemBo, couponBoList, itemParseParam, result);
    }


    /**
     * 根据配置构建无优惠券展示信息。
     *
     * @param result   优惠券构建信息对象，用于存储最终的展示信息
     * @param configBo 优惠券借用配置信息，提供关于如何构建展示信息的细节
     * @param pageBo   页面信息对象，包含与当前页面相关的数据，用于辅助构建展示信息
     * @return 返回构建完成的优惠券展示信息对象
     */
    private CouponBuildInfo noCouponResult(CouponBuildInfo result, CouponLendConfigBo configBo, LendV2PageBo pageBo) {
        if (0 == upgradeConfigs.getNoCouponVipShowGrayConfig()) {
            result.setCouponDto(buildNoCouponCommon(pageBo, configBo));
        } else {
            result.setCouponDto(buildNoCouponVip(pageBo, configBo));
        }
        return result;
    }

    /**
     * 构建优惠券解析参数。
     * <p>
     * 该方法用于根据优惠券项对象和优惠券列表构建一个包含优惠券信息和有效优惠券数量的参数映射。
     * 主要用于在处理优惠券相关逻辑时，提供必要的参数集合，以便后续操作
     *
     * @param couponItemBo 优惠券项业务对象，包含具体的优惠券信息
     * @param couponBoList 优惠券列表，用于计算有效优惠券的数量
     * @return 返回一个Map对象，包含优惠券信息和有效优惠券数量
     */
    private Map<String, Object> buildItemParseParam(CouponItemBo couponItemBo, List<CouponBo> couponBoList) {
        Map<String, Object> couponItemParseParam = new HashMap<>();
        if (couponItemBo != null && couponItemBo.getCouponBo() != null) {
            couponItemParseParam.putAll(JSONObject.parseObject(JSON.toJSONString(couponItemBo.getCouponBo())));
            couponItemParseParam.put(HbLoandealConstants.LEND_COUPON_EFFECTIVE_COUNT, couponBoList.stream().filter(CouponBo::isEffective).count());
        }
        return couponItemParseParam;
    }


    /**
     * 处理优惠券列表，对每个优惠券的信息进行加工和优化。
     * 包括将优惠金额转换为人民币格式，并优化有效时间的显示。
     *
     * @param couponBoList 优惠券列表，每个元素是一个优惠券信息对象。
     */
    private void dealCouponList(List<CouponBo> couponBoList, CouponLendConfigBo configBo) {
        couponBoList.forEach(x -> {
            if (StringUtil.isNotEmpty(x.getDiscountAmount())) {
                x.setDiscountAmountToC(MoneyUtil.fenInteger2YuanBigDecimal(Integer.parseInt(x.getDiscountAmount())).toPlainString());
            }
            try {
                x.setEffectiveTimeslotType(COUPON_TIME_TYPE_LOT);
                // 对有效时间进行处理，以提供更友好的显示方式
                if (StringUtil.isNullOrEmpty(x.getEffectiveTimeslot())) {
                    return;
                }
                String[] split = x.getEffectiveTimeslot().split("-");
                if (split.length == 1) {
                    return;
                }
                int diffDays = DateUtil.getDiffDays(new Date(), DateUtil.String2Date(split[1], DateUtil.NYRSF));
                // 如果有效时间结束在7天之外或已经过期，则不进行处理
                if (diffDays >= 7 || diffDays < 0) {
                    return;
                }
                // 根据天数差更新有效时间的显示
                if (diffDays == 0) {
                    x.setEffectiveTimeslot(configBo.getDueTodayText());
                } else {
                    x.setEffectiveTimeslot(String.format(configBo.getDueDateText(), diffDays + 1));
                }
                x.setEffectiveTimeslotType(COUPON_TIME_TYPE_COUNTDOWN);
            } catch (Exception e) {
                log.warn("加工单张优惠券有效期异常:couponBo-{}", JSON.toJSONString(x), e);
            }
        });
    }


    /**
     * 构建无优惠券情况下的优惠券信息
     *
     * @param lendV2PageBo 页面数据对象，包含有关优惠券键和通知的信息
     * @param configBo     配置数据对象，包含无优惠券时的提示信息
     * @return 返回构建好的优惠券DTO对象，表示无优惠券的情况
     */
    private CouponDto buildNoCouponCommon(LendV2PageBo lendV2PageBo, CouponLendConfigBo configBo) {
        return CouponDto.builder()
                .couponKey(lendV2PageBo.getCouponKey())
                .couponNotice(lendV2PageBo.getCouponNotice())
                .couponItem(configBo.getNoCouponMessage())
                .couponBoList(null)
                .newStyleFlag(true)
                .styleV3Flag(true)
                .build();
    }


    /**
     * 构建无优惠券时 VIP会员搭售展示信息
     *
     * @param lendV2PageBo 页面数据对象，包含优惠券相关的页面信息。
     * @param configBo     配置数据对象，包含VIP引导文本等配置信息。
     * @return 返回一个构建好的CouponDto对象，表示无优惠券的VIP状态。
     */
    private CouponDto buildNoCouponVip(LendV2PageBo lendV2PageBo, CouponLendConfigBo configBo) {
        return CouponDto.builder()
                .couponKey(lendV2PageBo.getCouponKey())
                .couponNotice(lendV2PageBo.getCouponNotice())
                .couponItem(configBo.getNoCouponMessage())
                .couponVipInfo(CouponVipBo.builder()
                        .isShow(true)
                        .vipGuideText(configBo.getVipGuideText())
                        .build())
                .couponBoList(null)
                .newStyleFlag(true)
                .styleV3Flag(true)
                .build();
    }


    /**
     * 根据传入的参数构建优惠券信息对象
     *
     * @param lendV2PageBo         页码信息对象，包含优惠券的关键信息如couponKey和couponNotice。
     * @param couponItemBo         优惠券项信息对象，可能为null，包含优惠的具体信息如discountAmount。
     * @param couponBoList         优惠券列表，包含多个具体的优惠券信息。
     * @param couponItemParseParam 一个Map对象，包含解析优惠券项时所需的参数。
     * @param couponBuildInfo      一个优惠券构建信息对象，用于存储构建后的优惠券信息。
     * @return 返回构建后的优惠券信息对象。
     */
    private CouponBuildInfo buildResult(LendV2PageBo lendV2PageBo, CouponItemBo couponItemBo, List<CouponBo> couponBoList, Map<String, Object> couponItemParseParam, CouponBuildInfo couponBuildInfo) {
        // 设置couponBuildInfo的CouponDto属性，组装优惠券的各种信息。
        couponBuildInfo.setCouponDto(CouponDto.builder()
                .couponKey(lendV2PageBo.getCouponKey())
                .couponNotice(lendV2PageBo.getCouponNotice())
                .couponItem(null != couponItemBo ? couponItemBo.getCouponItem() : null)
                .discountAmount(null != couponItemBo ? couponItemBo.getDiscountAmount() : null)
                .couponBoList(couponBoList)
                .couponItemParseParam(couponItemParseParam)
                .newStyleFlag(true)
                .styleV3Flag(true)
                .build());
        return couponBuildInfo;
    }

}
