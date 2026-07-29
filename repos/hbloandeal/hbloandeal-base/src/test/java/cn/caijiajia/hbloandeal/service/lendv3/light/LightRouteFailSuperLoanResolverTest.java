package cn.caijiajia.hbloandeal.service.lendv3.light;

import cn.caijiajia.hbloandeal.bo.LightRouteFailSuperLoanConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.lendengine.common.bo.LightLendInfo;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 轻资产路由无资方贷超导流 Resolver 单测
 *
 * @author huanghao
 * @date 2026/03/23
 */
public class LightRouteFailSuperLoanResolverTest extends BaseMockTest {

    @InjectMocks
    private LightRouteFailSuperLoanResolver lightRouteFailSuperLoanResolver;

    @Mock
    private Configs configs;

    @Mock
    private LendV2CacheService lendV2CacheService;

    @Mock
    private HbloandealLoanMapService hbloandealLoanMapService;

    private TryLendV2Req buildTryLendV2Req() {
        return toObject("mockData/TryLendV2Req.json", TryLendV2Req.class);
    }

    private LightRouteFailSuperLoanConfig buildEnabledConfig() {
        return toObject("mockData/LightRouteFailSuperLoanConfig.json", LightRouteFailSuperLoanConfig.class);
    }

    private LendMatchV2Resp buildLendMatchV2Resp(int respCode, String loanAllow) {
        LendMatchV2Resp resp = new LendMatchV2Resp();
        resp.setRespCode(respCode);
        if (loanAllow != null) {
            LightLendInfo lightLendInfo = new LightLendInfo();
            lightLendInfo.setLoanAllow(loanAllow);
            resp.setLightLendInfo(lightLendInfo);
        }
        return resp;
    }

    // ---- 放行场景 ----

    @Test
    public void returnNull_whenRespCodeNot200() {
        when(lendV2CacheService.queryLendMatchV2(any())).thenReturn(buildLendMatchV2Resp(500, "0"));
        TryLendV2Resp result = lightRouteFailSuperLoanResolver.resolveLendProcess(buildTryLendV2Req());
        Assert.assertNull(result);
    }

    @Test
    public void returnNull_whenLightLendInfoNull() {
        LendMatchV2Resp resp = new LendMatchV2Resp();
        resp.setRespCode(200);
        resp.setLightLendInfo(null);
        when(lendV2CacheService.queryLendMatchV2(any())).thenReturn(resp);
        TryLendV2Resp result = lightRouteFailSuperLoanResolver.resolveLendProcess(buildTryLendV2Req());
        Assert.assertNull(result);
    }

    @Test
    public void returnNull_whenLoanAllowNot0() {
        when(lendV2CacheService.queryLendMatchV2(any())).thenReturn(buildLendMatchV2Resp(200, "1"));
        TryLendV2Resp result = lightRouteFailSuperLoanResolver.resolveLendProcess(buildTryLendV2Req());
        Assert.assertNull(result);
    }

    @Test
    public void returnNull_whenConfigNull() {
        when(lendV2CacheService.queryLendMatchV2(any())).thenReturn(buildLendMatchV2Resp(200, "0"));
        when(configs.getLightRouteFailSuperLoan()).thenReturn(null);
        TryLendV2Resp result = lightRouteFailSuperLoanResolver.resolveLendProcess(buildTryLendV2Req());
        Assert.assertNull(result);
    }

    @Test
    public void returnNull_whenSwitchOff() {
        when(lendV2CacheService.queryLendMatchV2(any())).thenReturn(buildLendMatchV2Resp(200, "0"));
        LightRouteFailSuperLoanConfig config = buildEnabledConfig();
        config.setEnable("0");
        when(configs.getLightRouteFailSuperLoan()).thenReturn(config);
        TryLendV2Resp result = lightRouteFailSuperLoanResolver.resolveLendProcess(buildTryLendV2Req());
        Assert.assertNull(result);
    }

    @Test
    public void returnNull_whenUrlEmpty() {
        when(lendV2CacheService.queryLendMatchV2(any())).thenReturn(buildLendMatchV2Resp(200, "0"));
        LightRouteFailSuperLoanConfig config = buildEnabledConfig();
        config.setSuperLoanPageUrl("");
        when(configs.getLightRouteFailSuperLoan()).thenReturn(config);
        TryLendV2Resp result = lightRouteFailSuperLoanResolver.resolveLendProcess(buildTryLendV2Req());
        Assert.assertNull(result);
    }

    // ---- 拦截导流场景 ----

    @Test
    public void returnToastResp_whenLoanAllow0AndSwitchOn() {
        when(lendV2CacheService.queryLendMatchV2(any())).thenReturn(buildLendMatchV2Resp(200, "0"));
        LightRouteFailSuperLoanConfig config = buildEnabledConfig();
        when(configs.getLightRouteFailSuperLoan()).thenReturn(config);

        // hbloandealLoanMapService.lightLendRouteFailedQuit 直接执行 Supplier
        when(hbloandealLoanMapService.lightLendRouteFailedQuit(any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        TryLendV2Resp result = lightRouteFailSuperLoanResolver.resolveLendProcess(buildTryLendV2Req());

        Assert.assertNotNull(result);
        Assert.assertEquals(TryLendV2NextStep.NEXT_STEP_TOAST_TOOLTIP, result.getNextStep());
        Assert.assertNotNull(result.getToastInfo());
        Assert.assertTrue(result.getToastInfo().getForce());
        Assert.assertTrue(result.getToastInfo().getDismissSelf());
        Assert.assertEquals(config.getRedirectTipText(), result.getToastInfo().getMessage());
        Assert.assertEquals(config.getSuperLoanPageUrl(), result.getToastInfo().getUrl());
        Assert.assertEquals(config.getTrackName(), result.getToastInfo().getTrackName());
    }

    @Test
    public void returnToastResp_withDismissSelfFalse() {
        when(lendV2CacheService.queryLendMatchV2(any())).thenReturn(buildLendMatchV2Resp(200, "0"));
        LightRouteFailSuperLoanConfig config = buildEnabledConfig();
        config.setToastDismissSelf("false");
        when(configs.getLightRouteFailSuperLoan()).thenReturn(config);

        when(hbloandealLoanMapService.lightLendRouteFailedQuit(any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        TryLendV2Resp result = lightRouteFailSuperLoanResolver.resolveLendProcess(buildTryLendV2Req());

        Assert.assertNotNull(result);
        Assert.assertFalse(result.getToastInfo().getDismissSelf());
    }

    @Test
    public void returnToastResp_withDismissSelfNull_defaultsTrue() {
        when(lendV2CacheService.queryLendMatchV2(any())).thenReturn(buildLendMatchV2Resp(200, "0"));
        LightRouteFailSuperLoanConfig config = buildEnabledConfig();
        config.setToastDismissSelf(null);
        when(configs.getLightRouteFailSuperLoan()).thenReturn(config);

        when(hbloandealLoanMapService.lightLendRouteFailedQuit(any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        TryLendV2Resp result = lightRouteFailSuperLoanResolver.resolveLendProcess(buildTryLendV2Req());

        Assert.assertNotNull(result);
        Assert.assertTrue(result.getToastInfo().getDismissSelf());
    }
}
