package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import cn.caijiajia.hbloandeal.common.bo.VipAutoCouponExtConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

/**
 * VipAutoCouponService 单元测试
 * 覆盖设计文档中的13种场景 + 排序逻辑
 *
 * @author: 黄昊
 * @date: 2026/3/31
 */
public class VipAutoCouponServiceTest extends BaseMockTest {

    @InjectMocks
    private VipAutoCouponService vipAutoCouponService;

    @Mock
    private Configs configs;

    private static final String MOCK_DATA_PATH = "mockData/vipAutoCoupon/";

    private List<CouponBo> loadCouponBoList() {
        return toList(MOCK_DATA_PATH + "couponBoList.json", CouponBo.class);
    }

    private VipAutoCouponExtConfig loadExtConfig(String fileName) {
        return toObject(MOCK_DATA_PATH + fileName, VipAutoCouponExtConfig.class);
    }

    // ===== 场景1: 未勾券 + 勾会员 → 自动选最优VIP券 =====
    @Test
    public void testScene1_NoCouponSelected_AutoSelectBestVip() {
        List<CouponBo> couponBoList = loadCouponBoList();
        VipAutoCouponExtConfig extConfig = loadExtConfig("extConfigMin.json");
        when(configs.getVipAutoCouponExtConfig()).thenReturn(extConfig);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);

        vipAutoCouponService.selectVipBestCoupon(req, couponBoList, null);

        assertNotNull("应自动选券", req.getCouponId());
        // strategy=min，应选减免金额最小的VIP券(300)
        assertEquals("VIP002", req.getCouponId());
    }

    // ===== 场景2: 已勾"不使用优惠券" + 勾会员 → 不自动用券 =====
    @Test
    public void testScene2_UseCouponFalse_NoAutoSelect() {
        List<CouponBo> couponBoList = loadCouponBoList();
        VipAutoCouponExtConfig extConfig = loadExtConfig("extConfigMin.json");
        when(configs.getVipAutoCouponExtConfig()).thenReturn(extConfig);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);
        req.setUseCoupon(false);

        vipAutoCouponService.selectVipBestCoupon(req, couponBoList, null);

        assertNull("useCoupon=false时不应自动选券", req.getCouponId());
    }

    // ===== 场景3: 已勾普通券（可用）+ 勾会员 → 保留原券 =====
    @Test
    public void testScene3_NormalCouponSelected_KeepOriginal() {
        List<CouponBo> couponBoList = loadCouponBoList();
        VipAutoCouponExtConfig extConfig = loadExtConfig("extConfigMin.json");
        when(configs.getVipAutoCouponExtConfig()).thenReturn(extConfig);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);

        vipAutoCouponService.selectVipBestCoupon(req, couponBoList, "NORMAL001");

        assertNull("已选可用普通券时不应替换", req.getCouponId());
    }

    // ===== 场景4: 已勾VIP券A（可用）+ 勾会员 → 保留原券 =====
    @Test
    public void testScene4_VipCouponSelected_KeepOriginal() {
        List<CouponBo> couponBoList = loadCouponBoList();
        VipAutoCouponExtConfig extConfig = loadExtConfig("extConfigMin.json");
        when(configs.getVipAutoCouponExtConfig()).thenReturn(extConfig);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);

        vipAutoCouponService.selectVipBestCoupon(req, couponBoList, "VIP001");

        assertNull("已选可用VIP券时不应替换", req.getCouponId());
    }

    // ===== 场景5: 已勾不可用券 + 勾会员 → 自动选最优VIP券 =====
    @Test
    public void testScene5_ExpiredCouponSelected_AutoSelectBestVip() {
        List<CouponBo> couponBoList = loadCouponBoList();
        VipAutoCouponExtConfig extConfig = loadExtConfig("extConfigMin.json");
        when(configs.getVipAutoCouponExtConfig()).thenReturn(extConfig);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);

        // VIP_EXPIRED 在券列表中 effective=false
        vipAutoCouponService.selectVipBestCoupon(req, couponBoList, "VIP_EXPIRED");

        assertNotNull("原券失效时应自动选券", req.getCouponId());
        assertEquals("VIP002", req.getCouponId());
    }

    // ===== 场景9: 切换金额/期数，券仍可用 → 保留原券 =====
    @Test
    public void testScene9_AmountChange_CouponStillValid_KeepOriginal() {
        List<CouponBo> couponBoList = loadCouponBoList();
        VipAutoCouponExtConfig extConfig = loadExtConfig("extConfigMin.json");
        when(configs.getVipAutoCouponExtConfig()).thenReturn(extConfig);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);

        vipAutoCouponService.selectVipBestCoupon(req, couponBoList, "VIP002");

        assertNull("券仍可用时保留原券", req.getCouponId());
    }

    // ===== 场景10: 切换金额/期数，券不可用 → 自动选最优VIP券 =====
    @Test
    public void testScene10_AmountChange_CouponInvalid_AutoSelect() {
        List<CouponBo> couponBoList = loadCouponBoList();
        VipAutoCouponExtConfig extConfig = loadExtConfig("extConfigMin.json");
        when(configs.getVipAutoCouponExtConfig()).thenReturn(extConfig);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);

        // 传入一个不在券列表中的couponId（模拟条件变化后券不可用）
        vipAutoCouponService.selectVipBestCoupon(req, couponBoList, "NOT_EXIST");

        assertNotNull("原券不可用时应自动选券", req.getCouponId());
    }

    // ===== 场景12: 无可用VIP券 + 勾会员 → 不自动用券 =====
    @Test
    public void testScene12_NoAvailableVipCoupon_NoAutoSelect() {
        // 只放普通券和失效VIP券
        List<CouponBo> couponBoList = new ArrayList<>();
        couponBoList.add(CouponBo.builder().couponId("NORMAL001").campaignCode("NORMAL").effective(true).discountAmount("200").build());
        couponBoList.add(CouponBo.builder().couponId("VIP_EXPIRED").campaignCode("VIPSHIP").effective(false).discountAmount("1000").build());

        VipAutoCouponExtConfig extConfig = loadExtConfig("extConfigMin.json");
        when(configs.getVipAutoCouponExtConfig()).thenReturn(extConfig);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);

        vipAutoCouponService.selectVipBestCoupon(req, couponBoList, null);

        assertNull("无可用VIP券时不应选券", req.getCouponId());
    }

    // ===== 场景13: 自动用券逻辑异常 → 不阻塞流程 =====
    @Test
    public void testScene13_ExceptionHandling_NoBlockFlow() {
        // configs返回null导致异常
        when(configs.getVipAutoCouponExtConfig()).thenReturn(null);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);

        // 传入null列表触发NPE
        vipAutoCouponService.selectVipBestCoupon(req, null, null);

        // 不应抛出异常
        assertNull("异常时不应设置couponId", req.getCouponId());
    }

    // ===== 排序测试: strategy=max → 选减免金额最大的 =====
    @Test
    public void testSort_StrategyMax_SelectMaxDiscount() {
        List<CouponBo> couponBoList = loadCouponBoList();
        VipAutoCouponExtConfig extConfig = loadExtConfig("extConfigMax.json");
        when(configs.getVipAutoCouponExtConfig()).thenReturn(extConfig);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);

        vipAutoCouponService.selectVipBestCoupon(req, couponBoList, null);

        // strategy=max时，VIP001和VIP003都是500，但VIP003的minLoan=8000>5000，所以VIP003排前面
        assertEquals("VIP003", req.getCouponId());
    }

    // ===== 排序测试: strategy=min → 选减免金额最小的 =====
    @Test
    public void testSort_StrategyMin_SelectMinDiscount() {
        List<CouponBo> couponBoList = loadCouponBoList();
        VipAutoCouponExtConfig extConfig = loadExtConfig("extConfigMin.json");
        when(configs.getVipAutoCouponExtConfig()).thenReturn(extConfig);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);

        vipAutoCouponService.selectVipBestCoupon(req, couponBoList, null);

        // strategy=min时，VIP002(300)是最小的
        assertEquals("VIP002", req.getCouponId());
    }

    // ===== 排序测试: 4维排序细节验证 =====
    @Test
    public void testSort_FourDimensionOrder() {
        VipAutoCouponExtConfig extConfig = loadExtConfig("extConfigMax.json");
        when(configs.getVipAutoCouponExtConfig()).thenReturn(extConfig);

        List<CouponBo> vipCoupons = loadCouponBoList().subList(0, 3); // 只取3张VIP券

        List<CouponBo> sorted = vipAutoCouponService.sortVipCoupons(vipCoupons, "max");

        // VIP001: discount=500, minLoan=5000, effectiveTo=04-30, value=50
        // VIP002: discount=300, minLoan=3000, effectiveTo=04-15, value=30
        // VIP003: discount=500, minLoan=8000, effectiveTo=04-10, value=80

        // max排序: 先按discount降序 → VIP001,VIP003 并列(500) > VIP002(300)
        // 再按minLoan降序 → VIP003(8000) > VIP001(5000)
        assertEquals("第1张应为VIP003(discount=500,minLoan=8000)", "VIP003", sorted.get(0).getCouponId());
        assertEquals("第2张应为VIP001(discount=500,minLoan=5000)", "VIP001", sorted.get(1).getCouponId());
        assertEquals("第3张应为VIP002(discount=300)", "VIP002", sorted.get(2).getCouponId());
    }

    // ===== 排序测试: discountAmount 非数字时兜底为0 =====
    @Test
    public void testSort_InvalidDiscountAmount_FallbackToZero() {
        List<CouponBo> vipCoupons = new ArrayList<>();
        vipCoupons.add(CouponBo.builder().couponId("V1").campaignCode("VIPSHIP").effective(true)
                .discountAmount("abc").minLoan(1000).value(10).build());
        vipCoupons.add(CouponBo.builder().couponId("V2").campaignCode("VIPSHIP").effective(true)
                .discountAmount("100").minLoan(1000).value(10).build());

        List<CouponBo> sorted = vipAutoCouponService.sortVipCoupons(vipCoupons, "max");

        // V1的discount解析异常视为0，V2为100，max排序V2应排前面
        assertEquals("V2", sorted.get(0).getCouponId());
    }

    // ===== 边界: 券列表为空(非null) → 不选券 =====
    @Test
    public void testEmptyCouponList_NoAutoSelect() {
        VipAutoCouponExtConfig extConfig = loadExtConfig("extConfigMin.json");
        when(configs.getVipAutoCouponExtConfig()).thenReturn(extConfig);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);

        vipAutoCouponService.selectVipBestCoupon(req, new ArrayList<>(), null);

        assertNull("空券列表时不应选券", req.getCouponId());
    }

    // ===== 边界: discountAmount为null或空字符串 → 兜底为0参与排序 =====
    @Test
    public void testSort_NullAndEmptyDiscountAmount_FallbackToZero() {
        List<CouponBo> vipCoupons = new ArrayList<>();
        vipCoupons.add(CouponBo.builder().couponId("V1").campaignCode("VIPSHIP").effective(true)
                .discountAmount(null).minLoan(1000).value(10).build());
        vipCoupons.add(CouponBo.builder().couponId("V2").campaignCode("VIPSHIP").effective(true)
                .discountAmount("").minLoan(1000).value(10).build());
        vipCoupons.add(CouponBo.builder().couponId("V3").campaignCode("VIPSHIP").effective(true)
                .discountAmount("200").minLoan(1000).value(10).build());

        List<CouponBo> sorted = vipAutoCouponService.sortVipCoupons(vipCoupons, "max");

        // max排序: V3(200) > V1(0) = V2(0)
        assertEquals("V3", sorted.get(0).getCouponId());
    }

    // ===== 边界: effectiveTo为null → nullsLast兜底排在最后 =====
    @Test
    public void testSort_NullEffectiveTo_SortedLast() {
        List<CouponBo> vipCoupons = new ArrayList<>();
        vipCoupons.add(CouponBo.builder().couponId("V1").campaignCode("VIPSHIP").effective(true)
                .discountAmount("500").minLoan(5000).effectiveTo(null).value(50).build());
        vipCoupons.add(CouponBo.builder().couponId("V2").campaignCode("VIPSHIP").effective(true)
                .discountAmount("500").minLoan(5000).effectiveTo(new Date(126, 3, 10)).value(50).build());

        List<CouponBo> sorted = vipAutoCouponService.sortVipCoupons(vipCoupons, "max");

        // discount和minLoan相同，effectiveTo升序 + nullsLast → V2(有日期)排前，V1(null)排后
        assertEquals("V2", sorted.get(0).getCouponId());
        assertEquals("V1", sorted.get(1).getCouponId());
    }

    // ===== extConfig为null时使用默认策略min =====
    @Test
    public void testExtConfigNull_UseDefaultStrategyMin() {
        List<CouponBo> couponBoList = loadCouponBoList();
        when(configs.getVipAutoCouponExtConfig()).thenReturn(null);

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setSelectVipProduct(true);

        vipAutoCouponService.selectVipBestCoupon(req, couponBoList, null);

        // 默认策略min，应选减免最小的VIP002
        assertEquals("VIP002", req.getCouponId());
    }
}
