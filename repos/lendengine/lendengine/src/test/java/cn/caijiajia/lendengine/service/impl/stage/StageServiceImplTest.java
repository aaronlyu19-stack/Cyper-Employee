package cn.caijiajia.lendengine.service.impl.stage;

import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.base.LeThreadLocal;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.StageConfig;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.stage.StageInput;
import cn.caijiajia.lendengine.service.stage.StageOutput;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import cn.caijiajia.productconfig.feignclient.ProductConfigFeignClient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class StageServiceImplTest {

    @InjectMocks
    private StageServiceImpl stageService;

    @Mock
    private Configs configs;
    @Mock
    private ProductConfigFeignClient productConfigRpc;
    @Mock
    private BankGatewayProxyService bankGatewayProxyService;
    @Mock
    private LendengineFunctions functions;
    @Mock
    private DecisionClientService decisionClientService;

    @Mock
    private MagicQueryApiService magicQueryApiService;

    private StageInput stageInput;
    private StageConfig stageConfig;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        stageInput = new StageInput();
        stageInput.setUid(UUID.randomUUID().toString());
        stageInput.setLendAmount(100000);
        stageInput.setLendType(LendTypeCode.LOAN);
        stageInput.setFocusFlow(false);
        stageInput.setBizType(BizTypeCode.CASH);
        stageInput.setAssetProductId("QINNOBANK_YNDF");
        stageInput.setAssetBank("QINNOBANK");
        stageConfig = new StageConfig();
        StageConfig.StageUnit stageUnit3 = new StageConfig.StageUnit();
        stageUnit3.setStage(3);
        stageUnit3.setDefaultStage(false);
        stageUnit3.setMax(1000000);
        stageUnit3.setMin(10000);
        stageUnit3.setText("3期");
        StageConfig.StageUnit stageUnit6 = new StageConfig.StageUnit();
        stageUnit6.setStage(6);
        stageUnit6.setDefaultStage(false);
        stageUnit6.setMax(1000000);
        stageUnit6.setMin(10000);
        stageUnit6.setText("6期");
        StageConfig.StageUnit stageUnit12 = new StageConfig.StageUnit();
        stageUnit12.setStage(12);
        stageUnit12.setDefaultStage(true);
        stageUnit12.setMax(1000000);
        stageUnit12.setMin(10000);
        stageUnit12.setText("12期");
        Map<String, List<StageConfig.StageUnit>> map = new HashMap<>();
        map.put("CASH", Arrays.asList(stageUnit3, stageUnit6, stageUnit12));
        stageConfig.setStageMaps(map);
        when(configs.getStageConfig()).thenReturn(stageConfig);
        when(configs.getStageConfigNew()).thenReturn(stageConfig);
        Map<String, LendRule> lendRuleMap = new HashMap<>();
        when(decisionClientService.doRouteWithPathInfo(any()))
                .thenReturn(DecisionRouteResp.builder().routeResult(LEConstants.DEFAULT).build());
    }


    @Test
    public void testCalcStageList() {
        StageOutput stageOutput = stageService.calcStageList(stageInput);
        assert (stageOutput != null);
        LeThreadLocal.setStageValidate(true);
        stageOutput = stageService.calcStageList(stageInput);
        assert (stageOutput != null);
        when(configs.getStageListUseRoute()).thenReturn(1);
        stageOutput = stageService.calcStageList(stageInput);
        assert (stageOutput != null);
        stageInput.setLendType(LendTypeCode.PRELOAN);
        stageOutput = stageService.calcStageList(stageInput);
        assert (stageOutput != null);
    }

}