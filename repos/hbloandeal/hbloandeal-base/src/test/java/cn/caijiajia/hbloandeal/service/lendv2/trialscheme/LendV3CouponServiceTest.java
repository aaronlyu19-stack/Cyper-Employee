package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.hbloandeal.bo.CouponBuildInfo;
import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v4.CouponItemBo;
import cn.caijiajia.hbloandeal.lend.v4.CouponLendConfigBo;
import cn.caijiajia.hbloandeal.service.lendv4.trialScheme.LendCouponManage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LendV3CouponServiceTest {

    @Mock
    private Configs mockConfigs;
    @Mock
    private LendV2CouponService mockLendV2CouponService;
    @Mock
    private LendUpgradeConfigs mockUpgradeConfigs;
    @Mock
    private LendCouponManage mockLendCouponManage;

    @InjectMocks
    private LendV3CouponService lendV3CouponServiceUnderTest;

    @Test
    void testCouponLendV3() {
        // Setup
        final TrialSchemeV2Req req = TrialSchemeV2Req.builder()
                .couponId("couponId")
                .build();
        final TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        // Configure Configs.getCouponLendConfigBo(...).
        final CouponLendConfigBo configBo = CouponLendConfigBo.builder()
                .noCouponMessage("couponItem")
                .vipGuideText("vipGuideText")
                .dueDateText("dueDateText")
                .dueTodayText("dueTodayText")
                .build();
        when(mockConfigs.getCouponLendConfigBo()).thenReturn(configBo);

        when(mockConfigs.getLendV2PageConfig()).thenReturn(new HashMap<>());

        // Configure LendV2CouponService.obtainCouponListV2(...).
        final List<CouponBo> couponBos = Arrays.asList(CouponBo.builder()
                .effectiveTimeslot("dueTodayText")
                .effective(false)
                .discountAmount("discountAmount")
                .discountAmountToC("discountAmountToC")
                .build());
        when(mockLendV2CouponService.obtainCouponListV2(any(TrialSchemeV2Req.class), eq("couponId"),
                any(TryLendV2Info.class), any(CouponBuildInfo.class), eq("bizType"), eq("assetBank"),
                eq("assetProductId"))).thenReturn(couponBos);

        // Configure LendCouponManage.obtainCouponItem(...).
        final CouponItemBo couponItemBo = CouponItemBo.builder()
                .couponItem("couponItem")
                .discountAmount("discountAmount")
                .couponBo(CouponBo.builder()
                        .effectiveTimeslot("dueTodayText")
                        .effective(false)
                        .discountAmount("discountAmount")
                        .discountAmountToC("discountAmountToC")
                        .build())
                .build();
        when(mockLendCouponManage.obtainCouponItem(eq(Arrays.asList(CouponBo.builder()
                .effectiveTimeslot("dueTodayText")
                .effective(false)
                .discountAmount("discountAmount")
                .discountAmountToC("discountAmountToC")
                .build())), any(TrialSchemeV2Req.class), any(CouponLendConfigBo.class), eq(true)))
                .thenReturn(couponItemBo);

        // Run the test
        final CouponBuildInfo result = lendV3CouponServiceUnderTest.couponLendV3(req, "bizType", "assetBank",
                "assetProductId", tryLendV2Info);

        // Verify the results
    }

    @Test
    void testCouponLendV3_ConfigsGetLendV2PageConfigReturnsNull() {
        // Setup
        final TrialSchemeV2Req req = TrialSchemeV2Req.builder()
                .couponId("couponId")
                .build();
        final TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        // Configure Configs.getCouponLendConfigBo(...).
        final CouponLendConfigBo configBo = CouponLendConfigBo.builder()
                .noCouponMessage("couponItem")
                .vipGuideText("vipGuideText")
                .dueDateText("dueDateText")
                .dueTodayText("dueTodayText")
                .build();
        when(mockConfigs.getCouponLendConfigBo()).thenReturn(configBo);

        when(mockConfigs.getLendV2PageConfig()).thenReturn(null);

        // Configure LendV2CouponService.obtainCouponListV2(...).
        final List<CouponBo> couponBos = Arrays.asList(CouponBo.builder()
                .effectiveTimeslot("dueTodayText")
                .effective(false)
                .discountAmount("discountAmount")
                .discountAmountToC("discountAmountToC")
                .build());
        when(mockLendV2CouponService.obtainCouponListV2(any(TrialSchemeV2Req.class), eq("couponId"),
                any(TryLendV2Info.class), any(CouponBuildInfo.class), eq("bizType"), eq("assetBank"),
                eq("assetProductId"))).thenReturn(couponBos);

        // Configure LendCouponManage.obtainCouponItem(...).
        final CouponItemBo couponItemBo = CouponItemBo.builder()
                .couponItem("couponItem")
                .discountAmount("discountAmount")
                .couponBo(CouponBo.builder()
                        .effectiveTimeslot("dueTodayText")
                        .effective(false)
                        .discountAmount("discountAmount")
                        .discountAmountToC("discountAmountToC")
                        .build())
                .build();
        when(mockLendCouponManage.obtainCouponItem(eq(Arrays.asList(CouponBo.builder()
                .effectiveTimeslot("dueTodayText")
                .effective(false)
                .discountAmount("discountAmount")
                .discountAmountToC("discountAmountToC")
                .build())), any(TrialSchemeV2Req.class), any(CouponLendConfigBo.class), eq(true)))
                .thenReturn(couponItemBo);

        // Run the test
        final CouponBuildInfo result = lendV3CouponServiceUnderTest.couponLendV3(req, "bizType", "assetBank",
                "assetProductId", tryLendV2Info);

        // Verify the results
    }

    @Test
    void testCouponLendV3_LendV2CouponServiceReturnsNoItems() {
        // Setup
        final TrialSchemeV2Req req = TrialSchemeV2Req.builder()
                .couponId("couponId")
                .build();
        final TryLendV2Info tryLendV2Info = TryLendV2Info.builder().build();

        // Configure Configs.getCouponLendConfigBo(...).
        final CouponLendConfigBo configBo = CouponLendConfigBo.builder()
                .noCouponMessage("couponItem")
                .vipGuideText("vipGuideText")
                .dueDateText("dueDateText")
                .dueTodayText("dueTodayText")
                .build();
        when(mockConfigs.getCouponLendConfigBo()).thenReturn(configBo);

        when(mockConfigs.getLendV2PageConfig()).thenReturn(new HashMap<>());
        when(mockLendV2CouponService.obtainCouponListV2(any(TrialSchemeV2Req.class), eq("couponId"),
                any(TryLendV2Info.class), any(CouponBuildInfo.class), eq("bizType"), eq("assetBank"),
                eq("assetProductId"))).thenReturn(Collections.emptyList());
        when(mockUpgradeConfigs.getNoCouponVipShowGrayConfig()).thenReturn(0);

        // Run the test
        final CouponBuildInfo result = lendV3CouponServiceUnderTest.couponLendV3(req, "bizType", "assetBank",
                "assetProductId", tryLendV2Info);

        // Verify the results
    }
}
