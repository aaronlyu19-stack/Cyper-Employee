package cn.caijiajia.hbloandeal.service.impl;

import cn.caijiajia.applycenter.common.req.collect.CustomerReq;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.hbapplycollector.common.req.SupplementCommonInfoReq;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.hbloandeal.bo.LendPersonalInformationBo;
import cn.caijiajia.hbloandeal.bo.configs.UserOccupationBo;
import cn.caijiajia.hbloandeal.common.bo.UserProfessionVo;
import cn.caijiajia.hbloandeal.common.resp.PersonalCashLimitJumpUrlResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.delegator.RiskaccountengineFeignClient;
import cn.caijiajia.hbloandeal.lend.req.ConfirmLendReq;
import cn.caijiajia.hbloandeal.lend.req.TrialSchemeReq;
import cn.caijiajia.hbloandeal.lend.resp.TrialSchemeResp;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.CompanyInfo;
import cn.caijiajia.hbloandeal.lend.v3.IncomeInfo;
import cn.caijiajia.hbloandeal.lend.v3.MarriageInfo;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.SupplementApplyCenterService;
import cn.caijiajia.hbloandeal.service.lend.UserOccupationService;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import cn.caijiajia.personas.common.req.UserOccupationInfoSaveReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonalInformationServiceTest {

    @Mock
    private Configs mockConfigs;
    @Mock
    private PersonasFeignClient mockPersonasFeignClient;
    @Mock
    private ApplyCollectorFeignClient mockApplyCollectorFeignClient;
    @Mock
    private RiskaccountengineFeignClient mockRiskaccountengineFeignClient;
    @Mock
    private UserOccupationService mockUserOccupationService;
    @Mock
    private HbloandealLoanMapService mockHbloandealLoanMapService;
    @Mock
    private SupplementApplyCenterService mockSupplementACService;
    @Mock
    private ApplycenterFeignClient mockApplycenterFeignClient;
    @Mock
    private LendUpgradeConfigs mockLendUpgradeConfigs;

    @InjectMocks
    private PersonalInformationService personalInformationServiceUnderTest;

    @InjectMocks
    private PersonalInformationService personalInformationService;

    @Mock
    private Configs configs;

    @Mock
    private PersonasFeignClient personasFeignClient;

    @Mock
    private ApplyCollectorFeignClient applyCollectorFeignClient;

    

    @Test
    void testImplementPersonalSupplementaryInformation() {
        // Setup
        // Configure Configs.getLendPersonalInfoConfig(...).
        final LendPersonalInformationBo lendPersonalInformationBo = LendPersonalInformationBo.builder()
                .personalInformationItemMap(new HashMap<>())
                .marriageInfo(MarriageInfo.builder().build())
                .incomeInfo(IncomeInfo.builder().build())
                .companyInfo(CompanyInfo.builder().build())
                .userOccupationBoList(Arrays.asList(UserOccupationBo.builder()
                        .occupationCode("occupationCode")
                        .occupationDesc("label")
                        .build()))
                .build();
        when(mockConfigs.getLendPersonalInfoConfig()).thenReturn(lendPersonalInformationBo);

        // Configure PersonasFeignClient.getUserApplyInfo(...).
        final UserApplyInfoResp userApplyInfoResp = new UserApplyInfoResp();
        userApplyInfoResp.setUid("uid");
        userApplyInfoResp.setModifyTimestamp(0L);
        userApplyInfoResp.setMarriage("marriage");
        userApplyInfoResp.setThirdApplyInfo("thirdApplyInfo");
        userApplyInfoResp.setCompanyName("companyName");
        final List<UserApplyInfoResp> userApplyInfoResps = Arrays.asList(userApplyInfoResp);
        when(mockPersonasFeignClient.getUserApplyInfo(
                new UserApplyInfoReq("uid", "mobile", "idCard", "auditMobile", false,null))).thenReturn(userApplyInfoResps);

        // Run the test
        final Map<String, Object> result = personalInformationServiceUnderTest.implementPersonalSupplementaryInformation(
                "uid", "bank", "loanLifeToken");

        // Verify the results
        verify(mockHbloandealLoanMapService).supplementIncomeTrack("uid", "loanLifeToken");
        verify(mockHbloandealLoanMapService).supplementMarriageTrack("uid", "loanLifeToken");
        verify(mockHbloandealLoanMapService).supplementCompanyTrack("uid", "loanLifeToken");
    }

    @Test
    void testImplementPersonalSupplementaryInformation_PersonasFeignClientReturnsNoItems() {
        // Setup
        // Configure Configs.getLendPersonalInfoConfig(...).
        final LendPersonalInformationBo lendPersonalInformationBo = LendPersonalInformationBo.builder()
                .personalInformationItemMap(new HashMap<>())
                .marriageInfo(MarriageInfo.builder().build())
                .incomeInfo(IncomeInfo.builder().build())
                .companyInfo(CompanyInfo.builder().build())
                .userOccupationBoList(Arrays.asList(UserOccupationBo.builder()
                        .occupationCode("occupationCode")
                        .occupationDesc("label")
                        .build()))
                .build();
        when(mockConfigs.getLendPersonalInfoConfig()).thenReturn(lendPersonalInformationBo);

        when(mockPersonasFeignClient.getUserApplyInfo(
                new UserApplyInfoReq("uid", "mobile", "idCard", "auditMobile", false,null)))
                .thenReturn(Collections.emptyList());

        // Run the test
        final Map<String, Object> result = personalInformationServiceUnderTest.implementPersonalSupplementaryInformation(
                "uid", "bank", "loanLifeToken");

        // Verify the results
        verify(mockHbloandealLoanMapService).supplementIncomeTrack("uid", "loanLifeToken");
        verify(mockHbloandealLoanMapService).supplementMarriageTrack("uid", "loanLifeToken");
        verify(mockHbloandealLoanMapService).supplementCompanyTrack("uid", "loanLifeToken");
    }

    @Test
    void testSaveApplySupplementInLend() {
        // Setup
        final ConfirmLendV2Req confirmLendReq = ConfirmLendV2Req.builder()
                .loanLifeToken("loanLifeToken")
                .uid("uid")
                .marriageStatus(new HashMap<>())
                .income(new HashMap<>())
                .company("company")
                .build();
        when(mockLendUpgradeConfigs.getSupplementCustomerCenterGrayConfig()).thenReturn(0);

        // Configure SupplementApplyCenterService.initCustomerReq(...).
        final CustomerReq customerReq = CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build();
        when(mockSupplementACService.initCustomerReq("uid", "name", "loanLifeToken")).thenReturn(customerReq);

        // Run the test
        personalInformationServiceUnderTest.saveApplySupplementInLend(confirmLendReq);

        // Verify the results
        verify(mockApplycenterFeignClient).supplementInformation(CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build());
        verify(mockApplyCollectorFeignClient).supplementCommonInfo(
                new SupplementCommonInfoReq("uid", "marriage", "companyName", "inCome"));
    }

    @Test
    void testQueryCashLimitJumpUrl() {
        // Setup
        when(mockConfigs.getCashLimitJumpUrlConfig()).thenReturn(new HashMap<>());

        // Configure RiskaccountengineFeignClient.listLimits(...).
        final GetLimitResp getLimitResp = new GetLimitResp();
        getLimitResp.setUid("uid");
        getLimitResp.setBusinessType("businessType");
        getLimitResp.setBusinessTypeName("businessTypeName");
        getLimitResp.setParentBusinessType("parentBusinessType");
        getLimitResp.setRiskAvailableAcl(0);
        final List<GetLimitResp> getLimitResps = Arrays.asList(getLimitResp);
        when(mockRiskaccountengineFeignClient.listLimits("uid", Arrays.asList("value"), false))
                .thenReturn(getLimitResps);

        // Run the test
        final PersonalCashLimitJumpUrlResp result = personalInformationServiceUnderTest.queryCashLimitJumpUrl("uid");

        // Verify the results
    }

    @Test
    void testQueryCashLimitJumpUrl_RiskaccountengineFeignClientReturnsNoItems() {
        // Setup
        when(mockConfigs.getCashLimitJumpUrlConfig()).thenReturn(new HashMap<>());
        when(mockRiskaccountengineFeignClient.listLimits("uid", Arrays.asList("value"), false))
                .thenReturn(Collections.emptyList());

        // Run the test
        final PersonalCashLimitJumpUrlResp result = personalInformationServiceUnderTest.queryCashLimitJumpUrl("uid");

        // Verify the results
    }

    @Test
    void testPersonalInformation() {
        // Setup
        final TrialSchemeResp trialSchemeResp = TrialSchemeResp.builder()
                .userProfessionList(Arrays.asList(UserProfessionVo.builder()
                        .key(new HashMap<>())
                        .label("label")
                        .occupationCode("occupationCode")
                        .build()))
                .income(IncomeInfo.builder().build())
                .marriage(MarriageInfo.builder().build())
                .company(CompanyInfo.builder().build())
                .build();
        final TrialSchemeReq.TrialInfoBo trialReq = TrialSchemeReq.TrialInfoBo.builder()
                .uid("uid")
                .build();

        // Configure Configs.getLendPersonalInfoConfigV1(...).
        final LendPersonalInformationBo lendPersonalInformationBo = LendPersonalInformationBo.builder()
                .personalInformationItemMap(new HashMap<>())
                .marriageInfo(MarriageInfo.builder().build())
                .incomeInfo(IncomeInfo.builder().build())
                .companyInfo(CompanyInfo.builder().build())
                .userOccupationBoList(Arrays.asList(UserOccupationBo.builder()
                        .occupationCode("occupationCode")
                        .occupationDesc("label")
                        .build()))
                .build();
//        when(mockConfigs.getLendPersonalInfoConfigV1()).thenReturn(lendPersonalInformationBo);

        // Configure PersonasFeignClient.getUserApplyInfo(...).
        final UserApplyInfoResp userApplyInfoResp = new UserApplyInfoResp();
        userApplyInfoResp.setUid("uid");
        userApplyInfoResp.setModifyTimestamp(0L);
        userApplyInfoResp.setMarriage("marriage");
        userApplyInfoResp.setThirdApplyInfo("thirdApplyInfo");
        userApplyInfoResp.setCompanyName("companyName");
        final List<UserApplyInfoResp> userApplyInfoResps = Arrays.asList(userApplyInfoResp);
        when(mockPersonasFeignClient.getUserApplyInfo(
                new UserApplyInfoReq("uid", "mobile", "idCard", "auditMobile", false,null))).thenReturn(userApplyInfoResps);

        when(mockUserOccupationService.getUserOccupation("uid")).thenReturn("result");

        // Verify the results
    }

    @Test
    void testPersonalInformation_PersonasFeignClientReturnsNoItems() {
        // Setup
        final TrialSchemeResp trialSchemeResp = TrialSchemeResp.builder()
                .userProfessionList(Arrays.asList(UserProfessionVo.builder()
                        .key(new HashMap<>())
                        .label("label")
                        .occupationCode("occupationCode")
                        .build()))
                .income(IncomeInfo.builder().build())
                .marriage(MarriageInfo.builder().build())
                .company(CompanyInfo.builder().build())
                .build();
        final TrialSchemeReq.TrialInfoBo trialReq = TrialSchemeReq.TrialInfoBo.builder()
                .uid("uid")
                .build();

        // Configure Configs.getLendPersonalInfoConfigV1(...).
        final LendPersonalInformationBo lendPersonalInformationBo = LendPersonalInformationBo.builder()
                .personalInformationItemMap(new HashMap<>())
                .marriageInfo(MarriageInfo.builder().build())
                .incomeInfo(IncomeInfo.builder().build())
                .companyInfo(CompanyInfo.builder().build())
                .userOccupationBoList(Arrays.asList(UserOccupationBo.builder()
                        .occupationCode("occupationCode")
                        .occupationDesc("label")
                        .build()))
                .build();
//        when(mockConfigs.getLendPersonalInfoConfigV1()).thenReturn(lendPersonalInformationBo);

        when(mockPersonasFeignClient.getUserApplyInfo(
                new UserApplyInfoReq("uid", "mobile", "idCard", "auditMobile", false,null)))
                .thenReturn(Collections.emptyList());
        when(mockUserOccupationService.getUserOccupation("uid")).thenReturn("result");

        // Verify the results
    }

    @Test
    void testSaveUserResidence() {
        // Setup
        final ConfirmLendReq req = ConfirmLendReq.builder()
                .uid("uid")
                .lendLocationLabel("lendLocationLabel")
                .loanLifeToken("bizSerial")
                .build();
        when(mockLendUpgradeConfigs.getSupplementCustomerCenterGrayConfig()).thenReturn(0);

        // Configure SupplementApplyCenterService.initCustomerReq(...).
        final CustomerReq customerReq = CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build();
        when(mockSupplementACService.initCustomerReq("uid", "name", "bizSerial")).thenReturn(customerReq);

        // Run the test
        personalInformationServiceUnderTest.saveUserResidence(req);

        // Verify the results
        verify(mockApplycenterFeignClient).supplementInformation(CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build());

        // Confirm PersonasFeignClient.saveUserApplyInfo(...).
        final UserApplyInfoSaveReq userApplyInfoSaveReq = new UserApplyInfoSaveReq();
        userApplyInfoSaveReq.setId(0);
        userApplyInfoSaveReq.setUid("uid");
        userApplyInfoSaveReq.setIdCardFront("idCardFront");
        userApplyInfoSaveReq.setIdCardBack("idCardBack");
        userApplyInfoSaveReq.setName("name");
        verify(mockPersonasFeignClient).saveUserApplyInfo(userApplyInfoSaveReq);
    }

    @Test
    void testSaveLocation() {
        // Setup
        when(mockLendUpgradeConfigs.getSupplementCustomerCenterGrayConfig()).thenReturn(0);

        // Configure SupplementApplyCenterService.initCustomerReq(...).
        final CustomerReq customerReq = CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build();
        when(mockSupplementACService.initCustomerReq("uid", "name", "bizSerial")).thenReturn(customerReq);

        // Run the test
        personalInformationServiceUnderTest.saveLocation("uid", "bizSerial", "lendLocationLabel");

        // Verify the results
        verify(mockApplycenterFeignClient).supplementInformation(CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build());

        // Confirm PersonasFeignClient.saveUserApplyInfo(...).
        final UserApplyInfoSaveReq userApplyInfoSaveReq = new UserApplyInfoSaveReq();
        userApplyInfoSaveReq.setId(0);
        userApplyInfoSaveReq.setUid("uid");
        userApplyInfoSaveReq.setIdCardFront("idCardFront");
        userApplyInfoSaveReq.setIdCardBack("idCardBack");
        userApplyInfoSaveReq.setName("name");
        verify(mockPersonasFeignClient).saveUserApplyInfo(userApplyInfoSaveReq);
    }

    @Test
    void testSaveEmailManage() {
        // Setup
        when(mockLendUpgradeConfigs.getSupplementCustomerCenterGrayConfig()).thenReturn(0);

        // Configure SupplementApplyCenterService.initCustomerReq(...).
        final CustomerReq customerReq = CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build();
        when(mockSupplementACService.initCustomerReq("uid", "scene", "bizSerial")).thenReturn(customerReq);

        // Run the test
        personalInformationServiceUnderTest.saveEmailManage("uid", "email", "bizSerial", "scene");

        // Verify the results
        verify(mockApplycenterFeignClient).supplementInformation(CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build());

        // Confirm PersonasFeignClient.saveUserApplyInfo(...).
        final UserApplyInfoSaveReq userApplyInfoSaveReq = new UserApplyInfoSaveReq();
        userApplyInfoSaveReq.setId(0);
        userApplyInfoSaveReq.setUid("uid");
        userApplyInfoSaveReq.setIdCardFront("idCardFront");
        userApplyInfoSaveReq.setIdCardBack("idCardBack");
        userApplyInfoSaveReq.setName("name");
        verify(mockPersonasFeignClient).saveUserApplyInfo(userApplyInfoSaveReq);
    }

    @Test
    void testSaveUserOccupation() {
        // Setup
        final UserOccupationBo userOccupationBo = UserOccupationBo.builder()
                .occupationCode("occupationCode")
                .occupationDesc("label")
                .build();
        when(mockLendUpgradeConfigs.getSupplementCustomerCenterGrayConfig()).thenReturn(0);

        // Configure SupplementApplyCenterService.initCustomerReq(...).
        final CustomerReq customerReq = CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build();
        when(mockSupplementACService.initCustomerReq("uid", "name", "bizSerial")).thenReturn(customerReq);

        // Run the test
        personalInformationServiceUnderTest.saveUserOccupation("uid", userOccupationBo, "bizSerial");

        // Verify the results
        verify(mockApplycenterFeignClient).supplementInformation(CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build());
        verify(mockPersonasFeignClient).saveUserOccupationInfo(
                new UserOccupationInfoSaveReq("uid", "occupationCode", "occupationDesc"));
    }

    @Test
    void testBuildMICParam() {
        // Setup
        final Map<String, String> incomeMap = new HashMap<>();
        final Map<String, String> marriageStatus = new HashMap<>();
        final Map<String, String> academicMap = new HashMap<>();
        final CustomerReq customerReq = CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build();

        // Run the test
        personalInformationServiceUnderTest.buildMICParam("company", incomeMap, marriageStatus, customerReq,
                Arrays.asList("value"), academicMap);

        // Verify the results
    }

    @Test
    void testSaveMIC() {
        // Setup
        final ConfirmLendV2Req req = ConfirmLendV2Req.builder()
                .loanLifeToken("loanLifeToken")
                .uid("uid")
                .marriageStatus(new HashMap<>())
                .income(new HashMap<>())
                .company("company")
                .build();

        // Configure SupplementApplyCenterService.initCustomerReq(...).
        final CustomerReq customerReq = CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build();
        when(mockSupplementACService.initCustomerReq("uid", "name", "loanLifeToken")).thenReturn(customerReq);

        // Run the test
        personalInformationServiceUnderTest.saveMIC(req);

        // Verify the results
        verify(mockApplycenterFeignClient).supplementInformation(CustomerReq.builder()
                .professionCode("occupationCode")
                .professionDesc("label")
                .workUnit("company")
                .marriage("marriage")
                .income("income")
                .email("email")
                .build());
    }
}
