package cn.caijiajia.lendengine.service.function;

import cn.caijiajia.bankgateway.common.bo.PreLendResp;
import cn.caijiajia.bankgateway.common.resp.NeedFaceDetectResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.bo.AssetBankBo;
import cn.caijiajia.lendengine.bo.SplitResultBo;
import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.req.CheckOpenAccountReq;
import cn.caijiajia.lendengine.common.req.LendNeedFaceDetectReq;
import cn.caijiajia.lendengine.common.req.PreLendApplyReq;
import cn.caijiajia.lendengine.configuration.CalcLendCashConfig;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LoanConfigBo;
import cn.caijiajia.lendengine.configuration.SplitParamsConfig;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.controller.FunctionController;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.impl.cache.CacheService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.impl.lend.LendUtilsTest;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author handian
 * @Date 2022/5/30 13:28
 * @Description:
 */
public class LendengineFunctionsTest extends BaseMockTest {

    @Mock
    LendUtils lendUtils;
    @InjectMocks
    private LendengineFunctions functions;
    @Mock
    private Configs configs;
    @Mock
    private DecisionClientService decisionClientService;
    @Mock
    private CacheService cacheService;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @InjectMocks
    private FunctionController functionController;

    @Mock
    private ModelMapper modelMapper;


    public void test() {
        Mockito.when(configs.getMockCutDay()).thenReturn(1);
        Mockito.when(configs.getCutDayStartHour()).thenReturn(1);
        functions.getSysDate();

        JSONObject json = new JSONObject();
        json.put("creditTimes", 10000);
        json.put("minCreditLimit", 10000);
        json.put("maxCreditLimit", 10000);
        Mockito.when(configs.getBankCreditLimit()).thenReturn(json);
        functions.getLimitForBosc(10000);

        HashMap<String, String> map = Maps.newHashMap();
        map.put(BankEnum.AIBANK.name(), BankEnum.AIBANKDCP.name());
        Mockito.when(configs.getMappingBank()).thenReturn(map);
        functions.isErrorBank(BankEnum.AIBANK.name(), BankEnum.AIBANKDCP.name());


        Mockito.when(decisionClientService.doRouteWithPathInfo(Mockito.any())).thenReturn(null);
        UserAccTypeCode userAccTypeCode = functions.getCurrentAccountType("abc", null);
        Assert.assertNotNull(userAccTypeCode);

        List<LendPurpose> lendPurpose = functions.getLendPurpose(null);
        Assert.assertNull(lendPurpose);


        LoanConfigBo loanConfigBo = new LoanConfigBo();
        Map<String, Map<String, String>> mapMap = Maps.newHashMap();
        Map<String, String> map1 = new HashMap<>();
        map1.put(BankEnum.FOCUS_LOAN.name(), "100");
        mapMap.put(ProductEnum.DS_CASH.name(), map1);
        loanConfigBo.setProductIdConfigs(mapMap);
        Mockito.when(configs.getLoanConfigBo()).thenReturn(loanConfigBo);
        Integer productId = functions.getProductId(null, ProductEnum.DS_CASH.name(), BankEnum.FOCUS_LOAN.name(), BankEnum.FOCUS_LOAN.name());
        Assert.assertNotNull(productId);


        LendUtilsTest test = new LendUtilsTest();
        test.isLightAssetMock(false);
        functions.getProductId(BizTypeCode.BALANCE_TRANSFER.name(), ProductEnum.BALANCE_TRANSFER_SUPER.name(), BankEnum.FOCUS_LOAN.name(), BankEnum.FOCUS_LOAN.name());

        Integer productId1 = functions.getProductId(BizTypeCode.CASH.name(), BusinessTypeEnum.TRAFFIC_TRANSFER.name(), BankEnum.FOCUS_LOAN.name(), BankEnum.FOCUS_LOAN.name());
        Assert.assertNull(productId1);

        Map<String, Map<Integer, Integer>> groupIdMapping = Maps.newConcurrentMap();

        Map<Integer, Integer> map2 = new HashMap<>();
        map2.put(1, 1);
        groupIdMapping.put(BankEnum.FOCUS_LOAN.name(), map2);
        loanConfigBo.setGroupIdMapping(groupIdMapping);
        Integer groupId = functions.getGroupId(BankEnum.FOCUS_LOAN.name(), 1);
        Assert.assertNotNull(groupId);

        functions.calcActualAccType(null, BizTypeCode.API_ASSET.name(), null, null);
        functions.calcActualAccType(null, BizTypeCode.FLASH_PAY.name(), null, null);
        functions.calcActualAccType(null, BizTypeCode.CREDIT_TRANSACTION.name(), null, null);
        functions.calcActualAccType(null, BizTypeCode.CASH.name(), null, null);
        functions.calcActualAccType(null, BizTypeCode.LARGE_LOAN.name(), null, null);


        CalcLendCashConfig calcLendCashConfig = new CalcLendCashConfig();
        calcLendCashConfig.setTaxRate("1");
        calcLendCashConfig.setTopAmount(1);
        Mockito.when(configs.getCalcRewardAmountConfig()).thenReturn(calcLendCashConfig);
        Integer integer = functions.calcRewardAmount(BigDecimal.ONE, 1, BigDecimal.ONE);
        Assert.assertNotNull(integer);

        CheckOpenAccountReq req = new CheckOpenAccountReq();
        req.setToken("abc");
        req.setBizType(BizTypeCode.FLASH_PAY.name());
        Mockito.when(configs.getNeedOpenAccountBanks()).thenReturn(Lists.newArrayList(BankEnum.FOCUS_LOAN.name()));
        Mockito.when(cacheService.get(Mockito.any())).thenReturn(json.toJSONString(SplitResultBo.builder().assetBankBos(Lists.newArrayList(AssetBankBo.builder().assetBank(BankEnum.FOCUS_LOAN.name()).build())).build()));
        Mockito.when(bankGatewayProxyService.openAcct(Mockito.any())).thenReturn(null);
        Mockito.when(configs.getSplitParamsConfig()).thenReturn(SplitParamsConfig.builder().cacheInterval(1).build());
        Mockito.doNothing().when(cacheService).set(Mockito.anyString(), Mockito.anyString(), Mockito.anyLong(), Mockito.any(TimeUnit.class));
        functions.checkOpenAccount(req);


        PreLendApplyReq applyReq = new PreLendApplyReq();
        functionController.preLend(applyReq);
        applyReq.setBank(BankEnum.FOCUS_LOAN.name());
        functionController.preLend(applyReq);

        PreLendResp lendResp = new PreLendResp();
        lendResp.setStatus("abc");
        Mockito.when(bankGatewayProxyService.preLend(Mockito.any())).thenReturn(lendResp);

        LendNeedFaceDetectReq lendNeedFaceDetectReq = new LendNeedFaceDetectReq();
        lendNeedFaceDetectReq.setBank(BankEnum.FOCUS_LOAN.name());
        lendNeedFaceDetectReq.setAssetId(BankEnum.FOCUS_LOAN.name());
        lendNeedFaceDetectReq.setCardNo("123");
        lendNeedFaceDetectReq.setExtParam(Maps.newHashMap());
        lendNeedFaceDetectReq.setIdNumber("1");
        lendNeedFaceDetectReq.setUid("abc");
        lendNeedFaceDetectReq.setUserMobile("110");
        lendNeedFaceDetectReq.setUserName("白富美");
        Mockito.when(bankGatewayProxyService.needFaceDetect(Mockito.any())).thenReturn(NeedFaceDetectResp.builder().build());
        functionController.needFaceDetect(lendNeedFaceDetectReq);


    }
}
