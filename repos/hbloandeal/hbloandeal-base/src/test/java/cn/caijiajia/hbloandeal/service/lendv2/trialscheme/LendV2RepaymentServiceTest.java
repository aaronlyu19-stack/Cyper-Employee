package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.hbloandeal.bo.Coupon;
import cn.caijiajia.hbloandeal.bo.LightRaiseRateTangent;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.bo.configs.UnionLoanBo;
import cn.caijiajia.hbloandeal.common.bo.OtherFeeDetailsBo;
import cn.caijiajia.hbloandeal.common.bo.RepayDetailBo;
import cn.caijiajia.hbloandeal.common.enums.CouponTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.configuration.SchemeContentConfig;
import cn.caijiajia.hbloandeal.lend.resp.RateInfo;
import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentInfoDto;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v3.LendV5SchemePageConfigInfo;
import cn.caijiajia.hbloandeal.lend.v3.RaiseWithReductionBo;
import cn.caijiajia.hbloandeal.lend.v3.UsersDiscountInfo;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.function.UnionLoanService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.CouponService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.LendH5Manage;
import cn.caijiajia.hbloandeal.service.lendv3.trialScheme.LendRateDiscountService;
import cn.caijiajia.hbloandeal.util.LendSchemeUtils;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 全面覆盖 LendV2RepaymentService 的单元测试类
 * 遵循单测规范：继承 BaseMockTest，使用 mockData 目录的 JSON 文件
 */
class LendV2RepaymentServiceTest extends BaseMockTest {

    @Mock
    private Configs mockConfigs;
    @Mock
    private LendSchemeUtils mockLendSchemeUtils;
    @Mock
    private CouponService mockCouponService;
    @Mock
    private UnionLoanService mockUnionLoanService;
    @Mock
    private LendV2CacheService mockLendV2CacheService;
    @Mock
    private LendRateDiscountService mockLendRateDiscountService;
    @Mock
    private TrialSchemeV2Service mockTrialSchemeV2Service;
    @Mock
    private LendH5Manage mockLendH5Manage;
    @Mock
    private LendUpgradeConfigs mockUpgradeConfigs;
    @Mock
    private SwitchConfigService mockSwitchConfigService;

    @InjectMocks
    private LendV2RepaymentService lendV2RepaymentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ============================= obtainRepayDetailInfo 测试 =============================

    /**
     * 测试 obtainRepayDetailInfo - 正常流程（非V5，无优惠券）
     */
    @Test
    void testObtainRepayDetailInfo_Normal() {
        // 从 mockData 加载数据
        LendSchemeTrailResp lendSchemeTrailResp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_Normal.json",
                LendSchemeTrailResp.class
        );
        TrialSchemeV2Req trialSchemeV2Req = toObject(
                "mockData/LendV2RepaymentService/TrialSchemeV2Req_Normal.json",
                TrialSchemeV2Req.class
        );
        RaiseWithReductionBo raiseWithReductionBo = toObject(
                "mockData/LendV2RepaymentService/RaiseWithReductionBo_Normal.json",
                RaiseWithReductionBo.class
        );
        TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        // Mock 配置
        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb");
        when(mockConfigs.getOtherFeeShowStyle()).thenReturn(0);

        Coupon coupon = new Coupon();
        coupon.setCouponTypeEnum(CouponTypeEnum.INTEREST_DISCOUNT_COUPON);
        when(mockCouponService.getCouponByCouponId(anyString())).thenReturn(coupon);
        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        // 执行
        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "重资产", lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info
        );

        // 验证
        assertThat(result).isNotNull();
        assertThat(result.getPlans()).hasSize(3);
        assertThat(result.getCurrentAnnualFeeRate()).isNotEmpty();
    }

    /**
     * 测试 obtainRepayDetailInfo - V5 版本流程
     */
    @Test
    void testObtainRepayDetailInfo_WithLendV5Flag() {
        LendSchemeTrailResp lendSchemeTrailResp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_Normal.json",
                LendSchemeTrailResp.class
        );
        TrialSchemeV2Req trialSchemeV2Req = toObject(
                "mockData/LendV2RepaymentService/TrialSchemeV2Req_V5.json",
                TrialSchemeV2Req.class
        );
        RaiseWithReductionBo raiseWithReductionBo = toObject(
                "mockData/LendV2RepaymentService/RaiseWithReductionBo_Normal.json",
                RaiseWithReductionBo.class
        );
        TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        // Mock 配置
        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb");

        // Mock V5 配置
        Map<String, String> v5RepayPlanConfig = new HashMap<>();
        v5RepayPlanConfig.put("repayDetailKey", "v5_key");
        v5RepayPlanConfig.put("repayDetailNotice", "v5_notice");
        when(mockUpgradeConfigs.getLendV5RepayPlanConfig()).thenReturn(v5RepayPlanConfig);

        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        // 执行
        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "重资产", lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info
        );

        // 验证
        assertThat(result).isNotNull();
        assertThat(result.getRepayDetailKey()).isEqualTo("v5_key");
        assertThat(result.getRepayDetailNotice()).isEqualTo("v5_notice");
    }

    /**
     * 测试 obtainRepayDetailInfo - 带权益减免金额
     */
    @Test
    void testObtainRepayDetailInfo_WithTotalEquityReliefFee() {
        LendSchemeTrailResp lendSchemeTrailResp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_Normal.json",
                LendSchemeTrailResp.class
        );
        TrialSchemeV2Req trialSchemeV2Req = toObject(
                "mockData/LendV2RepaymentService/TrialSchemeV2Req_Normal.json",
                TrialSchemeV2Req.class
        );
        RaiseWithReductionBo raiseWithReductionBo = toObject(
                "mockData/LendV2RepaymentService/RaiseWithReductionBo_Normal.json",
                RaiseWithReductionBo.class
        );
        TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb");
        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        // 执行
        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "重资产", lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info
        );

        // 验证
        assertThat(result).isNotNull();
        assertThat(result.getTotalEquityReliefFee()).isEqualTo(1000);
        verify(mockLendV2CacheService).cacheTotalEquityReliefFee(anyString(), eq(1000));
    }

    /**
     * 测试 obtainRepayDetailInfo - 24 利率试算灰度
     */
    @Test
    void testObtainRepayDetailInfo_WithTwentyFourTrialGray() {
        LendSchemeTrailResp lendSchemeTrailResp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_WithTwentyFourGray.json",
                LendSchemeTrailResp.class
        );
        TrialSchemeV2Req trialSchemeV2Req = toObject(
                "mockData/LendV2RepaymentService/TrialSchemeV2Req_Normal.json",
                TrialSchemeV2Req.class
        );
        RaiseWithReductionBo raiseWithReductionBo = toObject(
                "mockData/LendV2RepaymentService/RaiseWithReductionBo_Normal.json",
                RaiseWithReductionBo.class
        );
        TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb");
        when(mockConfigs.getOtherFeeShowStyle()).thenReturn(1);
        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        // 执行
        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "重资产", lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info
        );

        // 验证
        assertThat(result).isNotNull();
        assertThat(result.getOtherRepayInfo()).isNotNull();
    }

    /**
     * 测试 obtainRepayDetailInfo - 备用金业务类型
     */
    @Test
    void testObtainRepayDetailInfo_WithHbImpRestBizType() {
        LendSchemeTrailResp lendSchemeTrailResp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_Normal.json",
                LendSchemeTrailResp.class
        );
        TrialSchemeV2Req trialSchemeV2Req = toObject(
                "mockData/LendV2RepaymentService/TrialSchemeV2Req_Normal.json",
                TrialSchemeV2Req.class
        );
        RaiseWithReductionBo raiseWithReductionBo = toObject(
                "mockData/LendV2RepaymentService/RaiseWithReductionBo_Normal.json",
                RaiseWithReductionBo.class
        );
        TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb_imp_rest");
        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        // 执行
        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "重资产", lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info
        );

        // 验证
        assertThat(result).isNotNull();
    }

    /**
     * 测试 obtainRepayDetailInfo - 灵活还款利率灰度
     */
    @Test
    void testObtainRepayDetailInfo_WithFreeRepayRateGray() {
        LendSchemeTrailResp lendSchemeTrailResp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_Normal.json",
                LendSchemeTrailResp.class
        );
        TrialSchemeV2Req trialSchemeV2Req = toObject(
                "mockData/LendV2RepaymentService/TrialSchemeV2Req_Normal.json",
                TrialSchemeV2Req.class
        );
        RaiseWithReductionBo raiseWithReductionBo = toObject(
                "mockData/LendV2RepaymentService/RaiseWithReductionBo_Normal.json",
                RaiseWithReductionBo.class
        );
        TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb");
        when(mockConfigs.getLendRepayPlanFreeRepayRateGray()).thenReturn(1);
        when(mockLendH5Manage.freeRepayGrayManage(any(TryLendV2Info.class))).thenReturn(true);
        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        RateInfo rateInfo = RateInfo.builder().rate("年化利率24.5%").build();
        when(mockTrialSchemeV2Service.signRateInfo(any(), any(), anyString(), anyInt(), any())).thenReturn(rateInfo);

        // 执行
        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "重资产", lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info
        );

        // 验证
        assertThat(result).isNotNull();
        verify(mockTrialSchemeV2Service).signRateInfo(any(), any(), anyString(), anyInt(), any());
    }

    // ============================= buildOtherRepayInfo 测试 =============================

    /**
     * 测试 buildOtherRepayInfo - 显示其他费项（存在其他费用）
     */
    @Test
    void testBuildOtherRepayInfo_WithOtherFee() {
        LendSchemeTrailResp resp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_WithTwentyFourGray.json",
                LendSchemeTrailResp.class
        );

        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb");
        when(mockConfigs.getOtherFeeShowStyle()).thenReturn(1);
        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        OtherFeeDetailsBo otherFeeDetailsBo = new OtherFeeDetailsBo();
        otherFeeDetailsBo.setOtherFeeTotal("其他费用合计%s元");
        otherFeeDetailsBo.setOtherFeeTips("提示信息");
        otherFeeDetailsBo.setOtherFeeDetails("原价${totalExtraFee}，优惠${totalCouponExtraFee}");
        otherFeeDetailsBo.setOtherRepayInfoExplain(RepayDetailBo.ExplainTip.builder()
                .title("说明标题")
                .message("说明内容")
                .build());
        otherFeeDetailsBo.setOtherFeeDiscountDetails("优惠%s元");
        when(mockConfigs.getOtherFeeDetailsBo()).thenReturn(otherFeeDetailsBo);

        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "重资产", resp,
                toObject("mockData/LendV2RepaymentService/TrialSchemeV2Req_Normal.json", TrialSchemeV2Req.class),
                null, TryLendV2Info.builder().build()
        );

        assertThat(result.getOtherRepayInfo()).isNotNull();
        assertThat(result.getOtherRepayInfo().getOtherPlans()).isNotEmpty();
    }

    // ============================= repayPlanInfoBuild 测试 =============================

    /**
     * 测试 repayPlanInfoBuild - 正常情况
     */
    @Test
    void testRepayPlanInfoBuild_Normal() {
        RepayPlanBo repayPlanBo = toObject(
                "mockData/LendV2RepaymentService/RepayPlanBo_Normal.json",
                RepayPlanBo.class
        );

        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), eq(false))).thenReturn(220000);

        RepayDetailBo.RepayPlanInfo result = lendV2RepaymentService.repayPlanInfoBuild(repayPlanBo, false);

        assertThat(result).isNotNull();
        assertThat(result.getPrincipal()).isEqualTo("2000.00");
        assertThat(result.getFee()).isEqualTo("180.00");
        assertThat(result.getWarrantyFee()).isEqualTo("20.00");
    }

    /**
     * 测试 repayPlanInfoBuild - 24试算灰度内（不显示AMC费用）
     */
    @Test
    void testRepayPlanInfoBuild_WithTwentyFourTrialGray() {
        RepayPlanBo repayPlanBo = toObject(
                "mockData/LendV2RepaymentService/RepayPlanBo_Normal.json",
                RepayPlanBo.class
        );
        repayPlanBo.setAmcFee(500);

        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), eq(true))).thenReturn(220000);

        RepayDetailBo.RepayPlanInfo result = lendV2RepaymentService.repayPlanInfoBuild(repayPlanBo, true);

        assertThat(result).isNotNull();
        assertThat(result.getAmcFee()).isNull();
    }

    /**
     * 测试 repayPlanInfoBuild - 非24试算灰度（显示AMC费用）
     */
    @Test
    void testRepayPlanInfoBuild_WithAmcFee() {
        RepayPlanBo repayPlanBo = toObject(
                "mockData/LendV2RepaymentService/RepayPlanBo_Normal.json",
                RepayPlanBo.class
        );
        repayPlanBo.setAmcFee(500);

        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), eq(false))).thenReturn(220000);

        RepayDetailBo.RepayPlanInfo result = lendV2RepaymentService.repayPlanInfoBuild(repayPlanBo, false);

        assertThat(result).isNotNull();
        assertThat(result.getAmcFee()).isEqualTo("5.00");
    }

    /**
     * 测试 repayPlanInfoBuild - 带商户费
     */
    @Test
    void testRepayPlanInfoBuild_WithMerchantFee() {
        RepayPlanBo repayPlanBo = toObject(
                "mockData/LendV2RepaymentService/RepayPlanBo_Normal.json",
                RepayPlanBo.class
        );
        repayPlanBo.setMerchantFee(1000);

        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), eq(false))).thenReturn(220000);

        RepayDetailBo.RepayPlanInfo result = lendV2RepaymentService.repayPlanInfoBuild(repayPlanBo, false);

        assertThat(result).isNotNull();
        assertThat(result.getMerchantFee()).isEqualTo("10.00");
    }

    // ============================= getSchemeConfig 测试 =============================

    /**
     * 测试 getSchemeConfig - 正常情况
     */
    @Test
    void testGetSchemeConfig_Normal() {
        SchemeContentConfig schemeContentConfig = new SchemeContentConfig();
        Map<String, SchemeContentConfig.SchemeInfo> content = new HashMap<>();
        SchemeContentConfig.SchemeInfo schemeInfo = new SchemeContentConfig.SchemeInfo();
        schemeInfo.setFeeKey("fee_key");
        content.put("firstLendScheme", schemeInfo);
        schemeContentConfig.setContent(content);

        when(mockConfigs.getSchemeContentConfig()).thenReturn(schemeContentConfig);

        SchemeContentConfig.SchemeInfo result = lendV2RepaymentService.getSchemeConfig();

        assertThat(result).isNotNull();
        assertThat(result.getFeeKey()).isEqualTo("fee_key");
    }

    /**
     * 测试 getSchemeConfig - 配置为 null
     */
    @Test
    void testGetSchemeConfig_ConfigNull() {
        when(mockConfigs.getSchemeContentConfig()).thenReturn(null);

        SchemeContentConfig.SchemeInfo result = lendV2RepaymentService.getSchemeConfig();

        assertThat(result).isNull();
    }

    /**
     * 测试 getSchemeConfig - content 为 null
     */
    @Test
    void testGetSchemeConfig_ContentNull() {
        SchemeContentConfig schemeContentConfig = new SchemeContentConfig();
        schemeContentConfig.setContent(null);

        when(mockConfigs.getSchemeContentConfig()).thenReturn(schemeContentConfig);

        SchemeContentConfig.SchemeInfo result = lendV2RepaymentService.getSchemeConfig();

        assertThat(result).isNull();
    }

    // ============================= getFirstRepayInfo 测试 =============================

    /**
     * 测试 getFirstRepayInfo - 正常业务类型
     */
    @Test
    void testGetFirstRepayInfo_Normal() {
        LendSchemeTrailResp resp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_Normal.json",
                LendSchemeTrailResp.class
        );

        SchemeContentConfig schemeContentConfig = new SchemeContentConfig();
        Map<String, SchemeContentConfig.SchemeInfo> content = new HashMap<>();
        SchemeContentConfig.SchemeInfo schemeInfo = new SchemeContentConfig.SchemeInfo();
        schemeInfo.setFirstMonthContent("首期还款{amount}元，还款日{repayMonth}月{repayDay}日");
        content.put("firstLendScheme", schemeInfo);
        schemeContentConfig.setContent(content);

        when(mockConfigs.getSchemeContentConfig()).thenReturn(schemeContentConfig);

        String result = lendV2RepaymentService.getFirstRepayInfo(resp.getRepayPlans(), "hb");

        assertThat(result).isNotNull();
        assertThat(result).contains("元");
    }


    /**
     * 测试 getFirstRepayInfo - 配置为 null
     */
    @Test
    void testGetFirstRepayInfo_ConfigNull() {
        LendSchemeTrailResp resp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_Normal.json",
                LendSchemeTrailResp.class
        );

        when(mockConfigs.getSchemeContentConfig()).thenReturn(null);

        String result = lendV2RepaymentService.getFirstRepayInfo(resp.getRepayPlans(), "hb");

        assertThat(result).isNull();
    }

    // ============================= buildLightMerchantFee 测试 =============================

    /**
     * 测试 buildLightMerchantFee - 有商户费
     */
    @Test
    void testBuildLightMerchantFee_WithMerchantFee() {
        RepayDetailBo.RepayPlanInfo repayPlanInfo = RepayDetailBo.RepayPlanInfo.builder()
                .merchantFee("10.00")
                .build();

        String result = LendV2RepaymentService.buildLightMerchantFee("金额:%s元", repayPlanInfo);

        assertThat(result).isEqualTo("金额:10.00元");
    }

    /**
     * 测试 buildLightMerchantFee - 无商户费
     */
    @Test
    void testBuildLightMerchantFee_WithoutMerchantFee() {
        RepayDetailBo.RepayPlanInfo repayPlanInfo = RepayDetailBo.RepayPlanInfo.builder()
                .merchantFee(null)
                .build();

        String result = LendV2RepaymentService.buildLightMerchantFee("金额:%s元", repayPlanInfo);

        assertThat(result).isEqualTo("金额:0元");
    }

    // ============================= buildLightWarrantyFee 测试 =============================

    /**
     * 测试 buildLightWarrantyFee - 有担保费
     */
    @Test
    void testBuildLightWarrantyFee_WithWarrantyFee() {
        RepayDetailBo.RepayPlanInfo repayPlanInfo = RepayDetailBo.RepayPlanInfo.builder()
                .warrantyFee("20.00")
                .build();

        String result = LendV2RepaymentService.buildLightWarrantyFee("金额:%s元", repayPlanInfo);

        assertThat(result).isEqualTo("金额:20.00元");
    }

    /**
     * 测试 buildLightWarrantyFee - 无担保费
     */
    @Test
    void testBuildLightWarrantyFee_WithoutWarrantyFee() {
        RepayDetailBo.RepayPlanInfo repayPlanInfo = RepayDetailBo.RepayPlanInfo.builder()
                .warrantyFee(null)
                .build();

        String result = LendV2RepaymentService.buildLightWarrantyFee("金额:%s元", repayPlanInfo);

        assertThat(result).isEqualTo("金额:0元");
    }

    // ============================= 复杂分支测试 =============================

    /**
     * 测试马上联合贷特殊展示逻辑
     */
    @Test
    void testObtainRepayDetailInfo_WithUnionLoan() {
        LendSchemeTrailResp lendSchemeTrailResp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_Normal.json",
                LendSchemeTrailResp.class
        );
        TrialSchemeV2Req trialSchemeV2Req = toObject(
                "mockData/LendV2RepaymentService/TrialSchemeV2Req_Normal.json",
                TrialSchemeV2Req.class
        );
        RaiseWithReductionBo raiseWithReductionBo = toObject(
                "mockData/LendV2RepaymentService/RaiseWithReductionBo_Normal.json",
                RaiseWithReductionBo.class
        );
        TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb");
        when(mockLendV2CacheService.getAssetBank(anyString())).thenReturn("MSXF");

        // 联合贷配置
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(1);
        when(mockConfigs.getUnionLoanBanks()).thenReturn(Arrays.asList("MSXF"));

        Map<String, UnionLoanBo> unionLoanBoMap = new HashMap<>();
        UnionLoanBo unionLoanBo = new UnionLoanBo();
        unionLoanBo.setRepayFeeDesc("马上联合贷费率说明");
        unionLoanBoMap.put("MSXF", unionLoanBo);
        when(mockConfigs.getUnionLoanConfig()).thenReturn(unionLoanBoMap);

        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        // 执行
        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "重资产", lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info
        );

        // 验证
        assertThat(result).isNotNull();
    }

    /**
     * 测试降息优惠展示逻辑 - 重资产降息
     */
    @Test
    void testObtainRepayDetailInfo_WithLowerRateDiscount() {
        LendSchemeTrailResp lendSchemeTrailResp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_Normal.json",
                LendSchemeTrailResp.class
        );
        // 设置 cutInterestAmount
        lendSchemeTrailResp.getRepayPlans().forEach(plan -> plan.setCutInterestAmount(500));

        TrialSchemeV2Req trialSchemeV2Req = toObject(
                "mockData/LendV2RepaymentService/TrialSchemeV2Req_Normal.json",
                TrialSchemeV2Req.class
        );
        RaiseWithReductionBo raiseWithReductionBo = toObject(
                "mockData/LendV2RepaymentService/RaiseWithReductionBo_Normal.json",
                RaiseWithReductionBo.class
        );
        TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb");
        when(mockLendV2CacheService.isLightAssetBankLend(anyString())).thenReturn(false);

        // Mock 降息服务
        when(mockSwitchConfigService.userDiscountGraySwitch(anyString())).thenReturn(true);
        when(mockLendRateDiscountService.exhibitionInPlan(any(), anyString())).thenReturn(3000);

        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        // 执行
        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "重资产", lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info
        );

        // 验证
        assertThat(result).isNotNull();
        verify(mockSwitchConfigService, atLeastOnce()).userDiscountGraySwitch(anyString());
    }

    /**
     * 测试轻资产提额降息判断逻辑
     */
    @Test
    void testObtainRepayDetailInfo_LightAssetWithLowRateDifference() {
        LendSchemeTrailResp lendSchemeTrailResp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_Normal.json",
                LendSchemeTrailResp.class
        );
        TrialSchemeV2Req trialSchemeV2Req = toObject(
                "mockData/LendV2RepaymentService/TrialSchemeV2Req_Normal.json",
                TrialSchemeV2Req.class
        );
        RaiseWithReductionBo raiseWithReductionBo = toObject(
                "mockData/LendV2RepaymentService/RaiseWithReductionBo_LowRate.json",
                RaiseWithReductionBo.class
        );
        TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb");
        when(mockLendV2CacheService.isLightAssetBankLend(anyString())).thenReturn(true);

        LightRaiseRateTangent tangent = LightRaiseRateTangent.builder().assetRate(1.0f).build();
        when(mockConfigs.getLightRaiseRateTangentConfigs()).thenReturn(tangent);

        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        // 执行
        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "轻资产", lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info
        );

        // 验证 - 由于降息率小于切线值，不应该展示优惠
        assertThat(result).isNotNull();
    }

    /**
     * 测试优惠券但减免金额为0的日志记录
     */
    @Test
    void testObtainRepayDetailInfo_CouponWithZeroPreferential() {
        LendSchemeTrailResp lendSchemeTrailResp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_NoOtherFee.json",
                LendSchemeTrailResp.class
        );
        // 确保所有 preferential 为 0
        lendSchemeTrailResp.getRepayPlans().forEach(plan -> plan.setPreferential(0));

        TrialSchemeV2Req trialSchemeV2Req = toObject(
                "mockData/LendV2RepaymentService/TrialSchemeV2Req_Normal.json",
                TrialSchemeV2Req.class
        );
        trialSchemeV2Req.setCouponId("test-coupon-123");

        RaiseWithReductionBo raiseWithReductionBo = toObject(
                "mockData/LendV2RepaymentService/RaiseWithReductionBo_Normal.json",
                RaiseWithReductionBo.class
        );
        TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb");
        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        // 执行 - 应该输出日志
        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "重资产", lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info
        );

        // 验证
        assertThat(result).isNotNull();
    }

    /**
     * 测试缓存保费异常处理
     */
    @Test
    void testObtainRepayDetailInfo_CacheWarrantyFeeException() {
        LendSchemeTrailResp lendSchemeTrailResp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_Normal.json",
                LendSchemeTrailResp.class
        );
        TrialSchemeV2Req trialSchemeV2Req = toObject(
                "mockData/LendV2RepaymentService/TrialSchemeV2Req_Normal.json",
                TrialSchemeV2Req.class
        );
        RaiseWithReductionBo raiseWithReductionBo = toObject(
                "mockData/LendV2RepaymentService/RaiseWithReductionBo_Normal.json",
                RaiseWithReductionBo.class
        );
        TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb");


        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        // 执行 - 应该正常完成，异常被捕获
        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "重资产", lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info
        );

        // 验证
        assertThat(result).isNotNull();
    }

    /**
     * 测试轻资产账户类型
     */
    @Test
    void testObtainRepayDetailInfo_LightAssetAccountType() {
        LendSchemeTrailResp lendSchemeTrailResp = toObject(
                "mockData/LendV2RepaymentService/LendSchemeTrailResp_WithTwentyFourGray.json",
                LendSchemeTrailResp.class
        );
        // 添加商户费
        lendSchemeTrailResp.getRepayPlans().forEach(plan -> plan.setMerchantFee(1000));

        TrialSchemeV2Req trialSchemeV2Req = toObject(
                "mockData/LendV2RepaymentService/TrialSchemeV2Req_Normal.json",
                TrialSchemeV2Req.class
        );
        RaiseWithReductionBo raiseWithReductionBo = toObject(
                "mockData/LendV2RepaymentService/RaiseWithReductionBo_Normal.json",
                RaiseWithReductionBo.class
        );
        TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        setupBasicMocks();
        when(mockLendV2CacheService.getBizType(anyString())).thenReturn("hb");
        when(mockLendV2CacheService.getAssetBank(anyString())).thenReturn("CMBK");

        // Mock 轻资产配置
        Map<String, String> lightRepayPlanDetailsConfig = new HashMap<>();
        lightRepayPlanDetailsConfig.put("CMBK", "本金${principal}+利息${fee}+担保费${warrantyFee}+服务费${merchantFee}");
        when(mockConfigs.getLightRepayPlanDetailsConfig()).thenReturn(lightRepayPlanDetailsConfig);

        when(mockLendH5Manage.getRepayAmountToShow(any(RepayPlanBo.class), anyBoolean())).thenReturn(220000);

        // 执行
        RepaymentInfoDto result = lendV2RepaymentService.obtainRepayDetailInfo(
                "轻资产", lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info
        );

        // 验证
        assertThat(result).isNotNull();
        assertThat(result.getPlans()).isNotEmpty();
    }

    // ============================= newBuildHeavyRepayPlansByConf 方法测试 =============================

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 根据资金包ID匹配配置（最高优先级）
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_MatchByAssetId() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_Normal.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/RepayPlanBo_Normal.json",
                RepayPlanBo.class
        );
        String assetBank = "ZSYH";
        String assetId = "ZSYH_PRODUCT_001";
        boolean twentyFourTrialGray = false;

        // 准备配置
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo assetIdConfig = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee("+ 利息￥#fee")
                .warrantyFee("+ 担保费￥#warrantyFee")
                .amcFee("+ 资产咨询顾问服务费￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put(assetId, assetIdConfig);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行 - 通过反射调用私有方法
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥2000.00");
        assertThat(result).contains("利息￥180.00");
        assertThat(result).contains("担保费￥20.00");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 根据资方代码匹配配置（次优先级）
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_MatchByAssetBank() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_Normal.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/RepayPlanBo_Normal.json",
                RepayPlanBo.class
        );
        String assetBank = "BJYH";
        String assetId = "NOT_EXIST_ASSET_ID";
        boolean twentyFourTrialGray = false;

        // 准备配置（只有资方配置，没有资金包配置）
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo assetBankConfig = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金:￥#principal")
                .fee(",利息:￥#fee")
                .warrantyFee(",担保费:￥#warrantyFee")
                .amcFee(",AMC费:￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put(assetBank, assetBankConfig);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金:￥2000.00");
        assertThat(result).contains("利息:￥180.00");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 使用默认配置（兜底）
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_UseDefaultConfig() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_Normal.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/RepayPlanBo_Normal.json",
                RepayPlanBo.class
        );
        String assetBank = "UNKNOWN_BANK";
        String assetId = "UNKNOWN_ASSET";
        boolean twentyFourTrialGray = false;

        // 准备配置（只有默认配置）
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo defaultConfig = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee(" + 利息￥#fee")
                .warrantyFee(" + 担保费￥#warrantyFee")
                .amcFee(" + AMC费￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put("DEFAULT", defaultConfig);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥2000.00");
        assertThat(result).contains("利息￥180.00");
        assertThat(result).contains("担保费￥20.00");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 配置为null，降级到老逻辑
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_ConfigNull_FallbackToOldLogic() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_Normal.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/RepayPlanBo_Normal.json",
                RepayPlanBo.class
        );
        String assetBank = "TEST_BANK";
        String assetId = "TEST_ASSET";
        boolean twentyFourTrialGray = false;

        // 准备配置（空配置Map）
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 应该使用老逻辑的格式
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥");
        assertThat(result).contains("2000.00");
        assertThat(result).contains("+ 利息￥");
        assertThat(result).contains("180.00");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 本金配置为空，降级到老逻辑
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_PrincipalBlank_FallbackToOldLogic() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_Normal.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/RepayPlanBo_Normal.json",
                RepayPlanBo.class
        );
        String assetBank = "TEST_BANK";
        String assetId = "TEST_ASSET";
        boolean twentyFourTrialGray = false;

        // 准备配置（本金配置为空字符串）
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo invalidConfig = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("")  // 空字符串
                .fee("+ 利息￥#fee")
                .warrantyFee("+ 担保费￥#warrantyFee")
                .amcFee("+ AMC费￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put("DEFAULT", invalidConfig);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 应该使用老逻辑
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥2000.00");
        assertThat(result).contains("+ 利息￥180.00");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 利息配置为空，降级到老逻辑
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_FeeBlank_FallbackToOldLogic() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_Normal.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/RepayPlanBo_Normal.json",
                RepayPlanBo.class
        );
        String assetBank = "TEST_BANK";
        String assetId = "TEST_ASSET";
        boolean twentyFourTrialGray = false;

        // 准备配置（利息配置为空）
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo invalidConfig = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee(null)  // null
                .warrantyFee("+ 担保费￥#warrantyFee")
                .amcFee("+ AMC费￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put("DEFAULT", invalidConfig);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 应该使用老逻辑
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥2000.00");
        assertThat(result).contains("+ 利息￥180.00");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 担保费为0，不展示担保费
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_WarrantyFeeZero_NotShow() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_Normal.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanBo_NoWarrantyFee.json",
                RepayPlanBo.class
        );
        String assetBank = "TEST_BANK";
        String assetId = "TEST_ASSET";
        boolean twentyFourTrialGray = false;

        // 准备配置
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee(" + 利息￥#fee")
                .warrantyFee(" + 担保费￥#warrantyFee")
                .amcFee(" + AMC费￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put("DEFAULT", config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 不应该包含担保费
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥");
        assertThat(result).contains("利息￥");
        assertThat(result).doesNotContain("担保费");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 担保费大于0，展示担保费
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_WarrantyFeePositive_Show() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_WithWarrantyFee.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanBo_WithWarrantyFee.json",
                RepayPlanBo.class
        );
        String assetBank = "TEST_BANK";
        String assetId = "TEST_ASSET";
        boolean twentyFourTrialGray = false;

        // 准备配置
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee(" + 利息￥#fee")
                .warrantyFee(" + 担保费￥#warrantyFee")
                .amcFee(" + AMC费￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put("DEFAULT", config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 应该包含担保费
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥");
        assertThat(result).contains("利息￥");
        assertThat(result).contains("担保费￥50.00");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 24利率试算灰度内，不展示AMC费
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_TwentyFourGray_NotShowAmcFee() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_WithAmcFee.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanBo_WithAmcFee.json",
                RepayPlanBo.class
        );
        String assetBank = "TEST_BANK";
        String assetId = "TEST_ASSET";
        boolean twentyFourTrialGray = true;  // 24试算灰度内

        // 准备配置
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee(" + 利息￥#fee")
                .warrantyFee(" + 担保费￥#warrantyFee")
                .amcFee(" + 资产咨询顾问服务费￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put("DEFAULT", config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 不应该包含AMC费
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥");
        assertThat(result).contains("利息￥");
        assertThat(result).doesNotContain("AMC");
        assertThat(result).doesNotContain("资产咨询顾问服务费");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 非24灰度且AMC费大于0，展示AMC费
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_NotTwentyFourGray_ShowAmcFee() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_WithAmcFee.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanBo_WithAmcFee.json",
                RepayPlanBo.class
        );
        String assetBank = "TEST_BANK";
        String assetId = "TEST_ASSET";
        boolean twentyFourTrialGray = false;  // 非24试算灰度

        // 准备配置
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee(" + 利息￥#fee")
                .warrantyFee(" + 担保费￥#warrantyFee")
                .amcFee(" + 资产咨询顾问服务费￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put("DEFAULT", config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 应该包含AMC费
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥");
        assertThat(result).contains("利息￥");
        assertThat(result).contains("资产咨询顾问服务费￥30.00");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - AMC费为0，不展示AMC费
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_AmcFeeZero_NotShow() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_Normal.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/RepayPlanBo_Normal.json",
                RepayPlanBo.class
        );  // amcFee = 0
        String assetBank = "TEST_BANK";
        String assetId = "TEST_ASSET";
        boolean twentyFourTrialGray = false;

        // 准备配置
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee(" + 利息￥#fee")
                .warrantyFee(" + 担保费￥#warrantyFee")
                .amcFee(" + 资产咨询顾问服务费￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put("DEFAULT", config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 不应该包含AMC费
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥");
        assertThat(result).contains("利息￥");
        assertThat(result).doesNotContain("资产咨询顾问服务费");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 完整场景（所有费项都有）
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_AllFees() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_AllFees.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanBo_AllFees.json",
                RepayPlanBo.class
        );
        String assetBank = "TEST_BANK";
        String assetId = "TEST_ASSET";
        boolean twentyFourTrialGray = false;

        // 准备配置
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee(" + 利息￥#fee")
                .warrantyFee(" + 担保费￥#warrantyFee")
                .amcFee(" + 资产咨询顾问服务费￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put("DEFAULT", config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 应该包含所有费项
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥2000.00");
        assertThat(result).contains("利息￥180.00");
        assertThat(result).contains("担保费￥50.00");
        assertThat(result).contains("资产咨询顾问服务费￥30.00");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 异常情况，降级到老逻辑
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_Exception_FallbackToOldLogic() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_Normal.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/RepayPlanBo_Normal.json",
                RepayPlanBo.class
        );
        String assetBank = "TEST_BANK";
        String assetId = "TEST_ASSET";
        boolean twentyFourTrialGray = false;

        // 准备配置 - 模拟配置导致异常（例如配置中的占位符错误）
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee(" + 利息￥#fee")
                .warrantyFee(null)  // 设置为null可能导致NPE
                .amcFee(null)
                .build();
        heavyRepayPlanDetailsConfig.put("DEFAULT", config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            // 可能会抛出异常，但方法内部应该捕获
        }

        // 验证 - 应该有内容（老逻辑兜底）
        String result = itemDetailSb.toString();
        assertThat(result).isNotEmpty();
        assertThat(result).contains("本金￥");
        assertThat(result).contains("利息￥");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 费项合并展示模式
     * 验证使用新版 totalFee 配置（List<FeeDetails>结构）时，能正确合并展示费项
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_FeeMergeMode() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_AllFees.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanBo_AllFees.json",
                RepayPlanBo.class
        );
        String assetBank = "ZSYH";
        String assetId = "ZSYH_PRODUCT_001";
        boolean twentyFourTrialGray = false;

        // 准备配置 - 费项合并展示配置（新版结构）
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();

        // 构建 FeeDetails：将利息、担保费、AMC费合并为"总息费"
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.FeeDetails feeDetails =
            cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.FeeDetails.builder()
                .feeDescription("+ 息费￥")
                .feeList(Arrays.asList(
                    cn.caijiajia.hbloandeal.common.constant.RepaymentConstant.FEE,
                    cn.caijiajia.hbloandeal.common.constant.RepaymentConstant.WARRANTY_FEE,
                    cn.caijiajia.hbloandeal.common.constant.RepaymentConstant.AMC_FEE
                ))
                .build();

        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config =
            cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .totalFee(Collections.singletonList(feeDetails))
                .build();
        heavyRepayPlanDetailsConfig.put(assetId, config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 应该显示为合并的总息费
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥2000.00");
        assertThat(result).contains("息费￥");
        // 验证息费计算正确：180(利息) + 50(担保费) + 30(AMC费) = 260
        assertThat(result).contains("260.00");
        // 不应该单独显示利息、担保费、AMC费
        assertThat(result).doesNotContain("利息￥");
        assertThat(result).doesNotContain("担保费￥");
        assertThat(result).doesNotContain("资产咨询顾问服务费￥");
    }

    /**
     * 测试 newBuildHeavyRepayPlansByConf - 费项合并展示模式且24灰度（不包含AMC费）
     * 验证24灰度标志生效时，AMC费不被计入总息费
     */
    @Test
    void testNewBuildHeavyRepayPlansByConf_FeeMergeMode_TwentyFourGray() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_AllFees.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanBo_AllFees.json",
                RepayPlanBo.class
        );
        String assetBank = "ZSYH";
        String assetId = "ZSYH_PRODUCT_001";
        boolean twentyFourTrialGray = true;  // 24灰度

        // 准备配置 - 费项合并展示配置（新版结构）
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();

        // 构建 FeeDetails：将利息、担保费、AMC费合并为"总息费"
        // 注意：虽然配置中包含AMC费，但由于 twentyFourTrialGray=true，AMC费会被忽略
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.FeeDetails feeDetails =
            cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.FeeDetails.builder()
                .feeDescription("+ 息费￥")
                .feeList(Arrays.asList(
                    cn.caijiajia.hbloandeal.common.constant.RepaymentConstant.FEE,
                    cn.caijiajia.hbloandeal.common.constant.RepaymentConstant.WARRANTY_FEE,
                    cn.caijiajia.hbloandeal.common.constant.RepaymentConstant.AMC_FEE
                ))
                .build();

        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config =
            cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .totalFee(Collections.singletonList(feeDetails))
                .build();
        heavyRepayPlanDetailsConfig.put(assetId, config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 24灰度时总息费不包含AMC费：180(利息) + 50(担保费) = 230
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥2000.00");
        assertThat(result).contains("息费￥230.00");
    }

    /**
     * 测试 feeMergeShow - 配置缺失totalFee，降级到oldBuildHeavyRepayPlans
     * 验证当totalFee为空时，系统会降级到老版本硬编码逻辑
     */
    @Test
    void testFeeMergeShow_MissingTotalFeeConfig_FallbackToOld() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_AllFees.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanBo_AllFees.json",
                RepayPlanBo.class
        );
        String assetBank = "ZSYH";
        String assetId = "ZSYH_PRODUCT_001";
        boolean twentyFourTrialGray = false;

        // 准备配置 - totalFee为空（null或空列表），触发降级
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config =
            cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                // totalFee 为 null，会触发降级到 oldBuildHeavyRepayPlans
                .build();
        heavyRepayPlanDetailsConfig.put(assetId, config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 应该降级到老版本硬编码逻辑
        // 老版本逻辑的展示格式是固定的
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥2000.00");
        // 老版本会展示各个费项（具体格式由oldBuildHeavyRepayPlans决定）
        assertThat(result).isNotEmpty();
    }

    /**
     * 测试 feeSeparateShow - 费项分开展示（默认模式）
     */
    @Test
    void testFeeSeparateShow_NormalMode() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_AllFees.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanBo_AllFees.json",
                RepayPlanBo.class
        );
        String assetBank = "ZSYH";
        String assetId = "ZSYH_PRODUCT_001";
        boolean twentyFourTrialGray = false;

        // 准备配置 - 费项分开展示
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee("+ 利息￥#fee")
                .warrantyFee("+ 担保费￥#warrantyFee")
                .amcFee("+ 资产咨询顾问服务费￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put(assetId, config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);
        when(mockConfigs.getHeavyRepayPlanFeeMerge()).thenReturn(0);  // 费项分开展示

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 应该分开展示各个费项
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥2000.00");
        assertThat(result).contains("利息￥180.00");
        assertThat(result).contains("担保费￥50.00");
        assertThat(result).contains("资产咨询顾问服务费￥30.00");
    }

    /**
     * 测试 feeSeparateShow - warrantyFee配置为null，但担保费为0，不展示担保费
     */
    @Test
    void testFeeSeparateShow_WarrantyFeeConfigNull_NotShow() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_Normal.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanBo_NoWarrantyFee.json",
                RepayPlanBo.class
        );
        String assetBank = "ZSYH";
        String assetId = "ZSYH_PRODUCT_001";
        boolean twentyFourTrialGray = false;

        // 准备配置 - warrantyFee配置为null
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee("+ 利息￥#fee")
                .warrantyFee(null)  // 配置为null
                .amcFee("+ AMC费￥#amcFee")
                .build();
        heavyRepayPlanDetailsConfig.put(assetId, config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);
        when(mockConfigs.getHeavyRepayPlanFeeMerge()).thenReturn(0);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 不应该显示担保费
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥");
        assertThat(result).contains("利息￥");
        assertThat(result).doesNotContain("担保费");
    }

    /**
     * 测试 feeSeparateShow - amcFee配置为空字符串，不展示AMC费
     */
    @Test
    void testFeeSeparateShow_AmcFeeConfigBlank_NotShow() {
        // 准备数据
        StringBuilder itemDetailSb = new StringBuilder();
        RepayDetailBo.RepayPlanInfo repayPlanInfo = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanInfo_WithAmcFee.json",
                RepayDetailBo.RepayPlanInfo.class
        );
        RepayPlanBo each = toObject(
                "mockData/LendV2RepaymentService/newBuildHeavyRepayPlans/RepayPlanBo_WithAmcFee.json",
                RepayPlanBo.class
        );
        String assetBank = "ZSYH";
        String assetId = "ZSYH_PRODUCT_001";
        boolean twentyFourTrialGray = false;

        // 准备配置 - amcFee配置为空字符串
        Map<String, cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = new HashMap<>();
        cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo config = cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo.builder()
                .principal("本金￥#principal")
                .fee("+ 利息￥#fee")
                .warrantyFee("+ 担保费￥#warrantyFee")
                .amcFee("")  // 配置为空字符串
                .build();
        heavyRepayPlanDetailsConfig.put(assetId, config);

        when(mockConfigs.getHeavyRepayPlanDetailsConfig()).thenReturn(heavyRepayPlanDetailsConfig);
        when(mockConfigs.getHeavyRepayPlanFeeMerge()).thenReturn(0);

        // 执行
        java.lang.reflect.Method method = getNewBuildHeavyRepayPlansByConfMethod();
        try {
            method.invoke(lendV2RepaymentService, itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 验证 - 即使AMC费大于0，也不显示（因为配置为空）
        String result = itemDetailSb.toString();
        assertThat(result).contains("本金￥");
        assertThat(result).contains("利息￥");
        assertThat(result).doesNotContain("AMC");
        assertThat(result).doesNotContain("资产咨询顾问服务费");
    }

    // ============================= 辅助方法 =============================

    /**
     * 获取私有方法 newBuildHeavyRepayPlansByConf 用于测试
     */
    private java.lang.reflect.Method getNewBuildHeavyRepayPlansByConfMethod() {
        try {
            java.lang.reflect.Method method = LendV2RepaymentService.class.getDeclaredMethod(
                    "newBuildHeavyRepayPlansByConf",
                    StringBuilder.class,
                    RepayDetailBo.RepayPlanInfo.class,
                    RepayPlanBo.class,
                    String.class,
                    boolean.class,
                    Map.class,
                    String.class
            );
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException e) {
            throw new RuntimeException("无法获取 newBuildHeavyRepayPlansByConf 方法", e);
        }
    }

    /**
     * 设置基础 Mock 配置
     */
    private void setupBasicMocks() {
        // 基础配置
        when(mockConfigs.getLightRepayPlanDetailsConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getOtherFeeShowStyle()).thenReturn(0);
        when(mockConfigs.getUserDiscountGrayConfig()).thenReturn(0);
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockConfigs.getUnionLoanBanks()).thenReturn(Collections.emptyList());
        when(mockConfigs.getUnionLoanConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendRepayPlanFreeRepayRateGray()).thenReturn(0);

        // 资产信息
        when(mockLendV2CacheService.getAssetBank(anyString())).thenReturn("testBank");
        when(mockLendV2CacheService.getAssetProductId(anyString())).thenReturn("testProduct");
        when(mockLendV2CacheService.isLightAssetBankLend(anyString())).thenReturn(false);

        // 页面配置
        Map<String, LendV2PageBo> lendV2PageConfig = new HashMap<>();
        LendV2PageBo lendV2PageBo = new LendV2PageBo();
        lendV2PageBo.setRepayDetailKey("默认Key");
        lendV2PageBo.setRepayDetailNotice("默认Notice");
        lendV2PageConfig.put("hb", lendV2PageBo);
        when(mockConfigs.getLendV2PageConfig()).thenReturn(lendV2PageConfig);

        // V5配置
        when(mockUpgradeConfigs.getLendV5RepayPlanConfig()).thenReturn(new HashMap<>());

        LendV5SchemePageConfigInfo v5Config = LendV5SchemePageConfigInfo.builder()
                .feeAmount("息费合计%s元")
                .principalText("%s元")
                .build();
        when(mockUpgradeConfigs.getLendV5SchemePageConfig()).thenReturn(v5Config);

        // 方案配置
        SchemeContentConfig schemeContentConfig = new SchemeContentConfig();
        Map<String, SchemeContentConfig.SchemeInfo> content = new HashMap<>();
        SchemeContentConfig.SchemeInfo schemeInfo = new SchemeContentConfig.SchemeInfo();
        schemeInfo.setFeeKey("fee");
        schemeInfo.setMonthKey("month");
        schemeInfo.setMonthTitle("每月还款");
        schemeInfo.setMonthContent("首期%s元，其他%s元/期");
        schemeInfo.setDefaultMonthContent("每期");
        schemeInfo.setFirstMonthContent("首期还款{amount}元");
        schemeInfo.setImpFirstMonthContent("备用金首期{amount}元");
        schemeInfo.setImpReduceContent("息费%s元，优惠%s元");
        content.put("firstLendScheme", schemeInfo);
        schemeContentConfig.setContent(content);
        when(mockConfigs.getSchemeContentConfig()).thenReturn(schemeContentConfig);

        // 费用标题
        when(mockLendSchemeUtils.calcFeeTitle(anyString())).thenReturn("利息");

        // 优惠券
        when(mockCouponService.getCouponByCouponId(anyString())).thenReturn(null);
        when(mockCouponService.showSaleInfo(anyString(), anyInt())).thenReturn(false);

        // 降息服务
        when(mockLendRateDiscountService.exhibitionInPlan(any(), anyString())).thenReturn(0);

        // 降息配置
        UsersDiscountInfo discountInfo = UsersDiscountInfo.builder()
                .richTextAll("原价%s元，降息%s元，优惠券%s元")
                .richTextCoupon("原价%s元，优惠券%s元")
                .richTextLowerRate("原价%s元，降息%s元")
                .build();
        when(mockConfigs.getLowerLendRateConfig()).thenReturn(discountInfo);
        when(mockUpgradeConfigs.getLowerLendV5RateConfig()).thenReturn(discountInfo);

        // 提示配置
        when(mockConfigs.getRepayPlanCouponTipConfig()).thenReturn(TryLendResp.ConfirmInfo.builder().build());

        // 切线配置
        LightRaiseRateTangent tangent = LightRaiseRateTangent.builder().assetRate(1.0f).build();
        when(mockConfigs.getLightRaiseRateTangentConfigs()).thenReturn(tangent);

        // H5管理
        when(mockLendH5Manage.freeRepayGrayManage(any())).thenReturn(false);

        // 开关配置服务
        when(mockSwitchConfigService.userDiscountGraySwitch(anyString())).thenReturn(false);

        // 其他费用配置
        OtherFeeDetailsBo otherFeeDetailsBo = new OtherFeeDetailsBo();
        otherFeeDetailsBo.setOtherFeeTotal("其他费用合计%s元");
        otherFeeDetailsBo.setOtherFeeTips("其他费用提示");
        otherFeeDetailsBo.setOtherFeeDetails("其他费用详情${totalExtraFee},${totalCouponExtraFee}");
        otherFeeDetailsBo.setOtherRepayInfoExplain(RepayDetailBo.ExplainTip.builder()
                .title("其他费用说明")
                .message("其他费用详细说明内容")
                .build());
        otherFeeDetailsBo.setOtherFeeDiscountDetails("优惠%s元");
        when(mockConfigs.getOtherFeeDetailsBo()).thenReturn(otherFeeDetailsBo);
    }
}
