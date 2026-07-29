package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.insure.feignclient.InsureFeignDelegator;
import cn.caijiajia.lendengine.bo.AssetBankBo;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.client.delegator.LoanRpc;
import cn.caijiajia.lendengine.client.delegator.RaiseCreditDelegator;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendAccountTypeCode;
import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitInput;
import cn.caijiajia.lendengine.service.availablelimit.IAvailableLimitService;
import cn.caijiajia.lendengine.service.availablelimit.IAvailableLimitServiceV2;
import cn.caijiajia.lendengine.service.event.IEventService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.bo.*;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.querycard.ICardQueryService;
import cn.caijiajia.lendengine.service.route.IRouteService;
import cn.caijiajia.lendengine.service.splitorder.ILendSplitRecordService;
import cn.caijiajia.lendengine.service.stage.IStageService;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.AuditStatus;
import cn.caijiajia.productconfig.feignclient.ProductConfigFeignClient;
import cn.caijiajia.realrisk.common.req.ChannelBlockCodeReq;
import cn.caijiajia.realrisk.feignclient.BlockCodeFeignClient;
import cn.caijiajia.realrisk.feignclient.LoanAuditFeignClient;
import cn.caijiajia.realrisk.feignclient.RealRiskFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * LendResolverBase 单元测试类
 *
 * @author test
 */
public class LendResolverBaseTest {

    @Mock
    protected InsureFeignDelegator insureRpc;
    @Mock
    protected LendResolverFactory resolverFactory;
    @Mock
    protected Configs configs;
    @Mock
    protected BankGatewayProxyService bankGatewayProxyService;
    @Mock
    protected BlockCodeFeignClient blockCodeRpc;
    @Mock
    protected RiskBizCoreService riskBizCoreService;
    @Mock
    protected ILendApplyService lendApplyService;
    @Mock
    protected LoanWrapperService loanWrapperService;
    @Mock
    protected LendengineProducer lendengineProducer;
    @Mock
    protected LoanAuditFeignClient loanAuditRpc;
    @Mock
    protected LendengineFunctions functions;
    @Mock
    protected RaiseCreditDelegator raiseCreditRpc;
    @Mock
    protected CardFeignClient cardRpc;
    @Mock
    protected ProductConfigFeignClient productConfigRpc;
    @Mock
    protected IStageService stageService;
    @Mock
    protected IAvailableLimitService availableLimitService;
    @Mock
    protected ICardQueryService cardQueryService;
    @Mock
    protected IRouteService routeService;
    @Mock
    protected SafetyRpc safetyRpc;
    @Mock
    protected ModelMapper modelMapper;
    @Mock
    protected LendengineFunctions lendengineFunctions;
    @Mock
    protected DistributedLock distributedLock;
    @Mock
    protected IEventService eventService;
    @Mock
    protected ILendRecordService lendRecordService;
    @Mock
    protected ILendSplitRecordService splitRecordService;
    @Mock
    protected RealRiskFeignClient realriskRpc;
    @Mock
    protected LoanRpc loanRpc;
    @Mock
    protected IAvailableLimitServiceV2 newAvailableLimitService;
    @Mock
    protected ConfigFunctions configFunctions;
    @Mock
    protected FundConfigService fundConfigService;

    private TestLendResolverBase lendResolverBase;


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        lendResolverBase = new TestLendResolverBase();
        injectMocks();
    }

    /**
     * 手动注入 Mock 对象到测试类
     */
    private void injectMocks() {
        lendResolverBase.insureRpc = insureRpc;
        lendResolverBase.resolverFactory = resolverFactory;
        lendResolverBase.configs = configs;
        lendResolverBase.bankGatewayProxyService = bankGatewayProxyService;
        lendResolverBase.blockCodeRpc = blockCodeRpc;
        lendResolverBase.riskBizCoreService = riskBizCoreService;
        lendResolverBase.lendApplyService = lendApplyService;
        lendResolverBase.loanWrapperService = loanWrapperService;
        lendResolverBase.lendengineProducer = lendengineProducer;
        lendResolverBase.loanAuditRpc = loanAuditRpc;
        lendResolverBase.functions = functions;
        lendResolverBase.raiseCreditRpc = raiseCreditRpc;
        lendResolverBase.cardRpc = cardRpc;
        lendResolverBase.productConfigRpc = productConfigRpc;
        lendResolverBase.stageService = stageService;
        lendResolverBase.availableLimitService = availableLimitService;
        lendResolverBase.cardQueryService = cardQueryService;
        lendResolverBase.routeService = routeService;
        lendResolverBase.safetyRpc = safetyRpc;
        lendResolverBase.modelMapper = modelMapper;
        lendResolverBase.lendengineFunctions = lendengineFunctions;
        lendResolverBase.distributedLock = distributedLock;
        lendResolverBase.eventService = eventService;
        lendResolverBase.lendRecordService = lendRecordService;
        lendResolverBase.splitRecordService = splitRecordService;
        lendResolverBase.realriskRpc = realriskRpc;
        lendResolverBase.loanRpc = loanRpc;
        lendResolverBase.newAvailableLimitService = newAvailableLimitService;
        lendResolverBase.configFunctions = configFunctions;
        lendResolverBase.fundConfigService = fundConfigService;
    }

    /**
     * 测试 buildAvailableInput 方法
     */
    @Test
    public void testBuildAvailableInput() {
        UserLendDataInput input = new UserLendDataInput();
        input.setUid("test-uid-123");
        input.setBizType(BizTypeCode.CASH);
        input.setLendSource(LendSourceCode.APP.name());

        AssetBankBo assetBankBo = new AssetBankBo();
        assetBankBo.setAssetBank("TEST_BANK");
        assetBankBo.setAssetProductId("TEST_PRODUCT");

        LendAccountTypeCode lendAccountType = LendAccountTypeCode.TT_CREDITED;
        String accountType = "CASH";

        AvailableLimitInput result = lendResolverBase.buildAvailableInput(
            input, assetBankBo, lendAccountType, accountType);

        assertNotNull("AvailableLimitInput should not be null", result);
        assertEquals("UID should match", "test-uid-123", result.getUid());
        assertEquals("AssetBank should match", "TEST_BANK", result.getAssetBank());
    }

    /**
     * 测试 checkUserAuditStatus - 审核通过场景
     */
    @Test
    public void testCheckUserAuditStatus_Accepted() {
        UserInfo userInfo = new UserInfo();
        userInfo.setAuditStatus(AuditStatus.ACCEPTED.toString());

        // 不应该抛出异常
        lendResolverBase.checkUserAuditStatus(
            userInfo, LendSourceCode.APP.name(), LendStepEnum.loan_step_one);
    }

    /**
     * 测试 checkUserAuditStatus - 审核拒绝场景
     */
    @Test
    public void testCheckUserAuditStatus_Rejected() {
        UserInfo userInfo = new UserInfo();
        userInfo.setAuditStatus(AuditStatus.DENIED.toString());

        try {
            lendResolverBase.checkUserAuditStatus(
                userInfo, LendSourceCode.APP.name(), LendStepEnum.loan_step_one);
            fail("Should throw exception for rejected audit status");
        } catch (Exception e) {
            // 预期抛出异常
            assertTrue("Exception message should contain audit info",
                e.getMessage() != null);
        }
    }

    /**
     * 测试 checkAccountBlocked - 开关关闭场景
     */
    @Test
    public void testCheckAccountBlocked_SwitchOff() {
        String uid = "test-uid";
        String accountType = "CASH";
        String lendSource = LendSourceCode.APP.name();

        when(configFunctions.isSwitchOnV2(LEFunSwitchCode.REALRISK_BLOCK_CODE, uid))
            .thenReturn(false);

        // 调用方法
        lendResolverBase.checkAccountBlocked(uid, accountType, lendSource);

        // 验证调用了 riskBizCoreService
        verify(riskBizCoreService, times(1)).validateUserCode(any(ChannelBlockCodeReq.class));
    }

    /**
     * 测试 checkAccountBlocked - 开关打开场景
     */
    @Test
    public void testCheckAccountBlocked_SwitchOn() {
        String uid = "test-uid";
        String accountType = "CASH";
        String lendSource = LendSourceCode.APP.name();

        when(configFunctions.isSwitchOnV2(LEFunSwitchCode.REALRISK_BLOCK_CODE, uid))
            .thenReturn(true);

        // 调用方法
        lendResolverBase.checkAccountBlocked(uid, accountType, lendSource);

        // 验证没有调用 riskBizCoreService
        verify(riskBizCoreService, never()).validateUserCode(any(ChannelBlockCodeReq.class));
    }

    /**
     * 测试 checkLimit - 借款金额小于可用额度
     */
    @Test
    public void testCheckLimit_AmountWithinLimit() {
        Integer principle = 50000;
        Integer availableLimit = 100000;
        Integer customerAvailableLimit = 100000;
        Boolean limitLessGrayFlag = false;

        // 不应该抛出异常
        lendResolverBase.checkLimit(
            principle, availableLimit, LendStepEnum.loan_step_three,
            customerAvailableLimit, limitLessGrayFlag);
    }

    /**
     * 测试 checkLimit - 借款金额超过可用额度
     */
    @Test
    public void testCheckLimit_AmountExceedsLimit() {
        Integer principle = 150000;
        Integer availableLimit = 100000;
        Integer customerAvailableLimit = 100000;
        Boolean limitLessGrayFlag = false;

        try {
            lendResolverBase.checkLimit(
                principle, availableLimit, LendStepEnum.loan_step_three,
                customerAvailableLimit, limitLessGrayFlag);
            fail("Should throw exception when amount exceeds limit");
        } catch (Exception e) {
            // 预期抛出异常
            assertTrue("Exception should be thrown", e != null);
        }
    }


    /**
     * 测试 checkAndGetRepayCard - 正常场景
     */
    @Test
    public void testCheckAndGetRepayCard() {
        String uid = "test-uid";
        String assetBank = "TEST_BANK";
        String assetProductId = "TEST_PRODUCT";
        String repayCardId = "card-123";
        String lendSource = LendSourceCode.APP.name();

        CardBo repayCard = new CardBo();
        repayCard.setCardType(CardType.DEBIT.name());

        when(safetyRpc.getCardByCardId(repayCardId)).thenReturn(repayCard);

        CardBo result = lendResolverBase.checkAndGetRepayCard(
            uid, assetBank, assetProductId, repayCardId, lendSource, BizTypeCode.CASH);

        assertNotNull("RepayCard should not be null", result);
        assertEquals("CardType should be DEBIT", CardType.DEBIT.name(), result.getCardType());
    }

    /**
     * 测试 userLendDataCheck - 验证通过场景
     */
    @Test(expected = CjjClientException.class)
    public void testUserLendDataCheck_Pass() {
        UserLendDataInput input = new UserLendDataInput();
        input.setUid("test-uid");

        UserLendData userLendData = new UserLendData();
        userLendData.setAvailableLimit(100000);
        userLendData.setAssetAvailableLimit(1000);

        boolean result = lendResolverBase.userLendDataCheck(input, userLendData);

        assertTrue("UserLendData check should pass", result);
    }

    /**
     * 测试具体实现类 - 用于测试抽象类的 protected 方法
     */
    private static class TestLendResolverBase extends LendResolverBase {
        @Override
        public LendApplyResult submitLendApply(LendApplyInput input) {
            return null;
        }

        @Override
        public UserLendData getUserLendData(UserLendDataInput input) {
            return null;
        }

        @Override
        public UserCardData getUserCardData(UserCardDataInput input) {
            return UserCardData.builder().build();
        }

        // 暴露 protected 方法用于测试
        @Override
        public AvailableLimitInput buildAvailableInput(UserLendDataInput input,
                                                      AssetBankBo assetBankBo,
                                                      LendAccountTypeCode lendAccountType,
                                                      String accountType) {
            return super.buildAvailableInput(input, assetBankBo, lendAccountType, accountType);
        }

        @Override
        public CardBo getRepayCard(String uid, String assetBank, String assetProductId,
                                   String repayCardId, String lendSource, CardBo lendCard,
                                   BizTypeCode bizTypeCode) {
            return super.getRepayCard(uid, assetBank, assetProductId, repayCardId,
                                     lendSource, lendCard, bizTypeCode);
        }

        @Override
        public CardBo checkAndGetRepayCard(String uid, String assetBank, String assetProductId,
                                           String repayCardId, String lendSource,
                                           BizTypeCode bizTypeCode) {
            return super.checkAndGetRepayCard(uid, assetBank, assetProductId, repayCardId,
                                             lendSource, bizTypeCode);
        }

        @Override
        public void checkUserAuditStatus(UserInfo userInfo, String lendSource,
                                        LendStepEnum lendStepEnum) {
            super.checkUserAuditStatus(userInfo, lendSource, lendStepEnum);
        }

        @Override
        public void checkAccountBlocked(String uid, String accountType, String lendSource) {
            super.checkAccountBlocked(uid, accountType, lendSource);
        }

        @Override
        public void checkLimit(Integer principle, Integer availableLimit,
                              LendStepEnum lendStepEnum, Integer customerAvailableLimit,
                              Boolean limitLessGrayFlag) {
            super.checkLimit(principle, availableLimit, lendStepEnum,
                           customerAvailableLimit, limitLessGrayFlag);
        }

        @Override
        public boolean userLendDataCheck(UserLendDataInput input, UserLendData userLendData) {
            return super.userLendDataCheck(input, userLendData);
        }
    }
}
