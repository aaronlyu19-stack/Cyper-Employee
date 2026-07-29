package cn.caijiajia.hbloandeal.service.lendv4.trialScheme;


import cn.caijiajia.hbloandeal.bo.CouponBuildInfo;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import cn.caijiajia.hbloandeal.common.bo.LendCouponFeatureHubGrayBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v4.CouponItemBo;
import cn.caijiajia.hbloandeal.lend.v4.CouponLendConfigBo;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CouponService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;


public class LendCouponManageTest extends BaseMockTest {

    @InjectMocks
    private LendCouponManage lendCouponManage;

    @Mock
    private Configs configs;

    @Mock
    private LendV2CouponService lendV2CouponService;

    @Mock
    private LendRateManage lendRateManage;

    @Test
    public void couponLend() {
        String assetBank = "MSXF";
        String assetProductId = "MSXF";
        String bizType = "CASH";
        TrialSchemeV2Req trialSchemeV2Req = new TrialSchemeV2Req();
        trialSchemeV2Req.setCouponId("couponIdTest1");
        CouponLendConfigBo couponLendConfigBo = new CouponLendConfigBo();
        couponLendConfigBo.setCountCouponMessage("countCouponMessage");
        when(configs.getCouponLendConfigBo()).thenReturn(couponLendConfigBo);
        String lendV2PageConfigJson = toJsonString("mockData/LendV2PageConfig.json");
        Map<String, LendV2PageBo> stringLendV2PageBoMap = JSON.parseObject(lendV2PageConfigJson, new TypeReference<Map<String, LendV2PageBo>>() {});
        when(configs.getLendV2PageConfig()).thenReturn(stringLendV2PageBoMap);

        // 场景一
        List<CouponBo> emptyCouponBoList = Collections.emptyList();
        when(lendV2CouponService.obtainCouponListV2(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(emptyCouponBoList);
        when(lendRateManage.hitGrayByFeatureHub(Mockito.any(),Mockito.anyInt())).thenReturn(true);
        when(configs.getCouponNotShowGrayConfig()).thenReturn(1);
        LendCouponFeatureHubGrayBo couponNotShowFeatureHubConfig = new LendCouponFeatureHubGrayBo();
        couponNotShowFeatureHubConfig.setTimeOutTime(1111);
        couponNotShowFeatureHubConfig.setFeatureHubList(Collections.emptyList());
        when(configs.getCouponNotShowFeatureHubConfig()).thenReturn(couponNotShowFeatureHubConfig);
        CouponBuildInfo couponBuildInfo = lendCouponManage.couponLend(trialSchemeV2Req, bizType, assetBank, assetProductId, new TryLendV2Info());
        Assert.assertNull(couponBuildInfo);

        // 场景二
        when(configs.getCouponNotShowGrayConfig()).thenReturn(0);
        CouponBuildInfo couponBuildInfo2 = lendCouponManage.couponLend(trialSchemeV2Req, bizType, assetBank,assetProductId ,new TryLendV2Info());
        Assert.assertEquals(couponBuildInfo2.getCouponDto().getCouponKey(),"优惠券");

        // 场景三
        List<CouponBo> couponBoList = Lists.newArrayList();
        CouponBo couponBo = new CouponBo();
        couponBo.setCouponId("couponIdTest");
        couponBo.setEffective(false);
        couponBoList.add(couponBo);
        when(lendV2CouponService.obtainCouponListV2(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(couponBoList);
        CouponBuildInfo couponBuildInfo3 = lendCouponManage.couponLend(trialSchemeV2Req, bizType, assetBank,assetProductId ,new TryLendV2Info());
        Assert.assertEquals(couponBuildInfo3.getCouponDto().getCouponKey(),"优惠券");

        // 场景四
        CouponBo couponBo1 = new CouponBo();
        couponBo1.setCouponId("couponIdTest1");
        couponBo1.setEffective(true);
        couponBo1.setDiscountAmount("87000");
        couponBo1.setSelected(true);
        couponBoList.add(couponBo1);
        trialSchemeV2Req.setUseCoupon(false);
        when(lendV2CouponService.obtainCouponListV2(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(couponBoList);
        CouponBuildInfo couponBuildInfo4 = lendCouponManage.couponLend(trialSchemeV2Req, bizType, assetBank,assetProductId ,new TryLendV2Info());
        Assert.assertEquals(couponBuildInfo4.getCouponDto().getCouponKey(),"优惠券");

        // 场景五
        trialSchemeV2Req.setUseCoupon(true);
        couponBo1.setMaximumDiscount(true);
        couponBoList.add(couponBo1);
        when(lendV2CouponService.obtainCouponListV2(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(couponBoList);
        CouponBuildInfo couponBuildInfo5 = lendCouponManage.couponLend(trialSchemeV2Req, bizType, assetBank,assetProductId ,new TryLendV2Info());
        Assert.assertEquals(couponBuildInfo5.getCouponDto().getCouponKey(),"优惠券");

        // 场景六
        couponBo1.setMaximumDiscount(false);
        couponBoList.add(couponBo1);
        when(lendV2CouponService.obtainCouponListV2(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(couponBoList);
        CouponBuildInfo couponBuildInfo6 = lendCouponManage.couponLend(trialSchemeV2Req, bizType, assetBank, assetProductId, new TryLendV2Info());
        Assert.assertEquals(couponBuildInfo6.getCouponDto().getCouponKey(),"优惠券");

        // 场景七
        couponBo1.setDiscountAmount("0");
        couponBoList.add(couponBo1);
        when(lendV2CouponService.obtainCouponListV2(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(couponBoList);
        CouponBuildInfo couponBuildInfo7 = lendCouponManage.couponLend(trialSchemeV2Req, bizType, assetBank,assetProductId ,new TryLendV2Info());
        Assert.assertEquals(couponBuildInfo7.getCouponDto().getCouponKey(),"优惠券");

    }

    /**
     * 测试 obtainCouponItem 在 v3Gray=true 时，awaitingSelectMessage 含 %d 占位符场景
     * REQ-34374: 优惠券3.0配置支持展示"X张可用"
     */
    @Test
    public void testObtainCouponItem_v3Gray_awaitingSelectMessage_withPlaceholder() {
        CouponLendConfigBo configBo = new CouponLendConfigBo();
        configBo.setAwaitingSelectMessage("%d张可用");
        configBo.setCountCouponMessage("%d张可用");
        configBo.setNoAvailableCouponMessage("暂无可用优惠券");
        configBo.setNoUseMessage("不使用优惠券");
        configBo.setToUseMessage("去使用");

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setUseCoupon(true);
        req.setCouponId("");

        // 构造3张可用优惠券
        List<CouponBo> couponBoList = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            CouponBo coupon = new CouponBo();
            coupon.setCouponId("coupon" + i);
            coupon.setEffective(true);
            coupon.setDiscountAmount(String.valueOf(i * 1000));
            coupon.setSelected(false);
            couponBoList.add(coupon);
        }

        // v3Gray=true, awaitingSelectMessage 含 %d
        CouponItemBo result = lendCouponManage.obtainCouponItem(couponBoList, req, configBo, true);
        Assert.assertNotNull(result);
        Assert.assertEquals("3张可用", result.getCouponItem());
    }

    /**
     * 测试 obtainCouponItem 在 v3Gray=true 时，awaitingSelectMessage 不含 %d（向后兼容）
     */
    @Test
    public void testObtainCouponItem_v3Gray_awaitingSelectMessage_withoutPlaceholder() {
        CouponLendConfigBo configBo = new CouponLendConfigBo();
        configBo.setAwaitingSelectMessage("有优惠券可用");
        configBo.setCountCouponMessage("%d张可用");
        configBo.setNoAvailableCouponMessage("暂无可用优惠券");
        configBo.setNoUseMessage("不使用优惠券");
        configBo.setToUseMessage("去使用");

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setUseCoupon(true);
        req.setCouponId("");

        List<CouponBo> couponBoList = new ArrayList<>();
        CouponBo coupon = new CouponBo();
        coupon.setCouponId("coupon1");
        coupon.setEffective(true);
        coupon.setDiscountAmount("5000");
        coupon.setSelected(false);
        couponBoList.add(coupon);

        // v3Gray=true, awaitingSelectMessage 不含 %d，应原样返回
        CouponItemBo result = lendCouponManage.obtainCouponItem(couponBoList, req, configBo, true);
        Assert.assertNotNull(result);
        Assert.assertEquals("有优惠券可用", result.getCouponItem());
    }

    /**
     * 测试 obtainCouponItem 在 v3Gray=false 时，仍使用 countCouponMessage（1.0逻辑不变）
     */
    @Test
    public void testObtainCouponItem_nonV3Gray_usesCountCouponMessage() {
        CouponLendConfigBo configBo = new CouponLendConfigBo();
        configBo.setAwaitingSelectMessage("%d张可用");
        configBo.setCountCouponMessage("%d张优惠券");
        configBo.setNoAvailableCouponMessage("暂无可用优惠券");
        configBo.setNoUseMessage("不使用优惠券");

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setUseCoupon(true);
        req.setCouponId("");

        List<CouponBo> couponBoList = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            CouponBo coupon = new CouponBo();
            coupon.setCouponId("coupon" + i);
            coupon.setEffective(true);
            coupon.setDiscountAmount(String.valueOf(i * 1000));
            coupon.setSelected(false);
            couponBoList.add(coupon);
        }

        // v3Gray=false，应使用 countCouponMessage
        CouponItemBo result = lendCouponManage.obtainCouponItem(couponBoList, req, configBo, false);
        Assert.assertNotNull(result);
        Assert.assertEquals("2张优惠券", result.getCouponItem());
    }
}