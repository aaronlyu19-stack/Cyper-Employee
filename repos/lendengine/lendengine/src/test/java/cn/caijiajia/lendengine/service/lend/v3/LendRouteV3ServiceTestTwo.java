package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionCommonLendRoutePerformer;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.service.LendBizCacheOperationImpl;
import cn.caijiajia.lendengine.mapper.TOssLogMapper;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class LendRouteV3ServiceTestTwo {

    @InjectMocks
    private LendRouteV3Service lendRouteV3Service;

    @Mock
    private LendengineFunctions lendengineFunctions;

    @Mock
    private Configs configs;

    @Mock
    private BizFlowStatelessClient bizFlowStatelessClient;

    @Mock
    private LendRouteV3FunctionService lendRouteV3FunctionService;

    @Mock
    private TOssLogMapper tOssLogMapper;

    @Mock
    private SyncOssService syncOssService;

    @Mock
    private BizDecisionCommonLendRoutePerformer commonLendRoutePerformer;

    private LendRouteV3Req req;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
//        bizType=CASH&bizSerial=7bfe59ec-1b67-4e70-853a-742da1ef0e4c&lendSource=APP&repayType=ANY_REPAY
//        &uid=3680b3d5-c0e6-4666-b87b-723fd9ee356e&p_b=300020&p_a=100190&p_d=101210&
//        lendAmount=1500000&assetType=HEAVY&stage=6&lendType=LOAN
        req = new LendRouteV3Req();
        req.setBizType(BizTypeCode.CASH.name());
        req.setBizSerial("7bfe59ec-1b67-4e70-853a-742da1ef0e4c");
        req.setLendSource(LendSourceCode.HB.name());
        req.setRepayType(RepaymentEnum.ANY_REPAY.name());
        req.setUid("3680b3d5-c0e6-4666-b87b-723fd9ee356e");
        req.setLendAmount(1500000);
        req.setStage(12);
        req.setAssetType(AssetTypeEnum.HEAVY.name());
        req.setLendType(LendTypeCode.LOAN.name());
        when(configs.getFunGraySwitchNew()).thenReturn(new FunSwitchSmartGrayConfig());
        when(lendengineFunctions.calcActualAccType(any(), any(), any(), any())).thenReturn(BizTypeCode.CASH.name());
        BizDecisionCommonLendRoutePerformer performer = new BizDecisionCommonLendRoutePerformer();
        Map<String, Object> map = new HashMap<>();
        map.put("channel", "HNB");
        map.put("decision_req_actual_annual_fee_rate", "0.2699");
        when(commonLendRoutePerformer.fetchReqFacts(any(), any())).thenReturn(map);
        Class<LendRouteV3Service> lendRouteV3ServiceClass = LendRouteV3Service.class;
        try {
            ILendBizCacheOperation fv = new LendBizCacheOperationImpl();
            Field lendBizCacheOperation = lendRouteV3ServiceClass.getDeclaredField("lendBizCacheOperation");
            lendBizCacheOperation.setAccessible(true);
            lendBizCacheOperation.set(lendRouteV3Service, fv);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testLendRoute() {
        LendRouteV3Resp lendRouteV3Resp = lendRouteV3Service.lendRoute(req);
        assert (!lendRouteV3Resp.isSuccess());
    }


}