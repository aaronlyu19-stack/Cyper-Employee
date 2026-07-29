package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import cn.caijiajia.hbloandeal.common.bo.VipAutoCouponExtConfig;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * VIP自动用券服务 — REQ-34460
 *
 * <p>调用场景：用户在借款试算页勾选会员时，由 LendV2CouponService 调用本服务，
 * 自动为用户选择一张最优的VIP券，写入 req.couponId。</p>
 *
 * <p><b>执行流程：</b></p>
 * <pre>
 *   1. 前置拦截（以下任一条件满足则直接 return，不自动选券）：
 *      a. 用户主动勾选了"不使用优惠券"（useCoupon=false）
 *      b. 用户已手动选了一张券，且该券在当前金额/期数下仍然可用
 *
 *   2. 筛选可用VIP券：从券列表中筛出 campaignCode=VIPSHIP 且 effective=true 的券
 *      → 如果没有可用VIP券，直接 return
 *
 *   3. 排序选最优：读取 Nacos 策略配置（max/min，默认min），按4维规则排序，取第1张
 *      → 将选中券ID写入 req.couponId
 *
 *   4. 异常兜底：整个流程 try-catch，异常只打日志，不阻塞主借款流程
 * </pre>
 *
 * <p><b>4维排序规则：</b></p>
 * <pre>
 *   第1维：实际减免金额 discountAmount（strategy=max时降序，min时升序）
 *   第2维：最低借款门槛 minLoan（固定降序，高门槛券排前面）
 *   第3维：到期日 effectiveTo（固定升序，快到期的优先用掉）
 *   第4维：券面值 value（固定降序，高面值排前面）
 * </pre>
 *
 * @author: 黄昊
 * @date: 2026/3/31
 */
@Slf4j
@Component
public class VipAutoCouponService {

    @Autowired
    private Configs configs;

    /**
     * VIP自动用券入口。
     * <p>执行逻辑：前置拦截 → 筛选VIP券 → 4维排序 → 取最优券写入 req.couponId。
     * 任何异常只打日志不抛出，保证不阻塞借款主流程。</p>
     *
     * @param req          试算请求（会被写入 couponId）
     * @param couponBoList 当前金额/期数下的全部优惠券列表
     * @param couponId     用户当前已选的优惠券ID（null=未选券）
     */
    public void selectVipBestCoupon(TrialSchemeV2Req req, List<CouponBo> couponBoList, String couponId) {
        try {
            // ========== Step 1: 前置拦截 ==========
            if (shouldSkipAutoCoupon(req, couponBoList, couponId)) {
                return;
            }

            // ========== Step 2: 筛选可用VIP券（campaignCode=VIPSHIP + effective=true）==========
            List<CouponBo> vipCoupons = filterAvailableVipCoupons(couponBoList);
            if (CollectionUtils.isEmpty(vipCoupons)) {
                return;
            }

            // ========== Step 3: 按策略排序，取第1张为最优券 ==========
            String strategy = resolveStrategy();
            List<CouponBo> sorted = sortVipCoupons(vipCoupons, strategy);
            req.setCouponId(sorted.get(0).getCouponId());
        } catch (Exception e) {
            // ========== Step 4: 异常兜底，不阻塞主流程 ==========
            log.error("VIP自动用券异常, req={}", JSON.toJSONString(req), e);
        }
    }

    // ==================== 前置拦截逻辑 ====================

    /**
     * 判断是否应跳过自动用券。
     * <p>满足以下任一条件时返回 true（跳过）：</p>
     * <ol>
     *   <li>用户主动勾选"不使用优惠券"</li>
     *   <li>用户已手动选了一张券，且该券当前仍可用（effective=true）</li>
     * </ol>
     */
    private boolean shouldSkipAutoCoupon(TrialSchemeV2Req req, List<CouponBo> couponBoList, String couponId) {
        return BooleanUtils.isFalse(req.getUseCoupon())      // 用户明确不想用券
                || isCurrentCouponStillValid(couponBoList, couponId); // 用户已选券仍可用，不替换
    }

    /**
     * 检查用户当前已选的券是否仍然可用。
     * <p>在券列表中查找 couponId 匹配且 effective=true 的券。
     * couponId 为空表示用户未选券，直接返回 false。</p>
     *
     * @return true=已选券仍可用（应保留），false=未选券或已选券失效
     */
    private boolean isCurrentCouponStillValid(List<CouponBo> couponBoList, String couponId) {
        if (StringUtils.isBlank(couponId)) {
            return false;
        }
        return couponBoList.stream()
                .anyMatch(c -> StringUtils.equals(c.getCouponId(), couponId) && BooleanUtils.isTrue(c.isEffective()));
    }

    // ==================== 筛选与排序逻辑 ====================

    /**
     * 从券列表中筛选可用的VIP券。
     * <p>筛选条件：campaignCode = VIPSHIP 且 effective = true。</p>
     */
    private List<CouponBo> filterAvailableVipCoupons(List<CouponBo> couponBoList) {
        return couponBoList.stream()
                .filter(c -> HbLoandealConstants.CAMPAIGN_CODE_VIP_SHIP.equals(c.getCampaignCode()))
                .filter(c -> BooleanUtils.isTrue(c.isEffective()))
                .collect(Collectors.toList());
    }

    /**
     * 从 Nacos 配置读取用券策略。
     * <p>配置项：hbloandeal_vip_auto_coupon_ext_config.strategy，
     * 取值 "max"（选减免最大）或 "min"（选减免最小），配置为空时默认 "min"。</p>
     */
    private String resolveStrategy() {
        VipAutoCouponExtConfig extConfig = configs.getVipAutoCouponExtConfig();
        if (extConfig != null && StringUtils.isNotBlank(extConfig.getStrategy())) {
            return extConfig.getStrategy();
        }
        return VipAutoCouponExtConfig.DEFAULT_STRATEGY;
    }

    /**
     * 按4维规则对VIP券排序，排序后第1张即为最优券。
     *
     * <p>排序维度（优先级从高到低）：</p>
     * <pre>
     *   第1维 discountAmount : strategy=max → 降序（大优先），strategy=min → 升序（小优先）
     *   第2维 minLoan        : 固定降序（高门槛优先，null视为0）
     *   第3维 effectiveTo    : 固定升序（快到期优先，null排最后）
     *   第4维 value          : 固定降序（高面值优先，null视为0）
     * </pre>
     *
     * @param vipCoupons 可用VIP券列表（非空）
     * @param strategy   排序策略："max" 或 "min"
     * @return 排序后的券列表
     */
    List<CouponBo> sortVipCoupons(List<CouponBo> vipCoupons, String strategy) {
        boolean preferMax = VipAutoCouponExtConfig.STRATEGY_MAX.equals(strategy);

        Comparator<CouponBo> comparator = Comparator
                // 第1维：实际减免金额（受 strategy 控制方向）
                .comparing((CouponBo c) -> parseDiscount(c.getDiscountAmount()),
                        preferMax ? Comparator.<Integer>reverseOrder() : Comparator.naturalOrder())
                // 第2维：最低借款门槛（固定降序，高门槛优先）
                .thenComparing((CouponBo c) -> c.getMinLoan() != null ? c.getMinLoan() : 0,
                        Comparator.reverseOrder())
                // 第3维：到期日（固定升序，快到期优先用掉）
                .thenComparing(CouponBo::getEffectiveTo,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                // 第4维：券面值（固定降序，高面值优先）
                .thenComparing((CouponBo c) -> c.getValue() != null ? c.getValue() : 0,
                        Comparator.reverseOrder());

        return vipCoupons.stream().sorted(comparator).collect(Collectors.toList());
    }

    /**
     * 将 discountAmount 字符串解析为 int，空值或格式异常时兜底返回0。
     */
    private int parseDiscount(String discountAmount) {
        try {
            return StringUtils.isBlank(discountAmount) ? 0 : Integer.parseInt(discountAmount);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
