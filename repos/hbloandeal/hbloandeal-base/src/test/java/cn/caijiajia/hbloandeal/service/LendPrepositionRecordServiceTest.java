package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AssetBo;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.resp.PbcAgreementResp;
import cn.caijiajia.hbloandeal.lend.v2.common.CouponDto;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.StageInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.UserProfessionBo;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.*;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.enjoypay.EnjoyPayDefaultSetCardService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.light.LightManageService;
import cn.caijiajia.hbloandeal.service.lendv4.LoanAmountService;
import cn.caijiajia.lendengine.common.bo.BankInfoBo;
import cn.caijiajia.lendengine.common.bo.LightLendInfo;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.riskbizcore.common.resp.RiskBizBlockResp;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for LendPrepositionRecordService
 *
 * @author 张能华
 * @date 2025-10-30
 */
public class LendPrepositionRecordServiceTest extends BaseMockTest {

    @InjectMocks
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Mock
    private LendV2CacheService cacheService;

    @Mock
    private Configs configs;

    @Mock
    private LightManageService lightManageService;

    @Mock
    private EnjoyPayDefaultSetCardService defaultSetCardService;

    @Mock
    private LogMonitorService logMonitorService;

    @Mock
    private LoanAmountService loanAmountService;

    @Test
    public void testInitRecord() {
        // Given
        TryLendV2Req req = new TryLendV2Req();
        req.setUid("testUid123");
        req.setBizType("normalLend");
        req.setAccountType(AccountType.ACCOUNT_TYPE_HEAVY);

        // Mock ParameterThreadLocal
        mockParameterThreadLocal();

        // When
        LendPrepositionRecord record = lendPrepositionRecordService.initRecord(req);

        // Then
        Assert.assertNotNull(record);
        Assert.assertEquals("testUid123", record.getUid());
        Assert.assertEquals(LendPrepositionRecordService.LEND_STEP_TRY_LEND, record.getLendStep());
        Assert.assertEquals("normalLend", record.getBsyType());
        Assert.assertEquals(AccountType.ACCOUNT_TYPE_HEAVY, record.getAccountTypeLink());
    }

    @Test
    public void testInitRecordWithNullAccountType() {
        // Given
        TryLendV2Req req = new TryLendV2Req();
        req.setUid("testUid123");
        req.setBizType("normalLend");
        req.setAccountType(null);

        mockParameterThreadLocal();

        // When
        LendPrepositionRecord record = lendPrepositionRecordService.initRecord(req);

        // Then
        Assert.assertNotNull(record);
        Assert.assertEquals("未知", record.getAccountTypeLink());
    }

    @Test
    public void testQueryRecord() {
        // Given
        String requestId = "req123";
        LendPrepositionRecord mockRecord = new LendPrepositionRecord();
        mockRecord.setUid("testUid");

        mockParameterThreadLocal();
        when(cacheService.queryCacheTryLendPreposition(requestId)).thenReturn(mockRecord);

        // When
        LendPrepositionRecord result = lendPrepositionRecordService.queryRecord();

        // Then
        Assert.assertNotNull(result);
        Assert.assertEquals("testUid", result.getUid());
        verify(cacheService, times(1)).queryCacheTryLendPreposition(requestId);
    }

    @Test
    public void testStorageRecord() {
        // Given
        LendPrepositionRecord record = new LendPrepositionRecord();
        record.setUid("testUid");

        mockParameterThreadLocal();
        doNothing().when(cacheService).cacheTryLendPreposition(anyString(), any());

        // When
        lendPrepositionRecordService.storageRecord(record);

        // Then
        verify(cacheService, times(1)).cacheTryLendPreposition(anyString(), eq(record));
    }

    @Test
    public void testAmountAndStageAndRepaymentMethodRecord() {
        // Given
        Integer minLend = 1000;
        Integer maxLend = 50000;
        String bizType = "normalLend";
        String lendType = "NORMAL";
        String loanLifeToken = "token123";
        Integer minAmountUnit = 100;

        StageInfo stageInfo = new StageInfo();
        StageInfo.StageDetail stage1 = new StageInfo.StageDetail();
        stage1.setKey(3);
        StageInfo.StageDetail stage2 = new StageInfo.StageDetail();
        stage2.setKey(6);
        stageInfo.setStageList(Arrays.asList(stage1, stage2));

        RepaymentMethodInfo repaymentMethodInfo = new RepaymentMethodInfo();
        RepaymentMethodInfo.RepaymentMethodDetail method1 = new RepaymentMethodInfo.RepaymentMethodDetail();
        method1.setTitle("等额本息");
        repaymentMethodInfo.setRepaymentMethodList(Collections.singletonList(method1));

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();
        mockRecord.setUid("testUid");

        mockParameterThreadLocal();
        when(loanAmountService.buildAmountUnit(loanLifeToken, bizType)).thenReturn(minAmountUnit);
        when(cacheService.queryCacheTryLendPreposition(anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheTryLendPreposition(anyString(), any());

        // When
        lendPrepositionRecordService.amountAndStageAndRepaymentMethodRecord(
                minLend, maxLend, bizType, stageInfo, repaymentMethodInfo, lendType, loanLifeToken);

        // Then
        verify(loanAmountService, times(1)).buildAmountUnit(loanLifeToken, bizType);
        verify(cacheService, times(1)).cacheTryLendPreposition(anyString(), any());
        Assert.assertEquals("是", mockRecord.getIsSuccess());
        Assert.assertEquals(lendType, mockRecord.getLendType());
    }

    @Test
    public void testLendRouteExceptionCodeRecord() {
        // Given
        Integer respCode = 1001;
        String respMsg = "路由失败";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();
        mockRecord.setUid("testUid");

        mockParameterThreadLocal();
        when(cacheService.queryCacheTryLendPreposition(anyString())).thenReturn(mockRecord);

        // When
        lendPrepositionRecordService.lendRouteExceptionCodeRecord(respCode, respMsg);

        // Then
        Assert.assertEquals("1001", mockRecord.getReasonCode());
        Assert.assertEquals(respMsg, mockRecord.getReasonDesc());
    }

    @Test
    public void testLoanLifeTokenRecord() {
        // Given
        String loanLifeToken = "token123";
        LendPrepositionRecord mockRecord = new LendPrepositionRecord();
        mockRecord.setUid("testUid");

        mockParameterThreadLocal();
        when(cacheService.queryCacheTryLendPreposition(anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheTryLendPreposition(anyString(), any());

        // When
        lendPrepositionRecordService.loanLifeTokenRecord(loanLifeToken);

        // Then
        Assert.assertEquals(loanLifeToken, mockRecord.getBizSerial());
        verify(cacheService, times(1)).cacheTryLendPreposition(anyString(), any());
    }

    @Test
    public void testForceBlockRBDeregulationRecord() {
        // Given
        RiskBizBlockResp resp = new RiskBizBlockResp();
        Map<String, Object> extendInfoMap = new HashMap<>();
        extendInfoMap.put("RBDeregulationDate", "2025-11-30");
        resp.setExtendInfoMap(extendInfoMap);

        LendPrepositionRecord record = new LendPrepositionRecord();
        record.setUid("testUid");

        mockParameterThreadLocal();

        // When
        lendPrepositionRecordService.forceBlockRBDeregulationRecord(resp, record);

        // Then
        Assert.assertEquals("风险强制阻断", record.getReasonDesc());
        Assert.assertEquals("2025-11-30", record.getRBDeregulationDate());
    }

    @Test
    public void testCacheAllLendRecord() {
        // Given
        String lendStep = LendPrepositionRecordService.TRY_LEND_RECORD_ALL;
        String loanLifeToken = "token123";
        LendPrepositionRecord record = new LendPrepositionRecord();
        record.setUid("testUid");

        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.cacheAllLendRecord(lendStep, loanLifeToken, record);

        // Then
        verify(cacheService, times(1)).cacheLendRecordByLoanLifeToken(lendStep, loanLifeToken, record);
    }

    @Test
    public void testQueryAllLendRecord() {
        // Given
        String lendStep = LendPrepositionRecordService.TRIAL_SCHEME_RECORD_ALL;
        String loanLifeToken = "token123";
        LendPrepositionRecord mockRecord = new LendPrepositionRecord();
        mockRecord.setUid("testUid");

        when(cacheService.queryLendRecordByLoanLifeToken(lendStep, loanLifeToken)).thenReturn(mockRecord);

        // When
        LendPrepositionRecord result = lendPrepositionRecordService.queryAllLendRecord(lendStep, loanLifeToken);

        // Then
        Assert.assertNotNull(result);
        Assert.assertEquals("testUid", result.getUid());
        verify(cacheService, times(1)).queryLendRecordByLoanLifeToken(lendStep, loanLifeToken);
    }

    @Test
    public void testStorageSchemeRecord() {
        // Given
        String loanLifeToken = "token123";
        mockParameterThreadLocal();
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.storageSchemeRecord(loanLifeToken);

        // Then
        verify(cacheService, times(1)).cacheLendRecordByLoanLifeToken(
                eq(LendPrepositionRecordService.TRIAL_SCHEME_RECORD_ALL),
                eq(loanLifeToken),
                any()
        );
    }

    @Test
    public void testStorageCouponSchemeRecordWithCoupon() {
        // Given
        String couponId = "coupon123";
        boolean useCoupon = true;
        CouponDto couponDto = new CouponDto();
        String loanLifeToken = "token123";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();
        mockRecord.setUid("testUid");

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.storageCouponSchemeRecord(couponId, useCoupon, couponDto, loanLifeToken);

        // Then
        Assert.assertEquals("1", mockRecord.getIsTrialSchemeWithCoupon());
        verify(cacheService, times(1)).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());
    }

    @Test
    public void testStorageCouponSchemeRecordWithoutCoupon() {
        // Given
        String couponId = null;
        boolean useCoupon = false;
        CouponDto couponDto = null;
        String loanLifeToken = "token123";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();
        mockRecord.setUid("testUid");

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.storageCouponSchemeRecord(couponId, useCoupon, couponDto, loanLifeToken);

        // Then
        Assert.assertEquals("0", mockRecord.getIsTrialSchemeWithCoupon());
    }

    @Test
    public void testStorageLightLendRecordForTryLendV2() {
        // Given
        String accountType = AccountType.ACCOUNT_TYPE_LIGHT;
        String loanLifeToken = "token123";

        LendMatchV2Resp lendMatch = new LendMatchV2Resp();
        LightLendInfo lightLendInfo = new LightLendInfo();
        lightLendInfo.setLoanAllow("1");
        lightLendInfo.setLoanMsg("允许借款");
        lightLendInfo.setAssetBank("BANK001");
        lendMatch.setLightLendInfo(lightLendInfo);

        BankInfoBo bankInfoBo = new BankInfoBo();
        bankInfoBo.setRepayType("等额本息");
        bankInfoBo.setCornerMark("推荐");
        bankInfoBo.setStatus("1");
        bankInfoBo.setAccountType(AccountType.ACCOUNT_TYPE_LIGHT);
        bankInfoBo.setAvailableLimit(50000);

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();
        mockRecord.setUid("testUid");

        mockParameterThreadLocal();
        when(configs.getLendV3Gray()).thenReturn(1);
        when(configs.getLightLendGray()).thenReturn(1);
        when(lightManageService.getBankInfoByBankV2(any(), isNull())).thenReturn(bankInfoBo);
        when(lightManageService.getAllLightBanksV2(any())).thenReturn(new ArrayList<>());
        when(cacheService.queryCacheTryLendPreposition(anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheTryLendPreposition(anyString(), any());

        // When
        lendPrepositionRecordService.storageLightLendRecordForTryLendV2(accountType, lendMatch, loanLifeToken);

        // Then
        Assert.assertEquals("1", mockRecord.getLoanAllow());
        Assert.assertEquals("允许借款", mockRecord.getReasonLoanAllow());
        verify(cacheService, times(1)).cacheTryLendPreposition(anyString(), any());
    }

    @Test
    public void testStorageAmountRecord() {
        // Given
        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setLoanLifeToken("token123");
        req.setUid("testUid");
        req.setLendAmount(10000);
        req.setRepaymentWayType("等额本息");
        req.setStage(6);
        req.setCouponId("coupon123");
        req.setLendCardId("card123");
        req.setRepayCardId("repayCard123");
        req.setVipProductCode("vip001");
        req.setSelectVipProduct(true);

        CardVo cardVo = new CardVo();
        cardVo.setCardName("招商银行");

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();
        mockRecord.setUid("testUid");

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        when(defaultSetCardService.queryCardByCardId(anyString(), anyString())).thenReturn(cardVo);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.storageAmountRecord(req);

        // Then
        Assert.assertEquals("10000", mockRecord.getLendAmount());
        Assert.assertEquals("等额本息", mockRecord.getRepayType());
        Assert.assertEquals("6", mockRecord.getStage());
        Assert.assertEquals("招商银行", mockRecord.getLendCardBank());
        verify(cacheService, times(1)).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());
    }

    @Test
    public void testStorageSchemeSupportCardTotalRecord() {
        // Given
        String loanLifeToken = "token123";
        Integer creditSum = 3;
        Integer debitSum = 2;

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        mockParameterThreadLocal();
        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.storageSchemeSupportCardTotalRecord(loanLifeToken, creditSum, debitSum);

        // Then
        Assert.assertEquals("2", mockRecord.getSchemeSupportDebitCardTotal());
        Assert.assertEquals("3", mockRecord.getSchemeSupportCreditCardTotal());
    }

    @Test
    public void testStorageLendSchemeRecord() {
        // Given
        LendSchemeTrailResp resp = new LendSchemeTrailResp();
        resp.setCustomerIRRPreposition(new BigDecimal("7.2"));
        resp.setRiskPricing(new BigDecimal("8.5"));
        resp.setTwentyFourTrialGray(true);

        String loanLifeToken = "token123";

        AssetBo assetBo = new AssetBo();
        assetBo.setAssetBank("BANK001");
        assetBo.setAssetId("ASSET001");

        TrialSchemeV2Req req = new TrialSchemeV2Req();
        req.setEquitySelectStep("step1");
        req.setHasSelectedEquity(true);

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        when(cacheService.queryCanUseEquity(loanLifeToken)).thenReturn(true);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.storageLendSchemeRecord(resp, loanLifeToken, assetBo, req);

        // Then
        Assert.assertEquals("7.2", mockRecord.getYearRate());
        Assert.assertEquals("8.5", mockRecord.getRiskIrr());
        Assert.assertEquals("BANK001", mockRecord.getAssetBank());
        Assert.assertEquals("ASSET001", mockRecord.getAssetId());
        Assert.assertEquals(true, mockRecord.getTwentyFourTrialGray());
    }

    @Test
    public void testStorageIncomeAndMoreRecord() {
        // Given
        UsersDiscountInfo usersDiscountInfo = new UsersDiscountInfo();
        IncomeInfo incomeInfo = new IncomeInfo();
        MarriageInfo marriageInfo = new MarriageInfo();
        CompanyInfo companyInfo = new CompanyInfo();
        String loanLifeToken = "token123";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.storageIncomeAndMoreRecord(
                usersDiscountInfo, incomeInfo, marriageInfo, companyInfo, loanLifeToken);

        // Then
        Assert.assertEquals("1", mockRecord.getIsTotalPremiumOffers());
        Assert.assertEquals("1", mockRecord.getIsIncome());
        Assert.assertEquals("1", mockRecord.getIsMarried());
        Assert.assertEquals("1", mockRecord.getIsCompany());
    }

    @Test
    public void testStorageUserOccupationRecord() {
        // Given
        UserProfessionBo userProfessionBo = new UserProfessionBo();
        String loanLifeToken = "token123";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.storageUserOccupationRecord(userProfessionBo, loanLifeToken);

        // Then
        Assert.assertEquals("1", mockRecord.getIsProfession());
    }

    @Test
    public void testStorageSuccessSchemeRecord() {
        // Given
        String loanLifeToken = "token123";
        String lendType = "NORMAL";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();
        mockRecord.setBizSerial(loanLifeToken);

        mockParameterThreadLocal();
        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        when(cacheService.getLendType(loanLifeToken)).thenReturn(lendType);

        // When
        lendPrepositionRecordService.storageSuccessSchemeRecord(loanLifeToken,null);

        // Then
        Assert.assertEquals("1", mockRecord.getIsTrialSchemeSuccess());
        Assert.assertEquals(lendType, mockRecord.getLendType());
    }

    @Test
    public void testLendRouteExceptionCodeRecordForTrialScheme() {
        // Given
        Integer respCode = 1874;
        String respMsg = "路由失败";
        String loanLifeToken = "token123";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        mockParameterThreadLocal();
        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        when(cacheService.getAssetBank(loanLifeToken)).thenReturn("BANK001");
        when(cacheService.getAssetProductId(loanLifeToken)).thenReturn("ASSET001");

        // When
        lendPrepositionRecordService.lendRouteExceptionCodeRecordForTrialScheme(respCode, respMsg, loanLifeToken);

        // Then
        Assert.assertEquals("1874", mockRecord.getReasonCode());
        Assert.assertEquals(respMsg, mockRecord.getReasonDesc());
        Assert.assertEquals("BANK001", mockRecord.getAssetBank());
        Assert.assertEquals("ASSET001", mockRecord.getAssetId());
    }

    @Test
    public void testLendSubmitInitRecord() {
        // Given
        PreLendV2Req req = new PreLendV2Req();
        req.setLoanLifeToken("token123");
        req.setLendAmount(10000);
        req.setCouponId("coupon123");
        req.setLendV5Flag(false);

        mockParameterThreadLocal();
        when(cacheService.getAssetBank(anyString())).thenReturn("BANK001");
        when(cacheService.getAssetProductId(anyString())).thenReturn("ASSET001");
        when(cacheService.getLendType(anyString())).thenReturn("NORMAL");
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.lendSubmitInitRecord(req, false, null, null);

        // Then
        verify(cacheService, times(1)).cacheLendRecordByLoanLifeToken(
                eq(LendPrepositionRecordService.PRE_LEND_RECORD_ALL),
                anyString(),
                any()
        );
    }

    @Test
    public void testLendSubmitAgreementRecord() {
        // Given
        String needSelectContract = "1";
        PbcAgreementResp resp = new PbcAgreementResp();
        resp.setPopContractBeanList(Collections.singletonList(new PbcAgreementResp.PbcAgreement()));
        String loanLifeToken = "token123";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.lendSubmitAgreementRecord(needSelectContract, resp, loanLifeToken, false);

        // Then
        Assert.assertEquals("1", mockRecord.getNeedSelectContract());
        Assert.assertNotNull(mockRecord.getSelectContractTim());
        verify(cacheService, times(1)).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());
    }

    @Test
    public void testLendSubmitOpenAccountRecord() {
        // Given
        String needAccountOpen = "1";
        String accountOpenTim = "2025-10-30 10:00:00";
        String accountOpenStatus = "success";
        String loanLifeToken = "token123";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.lendSubmitOpenAccountRecord(
                needAccountOpen, accountOpenTim, accountOpenStatus, loanLifeToken, false);

        // Then
        Assert.assertEquals("1", mockRecord.getNeedAccountOpen());
        Assert.assertEquals(accountOpenTim, mockRecord.getAccountOpenTim());
        Assert.assertEquals(accountOpenStatus, mockRecord.getAccountOpenStatus());
    }

    @Test
    public void testLendConfirmPassWordRecord() {
        // Given
        String needPassWord = "1";
        String passWordFailReason = null;
        String passWordStatus = LendPrepositionRecordService.PASS_WORD_STATUS_SUCCESS;
        String passWordUpdateDate = "2025-10-30";
        String loanLifeToken = "token123";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.lendConfirmPassWordRecord(
                needPassWord, passWordFailReason, passWordStatus, passWordUpdateDate, loanLifeToken, false);

        // Then
        Assert.assertEquals(null, mockRecord.getNeedPassWord());
    }

    @Test
    public void testLendConfirmResultRecord() {
        // Given
        Integer lendAmount = 10000;
        String confirmSuccessTim = "2025-10-30 10:00:00";
        String confirmStatus = "success";
        String orderNo = "ORDER123";
        String loanLifeToken = "token123";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.lendConfirmResultRecord(
                lendAmount, confirmSuccessTim, confirmStatus, orderNo, loanLifeToken, false);

        // Then
        Assert.assertEquals(confirmStatus, mockRecord.getConfirmStatus());
        Assert.assertEquals(orderNo, mockRecord.getOrderNo());
        Assert.assertEquals("10000", mockRecord.getLendAmount());
    }

    @Test
    public void testLendConfirmItemRecord() {
        // Given
        ConfirmLendV2Req req = new ConfirmLendV2Req();
        req.setLoanLifeToken("token123");
        req.setMarriageStatus(new HashMap<>());
        req.setIncome(new HashMap<>());
        req.setCompany("TestCompany");
        req.setUserProfessionMap(new HashMap<>());
        req.setLendPurposeLabel("消费");

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.lendConfirmItemRecord(req, false);

        // Then
        Assert.assertEquals("0", mockRecord.getIsSubmitWithMarriage());
        Assert.assertEquals("0", mockRecord.getIsSubmitWithIncome());
        Assert.assertEquals("1", mockRecord.getIsSubmitWithCompany());
    }

    @Test
    public void testCountDownCallRecord() {
        // Given
        String uid = "testUid";
        String loanLifeToken = "token123";

        mockParameterThreadLocal();

        // When
        lendPrepositionRecordService.countDownCallRecord(uid, loanLifeToken);

        // Then - No exception should be thrown
    }

    @Test
    public void testRecordSupplementTypeForTryLend() {
        // Given
        String lendStep = LendPrepositionRecordService.TRY_LEND_RECORD_ALL;
        String loanLifeToken = "token123";
        String supplementType = LendPrepositionRecordService.SUPPLEMENT_TYPE_RISK;
        String reasonDesc = "风险拦截";
        String code = "RISK001";
        String rbDays = "30";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        mockParameterThreadLocal();
        when(cacheService.queryCacheTryLendPreposition(anyString())).thenReturn(mockRecord);

        // When
        lendPrepositionRecordService.recordSupplementType(lendStep, loanLifeToken, supplementType, reasonDesc, code, rbDays);

        // Then
        Assert.assertEquals(supplementType, mockRecord.getPreSupplementType());
        Assert.assertEquals("30", mockRecord.getRBDeregulationDate());
        Assert.assertEquals("风险拦截", mockRecord.getReasonDesc());
        Assert.assertEquals("RISK001", mockRecord.getReasonCode());
    }

    @Test
    public void testRecordCallT0() {
        // Given
        String accountType = AccountType.ACCOUNT_TYPE_LIGHT;

        mockParameterThreadLocal();

        // When
        lendPrepositionRecordService.recordCallT0(accountType);

        // Then - No exception should be thrown
    }

    @Test
    public void testStorageRouteInfoRecord() {
        // Given
        String loanLifeToken = "token123";
        String routeStage = "6";
        String routeRepaymentWayType = "等额本息";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.storageRouteInfoRecord(loanLifeToken, routeStage, routeRepaymentWayType);

        // Then
        Assert.assertEquals(routeStage, mockRecord.getRoutestage());
        Assert.assertEquals(routeRepaymentWayType, mockRecord.getRouterepaytype());
        Assert.assertEquals("1", mockRecord.getDowngrading());
    }

    @Test
    public void testRecordSureLendVipSelectInfo() {
        // Given
        String loanLifeToken = "token123";
        VipInfo vipInfo = new VipInfo();
        vipInfo.setVipProduct("VIP001");

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.recordSureLendVipSelectInfo(loanLifeToken, vipInfo);

        // Then
        Assert.assertEquals("VIP001", mockRecord.getVipCode());
        Assert.assertTrue(mockRecord.getVipSelect());
    }

    @Test
    public void testLendVersionAllRecord() {
        // Given
        String loanLifeToken = "token123";
        String lendVersion = "4";

        mockParameterThreadLocal();
        when(cacheService.queryLendVersionByRequestId(anyString())).thenReturn(lendVersion);
        doNothing().when(cacheService).cacheLendVersionByLoanLifeToken(anyString(), anyString());

        // When
        lendPrepositionRecordService.lendVersionAllRecord(loanLifeToken);

        // Then
        verify(cacheService, times(1)).cacheLendVersionByLoanLifeToken(loanLifeToken, lendVersion);
    }

    @Test
    public void testQueryLendVersionAll() {
        // Given
        String loanLifeToken = "token123";
        String expectedVersion = "4";

        when(cacheService.queryLendVersionByLoanLifeToken(loanLifeToken)).thenReturn(expectedVersion);

        // When
        String result = lendPrepositionRecordService.queryLendVersionAll(loanLifeToken);

        // Then
        Assert.assertEquals(expectedVersion, result);
    }

    @Test
    public void testAccountTypeLinkAllRecord() {
        // Given
        String loanLifeToken = "token123";
        String accountType = AccountType.ACCOUNT_TYPE_LIGHT;

        mockParameterThreadLocal();
        when(cacheService.queryAccountTypeLinkByRequestId(anyString())).thenReturn(accountType);
        doNothing().when(cacheService).cacheAccountTypeLinkByLoanLifeToken(anyString(), anyString());

        // When
        lendPrepositionRecordService.accountTypeLinkAllRecord(loanLifeToken);

        // Then
        verify(cacheService, times(1)).cacheAccountTypeLinkByLoanLifeToken(loanLifeToken, accountType);
    }

    @Test
    public void testQueryAccountTypeLinkAll() {
        // Given
        String loanLifeToken = "token123";
        String expectedAccountType = AccountType.ACCOUNT_TYPE_LIGHT;

        when(cacheService.queryAccountTypeLinkByLoanLifeToken(loanLifeToken)).thenReturn(expectedAccountType);

        // When
        String result = lendPrepositionRecordService.queryAccountTypeLinkAll(loanLifeToken);

        // Then
        Assert.assertEquals(expectedAccountType, result);
    }

    @Test
    public void testAccountTypeApiAllRecord() {
        // Given
        String loanLifeToken = "token123";
        String accountType = AccountType.ACCOUNT_TYPE_HEAVY;

        mockParameterThreadLocal();
        when(cacheService.queryAccountTypeApiByRequestId(anyString())).thenReturn(accountType);
        doNothing().when(cacheService).cacheAccountTypeApiByLoanLifeToken(anyString(), anyString());

        // When
        lendPrepositionRecordService.accountTypeApiAllRecord(loanLifeToken);

        // Then
        verify(cacheService, times(1)).cacheAccountTypeApiByLoanLifeToken(loanLifeToken, accountType);
    }

    @Test
    public void testQueryAccountTypeApiAll() {
        // Given
        String loanLifeToken = "token123";
        String expectedAccountType = AccountType.ACCOUNT_TYPE_HEAVY;

        when(cacheService.queryAccountTypeApiByLoanLifeToken(loanLifeToken)).thenReturn(expectedAccountType);

        // When
        String result = lendPrepositionRecordService.queryAccountTypeApiAll(loanLifeToken);

        // Then
        Assert.assertEquals(expectedAccountType, result);
    }

    @Test
    public void testFirstLendRecord() {
        // Given
        TryLendV2Req req = new TryLendV2Req();
        req.setUid("testUid");
        boolean autoTrialSchemeSuccess = true;
        String autoTrialSchemeRatio = "80%";

        mockParameterThreadLocal();

        // When
        lendPrepositionRecordService.firstLendRecord(req, autoTrialSchemeSuccess, autoTrialSchemeRatio);

        // Then - No exception should be thrown
    }

    @Test
    public void testStorageConvenientV2MessageRecord() {
        // Given
        String uid = "testUid";
        String type = "RISK_PASS";
        String amount = "10000";
        String stage = "6";

        mockParameterThreadLocal();

        // When
        lendPrepositionRecordService.storageConvenientV2MessageRecord(uid, type, amount, stage);

        // Then - No exception should be thrown
    }

    @Test
    public void testLendConfirmSureEquityRecord() {
        // Given
        String loanLifeToken = "token123";
        Boolean sureEquity = true;
        String equityProductCd = "EQUITY001";
        String equitySelectStep = "step1";
        String scene = "confirm";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);
        doNothing().when(cacheService).cacheLendRecordByLoanLifeToken(anyString(), anyString(), any());

        // When
        lendPrepositionRecordService.lendConfirmSureEquityRecord(loanLifeToken, sureEquity, equityProductCd, equitySelectStep, scene);

        // Then
        Assert.assertTrue(mockRecord.getSureEquity());
        Assert.assertEquals(equityProductCd, mockRecord.getEquityProductCd());
        Assert.assertEquals(equitySelectStep, mockRecord.getEquitySelectStep());
        Assert.assertEquals(scene, mockRecord.getEquityBuyScene());
    }

    @Test
    public void testSureEquityRecord() {
        // Given
        String loanLifeToken = "token123";
        Boolean sureEquity = true;
        String equityProductCd = "EQUITY001";
        String equitySelectStep = "step1";
        String scene = "recall";

        LendPrepositionRecord mockRecord = new LendPrepositionRecord();

        mockParameterThreadLocal();
        when(cacheService.queryLendRecordByLoanLifeToken(anyString(), anyString())).thenReturn(mockRecord);

        // When
        lendPrepositionRecordService.sureEquityRecord(loanLifeToken, sureEquity, equityProductCd, equitySelectStep, scene);

        // Then
        Assert.assertEquals(LendPrepositionRecordService.LEND_STEP_SURE_EQUITY, mockRecord.getLendStep());
        Assert.assertTrue(mockRecord.getSureEquity());
        Assert.assertEquals(equityProductCd, mockRecord.getEquityProductCd());
    }

    /**
     * Helper method to mock ParameterThreadLocal
     */
    private void mockParameterThreadLocal() {
        ParameterThreadLocal.setCjjId("cjj123");
        ParameterThreadLocal.setOs("iOS");
        ParameterThreadLocal.setIv(100);
        ParameterThreadLocal.setRequestChannel("APP");
        ParameterThreadLocal.setRequestId("req123");
        ParameterThreadLocal.setUid("testUid");
        ParameterThreadLocal.setBorrowVersion(1);
    }
}
