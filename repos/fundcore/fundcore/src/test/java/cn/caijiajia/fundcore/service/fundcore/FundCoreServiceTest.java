package cn.caijiajia.fundcore.service.fundcore;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.common.req.*;
import cn.caijiajia.bankgateway.common.resp.*;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.credit.CreditAccountRespExtend;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.consumer.credit.CreditLimitChangesService;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.availablestage.AvailableStageFactory;
import cn.caijiajia.fundcore.service.fundcore.bindcard.CommonBindCardService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingDataFixService;
import cn.caijiajia.fundcore.service.fundcore.clearing.query.ClearingRepayQueryService;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingDataSyncService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.SupportBankCardFactory;
import cn.caijiajia.fundcore.service.fundcore.contract.multi.MultiContractUrlServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.contract.thridurl.ContractUrlServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.*;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.FundCreditAccessService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.ContractEsignSelector;
import cn.caijiajia.fundcore.service.fundcore.face.FaceCheckService;
import cn.caijiajia.fundcore.service.fundcore.lend.pre.PreLendService;
import cn.caijiajia.fundcore.service.fundcore.lend.synPlan.SynPlanToFundService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.ILendTrialService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.LendTrialFactory;
import cn.caijiajia.fundcore.service.fundcore.openacct.OpenAcctService;
import cn.caijiajia.fundcore.service.fundcore.openacct.OpenAcctServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.order.OrderQueryServiceFacotry;
import cn.caijiajia.fundcore.service.fundcore.order.OrderStatusChangeService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.parser.ReconFileParser;
import cn.caijiajia.fundcore.service.fundcore.reexChange.impl.OrderReexChangeService;
import cn.caijiajia.fundcore.service.fundcore.repay.defaultCard.DefaultCardServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.message.BuyBackService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.pre.PreRepayFactory;
import cn.caijiajia.fundcore.service.fundcore.risk.CommonAdmissionServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.riskcontrol.UniteRiskControlService;
import cn.caijiajia.fundcore.service.fundcore.setdefaultcard.SetDefaultCardFactory;
import cn.caijiajia.fundcore.service.fundcore.settle.SettleAmountGroup;
import cn.caijiajia.fundcore.service.fundcore.settlecert.SettleCertServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.supplement.SupplementQueryServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.trustplan.impl.TrustPlanServiceImpl;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public class FundCoreServiceTest extends BaseMockTest {

    @InjectMocks
    FundCoreService service;
    @Mock
    private LendTrialFactory lendTrialFactory;
    @Mock
    private SupportBankCardFactory supportBankCardFactory;
    @Mock
    private DefaultCardServiceFactory defaultCardServiceFactory;
    @Mock
    private PreRepayFactory preRepayFactory;
    @Mock
    private CommonBindCardService commonBindCardService;
    @Mock
    private CommonConfigs commonConfigs;
    @Mock
    private TrustPlanServiceImpl trustPlanService;
    @Mock
    private ReconFileParser reconFileParser;
    @Mock
    private CreditAccountServiceFactory creditAccountServiceFactory;
    @Mock
    private UniteRiskControlService uniteRiskControlService;
    @Mock
    private OrderQueryServiceFacotry orderQueryServiceFacotry;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private CommonAdmissionServiceFactory commonAdmissionServiceFactory;
    @Mock
    private FundCreditAccessService fundCreditAccessService;
    @Mock
    private SettleAmountGroup settleAmountGroup;
    @Mock
    private ContractEsignSelector contractEsignSelector;
    @Mock
    private BankInfoConfigs bankInfoConfigs;
    @Mock
    private OrderReexChangeService orderReexChangeService;
    @Mock
    private OrderStatusChangeService orderStatusChangeService;
    @Mock
    private OpenAcctServiceFactory openAcctServiceFactory;
    @Mock
    private List<PreLendService> preLendServiceList;
    @Mock
    private ContractUrlServiceFactory contractUrlServiceFactory;
    @Mock
    private IncomeNotifyServiceFactory incomeNotifyServiceFactory;
    @Mock
    private FaceCheckService faceCheckService;
    @Mock
    private SettleCertServiceFactory settleCertServiceFactory;
    @Mock
    private SetDefaultCardFactory setDefaultCardFactory;

    @Mock
    private MultiContractUrlServiceFactory multiContractUrlServiceFactory;

    @Mock
    private AvailableStageFactory availableStageFactory;
    @Mock
    private LightAssetCreditService lightAssetCreditService;

    @Mock
    private CustomerLevelServiceFactory customerLevelServiceFactory;

    @Mock
    private ValidationLogService validationLogService;
    @Mock
    private CreditAccessService creditAccessService;
    @Mock
    private CommonCreditSubmitService commonCreditSubmitService;

    @Mock
    private StageService stageService;

    @Mock
    private ClearingDataSyncService clearingDataSyncService;

    @Mock
    private FundConfigService fundConfigService;

    @Mock
    private CreditLimitChangesService creditLimitChangesService;

    @Mock
    private SynPlanToFundService synPlanToFundService;
    @Mock
    private RedisSerivce redisSerivce;
    @Mock
    private BuyBackService buyBackService;
    @Mock
    private MixedCreditFlowService mixedCreditFlowService;
    @Mock
    private ClearingDataFixService clearingDataFixService;

    @Mock
    private SupplementQueryServiceFactory supplementQueryServiceFactory;

    @Mock
    private ClearingRepayQueryService clearingRepayQueryService;
    @Mock
    private BfFlowService bfFlowService;
    @Mock
    private IRepayService repayService;
    

    @Test
    public void openAcct() {
        when(openAcctServiceFactory.getService(isNull())).thenReturn(new OpenAcctService() {
            @Override
            public OpenAcctResp openAcct(OpenAcctReq openAcctReq) {
                return null;
            }
        });
        service.openAcct(new OpenAcctReq());
    }


    @Test
    public void applyCredit() {
        when(creditAccountServiceFactory.getCreditAccountService(anyString())).thenReturn(new ICreditAccountService() {
            @Override
            public ApplyCreditResp applyCredit(ApplyCreditReq applyCreditReq) {
                return null;
            }

            @Override
            public CreditAccountResp getCreditAccountInfo(CreditAccountReq req) {
                return null;
            }

            @Override
            public CreditAccountRespExtend getCreditAccountInfoCommon(CreditAccountReq req) {
                return null;
            }

            @Override
            public CreditInfoMsg queryCreditInfo(CreditInfoDto creditInfoDto) {
                return null;
            }
        });
        ApplyCreditReq applyCreditReq = new ApplyCreditReq();
        applyCreditReq.setBankEnum(BankEnum.AIBANK);
        service.applyCredit(applyCreditReq);
    }

    @Test
    public void queryStageOrderTrialInfo() {
        when(lendTrialFactory.getService(anyString())).thenReturn(new ILendTrialService() {
            @Override
            public StageOrderTrialResp makeStageOrderTrial(StageOrderTrialReq trialReq) {
                return null;
            }
        });
        StageOrderTrialReq stageOrderTrialReq = new StageOrderTrialReq();
        stageOrderTrialReq.setBank(BankEnum.AIBANKMT.name());
        service.queryStageOrderTrialInfo(stageOrderTrialReq);
    }

    @Test(expected = CjjClientException.class )
    public void tryBindCard() {
        service.tryBindCard(new TryBindCardReq());
    }

    @Test
    public void confirmBindCard() {
    }

    @Test
    public void handleESignResultMsg() {
    }

    @Test
    public void preRepay() {
    }

    @Test
    public void queryCreditInfo() {
    }

    @Test
    public void getCreditAccountInfo() {
    }

    @Test
    public void getCreditAccountInfoCommon() {
    }

    @Test
    public void changeAccountStatus() {
    }

    @Test
    public void getAvailableStages() {
    }

    @Test
    public void buildCreditInfoMsg() {
    }

    @Test
    public void getUncleared() {
    }

    @Test
    public void testGetUncleared() {
    }

    @Test
    public void getDefaultCardInfo() {
    }

    @Test
    public void needFaceDetect() {
    }

    @Test
    public void querySupportBank() {
    }

    @Test
    public void queryValidationInfo() {
    }

    @Test
    public void queryTrustAccount() {
    }

    @Test
    public void queryTrustAssetId() {
    }

    @Test
    public void getLoanUse() {
    }

    @Test
    public void applyCreditPortrait() {
    }

    @Test
    public void parseRecon() {
    }

    @Test
    public void orderReexChangeApply() {
    }

    @Test
    public void orderReexChangeQuery() {
    }

    @Test
    public void getOrderInfos() {
    }

    @Test
    public void queryTradeStatus() {
    }

    @Test
    public void getStageOrder() {
    }

    @Test
    public void testGetStageOrder() {
    }

    @Test
    public void queryAdmissionResult() {
    }

    @Test
    public void queryCreditAccess() {
    }

    @Test
    public void getFundCanSettleAmount() {
    }

    @Test
    public void buyBack() {
    }

    @Test
    public void getContractParams() {
    }

    // ======================== verifySmsCode 测试 ========================

    @Test
    public void verifySmsCode_flowInfoNotFound_returnFail() {
        VerifyCodeReq req = VerifyCodeReq.builder().bizSerial("BIZ001").vCode("123456").build();
        when(bfFlowService.queryBfFlow("BIZ001", BizFlowStatus.PAUSED)).thenReturn(null);

        VerifyCodeResp resp = service.verifySmsCode(req);

        Assert.assertEquals(StatusEnum.FAIL.name(), resp.getVerifyResult());
        Assert.assertEquals("流程参数获取失败", resp.getFailReason());
    }

    @Test
    public void verifySmsCode_requestParamBlank_returnFail() {
        VerifyCodeReq req = VerifyCodeReq.builder().bizSerial("BIZ001").vCode("123456").build();
        BfFlowInfo flowInfo = new BfFlowInfo();
        flowInfo.setRequestParam("");
        when(bfFlowService.queryBfFlow("BIZ001", BizFlowStatus.PAUSED)).thenReturn(flowInfo);

        VerifyCodeResp resp = service.verifySmsCode(req);

        Assert.assertEquals(StatusEnum.FAIL.name(), resp.getVerifyResult());
        Assert.assertEquals("流程参数获取失败", resp.getFailReason());
    }

    @Test
    public void verifySmsCode_valueBlank_returnFail() {
        VerifyCodeReq req = VerifyCodeReq.builder().bizSerial("BIZ001").vCode("123456").build();
        BfFlowInfo flowInfo = new BfFlowInfo();
        flowInfo.setRequestParam(JSON.toJSONString(Collections.singletonMap("value", "")));
        when(bfFlowService.queryBfFlow("BIZ001", BizFlowStatus.PAUSED)).thenReturn(flowInfo);

        VerifyCodeResp resp = service.verifySmsCode(req);

        Assert.assertEquals(StatusEnum.FAIL.name(), resp.getVerifyResult());
        Assert.assertEquals("验码参数解析失败", resp.getFailReason());
    }

    @Test
    public void verifySmsCode_repayApplyFail_returnFail() {
        RepayTransBo repayTransBo = buildMockRepayTransBo();
        VerifyCodeReq req = VerifyCodeReq.builder().bizSerial("BIZ001").vCode("123456").build();
        BfFlowInfo flowInfo = buildFlowInfoWithRepayTransBo(repayTransBo);
        when(bfFlowService.queryBfFlow("BIZ001", BizFlowStatus.PAUSED)).thenReturn(flowInfo);

        RepayResult failResult = RepayResult.builder().status(StatusEnum.FAIL).build();
        when(repayService.repayApply(any(RepayTransBo.class))).thenReturn(failResult);

        VerifyCodeResp resp = service.verifySmsCode(req);

        Assert.assertEquals(StatusEnum.FAIL.name(), resp.getVerifyResult());
        Assert.assertEquals("验码失败", resp.getFailReason());
    }

    @Test
    public void verifySmsCode_success_clearHoldKey() {
        RepayTransBo repayTransBo = buildMockRepayTransBo();
        VerifyCodeReq req = VerifyCodeReq.builder().bizSerial("BIZ001").vCode("123456").build();
        BfFlowInfo flowInfo = buildFlowInfoWithRepayTransBo(repayTransBo);
        when(bfFlowService.queryBfFlow("BIZ001", BizFlowStatus.PAUSED)).thenReturn(flowInfo);

        RepayResult successResult = RepayResult.builder().status(StatusEnum.SUCCESS).build();
        when(repayService.repayApply(any(RepayTransBo.class))).thenReturn(successResult);

        VerifyCodeResp resp = service.verifySmsCode(req);

        Assert.assertEquals(StatusEnum.SUCCESS.name(), resp.getVerifyResult());
        Assert.assertNull(resp.getFailReason());
        Mockito.verify(redisSerivce).delete(anyString());
    }

    private RepayTransBo buildMockRepayTransBo() {
        RepayReq repayReq = new RepayReq();
        return RepayTransBo.builder()
                .bank("TEST_BANK")
                .bizSerial("BIZ001")
                .repayReq(repayReq)
                .build();
    }

    private BfFlowInfo buildFlowInfoWithRepayTransBo(RepayTransBo repayTransBo) {
        Map<String, String> params = new HashMap<>();
        params.put("value", JSON.toJSONString(repayTransBo));
        BfFlowInfo flowInfo = new BfFlowInfo();
        flowInfo.setRequestParam(JSON.toJSONString(params));
        return flowInfo;
    }
}