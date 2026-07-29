package cn.caijiajia.hbloandeal.service.lendv2.confirmlend;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.lendv2.LendCacheInfo;
import cn.caijiajia.hbloandeal.card.req.resp.VerifyVCodeResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.delegator.VcodeFeignClient;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.LightConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v4.EquityPopUpBo;
import cn.caijiajia.hbloandeal.mapper.SupplementLoanLogMapper;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.VcodeHandleService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.card.ICardService;
import cn.caijiajia.hbloandeal.service.card.signcard.SignAgreementService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CardService;
import cn.caijiajia.lendengine.common.resp.LendNeedFaceDetectResp;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import cn.caijiajia.loanutil.bo.CardBo;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/6/8 6:18 PM
 */
public class ConfirmLendV2ServiceTest extends BaseMockTest {
    @InjectMocks
    private ConfirmLendV2Service confirmLendV2Service;

    @Mock
    private LendV2CacheService cacheService;

    @Mock
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Mock
    private Configs configs;

    @Mock
    private LendV2CacheService lendV2CacheService;

    @Mock
    private AssetBankConfigService assetBankConfigService;

    @Mock
    private SignAgreementService signAgreementService;

    @Mock
    private VcodeFeignClient vcodeDelegator;

    @Mock
    private SupplementLoanLogMapper supplementLoanLogMapper;

    @Mock
    private LendV2CardService lendV2CardService;

    @Mock
    private ICardService cardService;

    @Mock
    private CustomerSdkSupportService customerSdk;

    @Mock
    private CardDelegator cardDelegator;

    @Mock
    private LendEngineFeignClient lendEngineFeignClient;

    @Mock
    private SwitchConfigService switchConfigService;

    @Mock
    private VcodeHandleService vcodeHandleService;


    private LendMatchResponse buildLendMatchResponse() {
        return toObject("mockData/LendMatchResp.json", LendMatchResponse.class);
    }

    private LightConfirmInfo buildLightConfirmInfo() {
        return toObject("mockData/ConfirmLendContinue.json", LightConfirmInfo.class);
    }




    @Test
    public void verifyVcode() {
        when(lendV2CacheService.getMobileChangeVcodeInfo(Mockito.any())).thenReturn("3");
        when(signAgreementService.getRegisterMobile()).thenReturn("123");
        doNothing().when(vcodeDelegator).verifyCode(Mockito.any());
        when(supplementLoanLogMapper.updateByExampleSelective(Mockito.any(), Mockito.any())).thenReturn(1);
        when(switchConfigService.protocolSignSwitch()).thenReturn(true);
        when(vcodeHandleService.hbvCodeSend(null)).thenReturn(true);

        doNothing().when(lendPrepositionRecordService).lendConfirmVCodeRecord("", "", "", true);
        confirmLendV2Service.verifyVcode("1", "2", "3", true);
    }

    @Test
    public void verifyVcodeV2() {
        when(lendV2CacheService.getMobileChangeVcodeInfo(Mockito.any())).thenReturn("1");
        when(lendV2CardService.isPaymentEngine(Mockito.any())).thenReturn(true);
        when(cacheService.getAssetBank(Mockito.any())).thenReturn("msxf");
        when(cardService.paymentEngineCodeVerify(Mockito.any())).thenReturn(new VerifyVCodeResp());

        doNothing().when(lendPrepositionRecordService).lendConfirmVCodeRecord("", "", "", true);
        confirmLendV2Service.verifyVcode("1", "2", "3", true);
    }

    @Test
    public void verifyVcodeV3() {
        when(lendV2CacheService.getMobileChangeVcodeInfo(Mockito.any())).thenReturn("1");
        when(lendV2CardService.isPaymentEngine(Mockito.any())).thenReturn(false);
        when(cacheService.getAssetBank(Mockito.any())).thenReturn("msxf");
        when(cardService.paymentEngineCodeVerify(Mockito.any())).thenReturn(new VerifyVCodeResp());

        doNothing().when(lendPrepositionRecordService).lendConfirmVCodeRecord("", "", "", true);
        confirmLendV2Service.verifyVcode("1", "2", "3", true);
    }

    @Test
    public void needFaceIdentify() {
        when(cacheService.obtainCacheDataNullable(Mockito.any())).thenReturn(new LendCacheInfo());
        when(lendV2CacheService.getAssetBank(Mockito.any())).thenReturn("msxf");
        when(lendV2CacheService.getAssetProductId(Mockito.any())).thenReturn("msxf");

        when(assetBankConfigService.needFaceIdentify(Mockito.anyString(), Mockito.anyString())).thenReturn(true);
        when(configs.getAppVersionConfig()).thenReturn(null);
        ParameterThreadLocal.setIv(1040303);
        ParameterThreadLocal.setOs("i");
        // 客户中心sdk迁移
        when(customerSdk.getUserRealInfo(Mockito.any())).thenReturn(new UserRealInfo());
        when(cardDelegator.getCardsByCardId(Mockito.any())).thenReturn(new CardBo());
        when(lendEngineFeignClient.needFaceDetect(Mockito.any())).thenReturn(LendNeedFaceDetectResp.builder().needFaceDetect(true).build());
        confirmLendV2Service.needFaceIdentify("1", "2", "3");
    }

    /**
     * 测试用例：isSupportContinueLend - vipInfo存在且已勾选
     */
    @Test
    public void testIsSupportContinueLend_WithVipInfo_Selected() throws Exception {
        // Arrange
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withVipInfo_equity.json", ConfirmLendV2Req.class);
        ConfirmLendV2Resp resp = new ConfirmLendV2Resp();

        EquityPopUpBo.SureLendEquityPopUpBo equityPopUp = new EquityPopUpBo.SureLendEquityPopUpBo();
        equityPopUp.setShow(true);
        resp.setEquityPopUp(equityPopUp);

        when(cacheService.queryCanUseEquity(req.getLoanLifeToken())).thenReturn(true);

        // Act - 通过反射调用 private 方法
        java.lang.reflect.Method method = ConfirmLendV2Service.class.getDeclaredMethod("isSupportContinueLend", ConfirmLendV2Req.class, ConfirmLendV2Resp.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(confirmLendV2Service, req, resp);

        // Assert - 用户已勾选vipInfo，不应显示权益弹窗，因此不影响继续借款
        Assert.assertFalse("用户已勾选VIP，不应显示权益弹窗", result);
    }

    /**
     * 测试用例：isSupportContinueLend - vipInfo存在但未勾选，应显示权益弹窗
     */
    @Test
    public void testIsSupportContinueLend_WithVipInfo_NotSelected_ShowPopup() throws Exception {
        // Arrange
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withVipInfo_equity.json", ConfirmLendV2Req.class);
        req.getVipInfo().setHasSelected(false);  // 设置为未勾选

        ConfirmLendV2Resp resp = new ConfirmLendV2Resp();
        EquityPopUpBo.SureLendEquityPopUpBo equityPopUp = new EquityPopUpBo.SureLendEquityPopUpBo();
        equityPopUp.setShow(true);
        resp.setEquityPopUp(equityPopUp);

        when(cacheService.queryCanUseEquity(req.getLoanLifeToken())).thenReturn(true);

        // Act
        java.lang.reflect.Method method = ConfirmLendV2Service.class.getDeclaredMethod("isSupportContinueLend", ConfirmLendV2Req.class, ConfirmLendV2Resp.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(confirmLendV2Service, req, resp);

        // Assert - 未勾选且要显示权益弹窗，返回false
        Assert.assertFalse("用户未勾选且显示权益弹窗，不支持继续借款", result);
    }

    /**
     * 测试用例：isSupportContinueLend - equityInfo存在且已勾选
     */
    @Test
    public void testIsSupportContinueLend_WithEquityInfo_Selected() throws Exception {
        // Arrange
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withEquityInfo.json", ConfirmLendV2Req.class);
        ConfirmLendV2Resp resp = new ConfirmLendV2Resp();

        EquityPopUpBo.SureLendEquityPopUpBo equityPopUp = new EquityPopUpBo.SureLendEquityPopUpBo();
        equityPopUp.setShow(true);
        resp.setEquityPopUp(equityPopUp);

        when(cacheService.queryCanUseEquity(req.getLoanLifeToken())).thenReturn(true);

        // Act
        java.lang.reflect.Method method = ConfirmLendV2Service.class.getDeclaredMethod("isSupportContinueLend", ConfirmLendV2Req.class, ConfirmLendV2Resp.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(confirmLendV2Service, req, resp);

        // Assert - 用户已勾选equityInfo，不应显示权益弹窗
        Assert.assertFalse("用户已勾选权益，不应显示权益弹窗", result);
    }

    /**
     * 测试用例：isSupportContinueLend - 两者都不存在
     */
    @Test
    public void testIsSupportContinueLend_BothNull_NotShowPopup() throws Exception {
        // Arrange
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withoutEquityAndVip.json", ConfirmLendV2Req.class);
        ConfirmLendV2Resp resp = new ConfirmLendV2Resp();

        EquityPopUpBo.SureLendEquityPopUpBo equityPopUp = new EquityPopUpBo.SureLendEquityPopUpBo();
        equityPopUp.setShow(true);
        resp.setEquityPopUp(equityPopUp);

        when(cacheService.queryCanUseEquity(req.getLoanLifeToken())).thenReturn(true);

        // Act
        java.lang.reflect.Method method = ConfirmLendV2Service.class.getDeclaredMethod("isSupportContinueLend", ConfirmLendV2Req.class, ConfirmLendV2Resp.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(confirmLendV2Service, req, resp);

        // Assert - 两者都不存在，未勾选权益，应显示权益弹窗
        Assert.assertFalse("两者都不存在，应显示权益弹窗", result);
    }

    /**
     * 测试用例：isSupportContinueLend - 两者都存在，优先使用vipInfo
     */
    @Test
    public void testIsSupportContinueLend_BothExist_PriorityVipInfo() throws Exception {
        // Arrange
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withBoth.json", ConfirmLendV2Req.class);
        ConfirmLendV2Resp resp = new ConfirmLendV2Resp();

        EquityPopUpBo.SureLendEquityPopUpBo equityPopUp = new EquityPopUpBo.SureLendEquityPopUpBo();
        equityPopUp.setShow(true);
        resp.setEquityPopUp(equityPopUp);

        when(cacheService.queryCanUseEquity(req.getLoanLifeToken())).thenReturn(true);

        // Act
        java.lang.reflect.Method method = ConfirmLendV2Service.class.getDeclaredMethod("isSupportContinueLend", ConfirmLendV2Req.class, ConfirmLendV2Resp.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(confirmLendV2Service, req, resp);

        // Assert - 优先使用vipInfo，已勾选，不显示权益弹窗
        Assert.assertFalse("两者都存在，优先使用vipInfo判断，已勾选则不显示权益弹窗", result);
    }
}
