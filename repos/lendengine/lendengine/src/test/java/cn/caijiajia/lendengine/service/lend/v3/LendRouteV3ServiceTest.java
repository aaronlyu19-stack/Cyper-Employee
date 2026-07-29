package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionCommonLendRoutePerformer;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.service.LendBizCacheOperationImpl;
import cn.caijiajia.lendengine.mapper.TOssLogMapper;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class LendRouteV3ServiceTest {

    @Mock
    LendengineFunctions lendengineFunctions;
    @Mock
    Configs configs;
    @Mock
    BizFlowStatelessClient bizFlowStatelessClient;
    @Mock
    LendRouteV3FunctionService lendRouteV3FunctionService;
    @Mock
    TOssLogMapper tOssLogMapper;
    @Mock
    SyncOssService syncOssService;
    @InjectMocks
    private LendRouteV3Service lendRouteV3Service;
    @Mock
    private BizDecisionCommonLendRoutePerformer commonLendRoutePerformer;

    private static void testResp(LendRouteV3Req req, LendRouteV3Resp expectedResp, LendRouteV3Resp actualResp) {
        LendRouteV3Resp arrangedResp = JSON.parseObject(JSON.toJSONString(actualResp), LendRouteV3Resp.class);
        LendRouteV3Service.doArrangeResp(req, arrangedResp);
        Assert.assertEquals(expectedResp, arrangedResp);
    }

    private static LendRouteV3Resp resolveRepayType(LendRouteV3Resp resp, RepaymentEnum repayType, boolean enabled, boolean defaulted) {
        resp = JSON.parseObject(JSON.toJSONString(resp), LendRouteV3Resp.class);
        if (resp.getRepayTypList() == null) {
            resp.setRepayTypList(Lists.newArrayList());
        }
        if (resp.getRepayTypList().stream().noneMatch(repayTypeBoV3 -> repayType.name().equals(repayTypeBoV3.getRepayTypCode()))) {
            resp.getRepayTypList().add(buildRepayType(repayType, enabled, defaulted));
            return resp;
        }
        resp.getRepayTypList().stream().filter(repayTypeBoV3 -> repayType.name().equals(repayTypeBoV3.getRepayTypCode()))
                .forEach(repayTypeBoV3 -> {
                    repayTypeBoV3.setEnable(enabled);
                    repayTypeBoV3.setDefaultRepay(defaulted);
                });
        return resp;
    }

    private static LendRouteV3Resp resolveStage(LendRouteV3Resp resp, RepaymentEnum repayType, int stage, boolean enabled, boolean defaulted) {
        resp = JSON.parseObject(JSON.toJSONString(resp), LendRouteV3Resp.class);
        resp.getRepayTypList().stream()
                .filter(repayTypeBoV3 -> repayType.name().equals(repayTypeBoV3.getRepayTypCode()))
                .forEach(repayTypeBoV3 -> addStage(repayTypeBoV3, stage, enabled, defaulted));
        return resp;
    }

    private static LendRouteV3Resp resolveOuterStage(LendRouteV3Resp resp, Integer stageInput, boolean enabled, boolean defaulted) {
        resp = JSON.parseObject(JSON.toJSONString(resp), LendRouteV3Resp.class);
        if (resp.getStageList() == null) {
            resp.setStageList(Lists.newArrayList());
        }
        if (resp.getStageList().stream().noneMatch(stageBoV3 -> stageInput.equals(stageBoV3.getStage()))) {
            resp.getStageList().add(buildStageBo(stageInput, enabled, defaulted));
            return resp;
        }
        resp.getStageList().stream().filter(stageBoV3 -> stageInput.equals(stageBoV3.getStage()))
                .forEach(stageBoV3 -> {
                    stageBoV3.setEnable(enabled);
                    stageBoV3.setDefaultStage(defaulted);
                });
        return resp;
    }

    private static void addStage(RepayTypeBoV3 repayTypeBoV3, Integer stage, boolean enabled, boolean defaulted) {
        if (repayTypeBoV3.getStageBoV3List() == null) {
            repayTypeBoV3.setStageBoV3List(Lists.newArrayList());
        }
        if (repayTypeBoV3.getStageBoV3List().stream().noneMatch(stageBoV3 -> stage.equals(stageBoV3.getStage()))) {
            repayTypeBoV3.getStageBoV3List().add(buildStageBo(stage, enabled, defaulted));
            return;
        }
        repayTypeBoV3.getStageBoV3List().stream().filter(stageBoV3 -> stage.equals(stageBoV3.getStage()))
                .forEach(stageBoV3 -> {
                    stageBoV3.setEnable(enabled);
                    stageBoV3.setDefaultStage(defaulted);
                });
    }

    private static RepayTypeBoV3 buildRepayType(RepaymentEnum repayType, boolean enabled, boolean defaulted) {
        RepayTypeBoV3 repayTypeBoV3 = new RepayTypeBoV3();
        repayTypeBoV3.setRepayTypCode(repayType.name());
        repayTypeBoV3.setEnable(enabled);
        repayTypeBoV3.setDefaultRepay(defaulted);
        return repayTypeBoV3;
    }

    private static StageBoV3 buildStageBo(Integer stage, boolean enabled, boolean defaulted) {
        StageBoV3 stageBoV3 = new StageBoV3();
        stageBoV3.setStage(stage);
        stageBoV3.setEnable(enabled);
        stageBoV3.setDefaultStage(defaulted);
        return stageBoV3;
    }

    @Test
    public void testDoArrangeResp1() {
        LendRouteV3Req req = new LendRouteV3Req();
        req.setRepayType(RepaymentEnum.ANY_REPAY.name());
        req.setStage(18);
        LendRouteV3Resp actualResp = new LendRouteV3Resp();
        testResp(req, actualResp, actualResp);

        actualResp = resolveRepayType(actualResp, RepaymentEnum.PLAN_REPAY, true, false);
        testResp(req, actualResp, actualResp);

        actualResp = resolveRepayType(actualResp, RepaymentEnum.ANY_REPAY, true, true);
        testResp(req, actualResp, actualResp);

        actualResp = resolveStage(actualResp, RepaymentEnum.ANY_REPAY, 3, true, false);
        testResp(req, actualResp, actualResp);

        actualResp = resolveStage(actualResp, RepaymentEnum.ANY_REPAY, 12, true, false);
        testResp(req, actualResp, actualResp);

        actualResp = resolveStage(actualResp, RepaymentEnum.ANY_REPAY, 12, true, true);
        actualResp = resolveStage(actualResp, RepaymentEnum.ANY_REPAY, 18, true, false);

        actualResp = resolveOuterStage(actualResp, 3, true, false);
        actualResp = resolveOuterStage(actualResp, 12, true, true);
        actualResp = resolveOuterStage(actualResp, 18, true, false);

        LendRouteV3Resp expectedResp = cloneResp(actualResp);
        expectedResp = resolveStage(expectedResp, RepaymentEnum.ANY_REPAY, 18, false, false);
        expectedResp = resolveOuterStage(expectedResp, 18, false, false);
        testResp(req, expectedResp, actualResp);
    }

    @Test
    public void testDoArrangeResp2() {
        LendRouteV3Req req = new LendRouteV3Req();
        req.setRepayType(RepaymentEnum.PLAN_REPAY.name());
        req.setStage(18);

        LendRouteV3Resp actualResp = new LendRouteV3Resp();
        actualResp = resolveRepayType(actualResp, RepaymentEnum.PLAN_REPAY, true, false);
        actualResp = resolveStage(actualResp, RepaymentEnum.ANY_REPAY, 3, true, false);
        actualResp = resolveStage(actualResp, RepaymentEnum.ANY_REPAY, 12, true, true);
        actualResp = resolveStage(actualResp, RepaymentEnum.ANY_REPAY, 18, true, false);
        actualResp = resolveRepayType(actualResp, RepaymentEnum.ANY_REPAY, true, true);
        actualResp = resolveStage(actualResp, RepaymentEnum.ANY_REPAY, 3, true, false);
        actualResp = resolveStage(actualResp, RepaymentEnum.ANY_REPAY, 12, true, true);
        actualResp = resolveStage(actualResp, RepaymentEnum.ANY_REPAY, 18, true, false);

        actualResp = resolveOuterStage(actualResp, 3, true, false);
        actualResp = resolveOuterStage(actualResp, 12, true, true);
        actualResp = resolveOuterStage(actualResp, 18, true, false);

        LendRouteV3Resp expectedResp = cloneResp(actualResp);
        expectedResp = resolveRepayType(expectedResp, RepaymentEnum.PLAN_REPAY, false, false);
        expectedResp = resolveStage(expectedResp, RepaymentEnum.ANY_REPAY, 18, false, false);
        expectedResp = resolveOuterStage(expectedResp, 18, false, false);
        testResp(req, expectedResp, actualResp);

        actualResp = resolveOuterStage(actualResp, 12, true, false);
        expectedResp = resolveOuterStage(expectedResp, 12, true, false);
        expectedResp = resolveOuterStage(expectedResp, 18, true, false);
        testResp(req, expectedResp, actualResp);
    }

    LendRouteV3Resp cloneResp(LendRouteV3Resp resp) {
        return JSON.parseObject(JSON.toJSONString(resp), LendRouteV3Resp.class);
    }

    @Before
    public void init() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        Field lendBizCacheOperation = LendRouteV3Service.class.getDeclaredField("lendBizCacheOperation");
        lendBizCacheOperation.setAccessible(true);
        lendBizCacheOperation.set(lendRouteV3Service, new LendBizCacheOperationImpl());
        when(bizFlowStatelessClient.runBizFlow(any())).thenReturn(new BizflowResp());
    }

    @Test
    public void lendRoute() {
        LendRouteV3Req req = new LendRouteV3Req();
        req.setLendAmount(100000);
        req.setUid("81d7c261-40f2-4c11-bc94-5ac58612b4b6");
        req.setStage(6);
        req.setAssetType("HEAVY");
        req.setRepayType(RepaymentEnum.PLAN_REPAY.name());
        req.setBizSerial(UUID.randomUUID().toString());
        req.setLendSource("HB");
        req.setBizType("CASH");
        req.setProductCd("CASH");
        lendRouteV3Service.lendRoute(req);
    }

}