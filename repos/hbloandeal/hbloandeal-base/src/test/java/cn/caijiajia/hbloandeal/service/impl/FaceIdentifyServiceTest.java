package cn.caijiajia.hbloandeal.service.impl;

import cn.caijiajia.applycenter.common.bo.QCloudFaceDataBo;
import cn.caijiajia.applycenter.common.bo.QCloudFacePreData;
import cn.caijiajia.applycenter.common.bo.apply.ImageInfoBO;
import cn.caijiajia.applycenter.common.constant.InfoCollectSceneEnum;
import cn.caijiajia.applycenter.common.constant.InfoSupplerEnum;
import cn.caijiajia.applycenter.common.constant.QCloudLivingTypeEnum;
import cn.caijiajia.applycenter.common.req.JudgeNeedFaceRecognizeReq;
import cn.caijiajia.applycenter.common.req.supplement.SaveFaceInfoReq;
import cn.caijiajia.applycenter.common.resp.JudgeNeedFaceRecognizeResp;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.contract.common.req.ContractReconSubmitReq;
import cn.caijiajia.contract.common.resp.ContractReconResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.bo.QuerySnapshotsReq;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.hbloandeal.aspect.AgreementParamType;
import cn.caijiajia.hbloandeal.bo.BusinessSupplementRecord;
import cn.caijiajia.hbloandeal.bo.PbcAgreementPopBo;
import cn.caijiajia.hbloandeal.bo.UserApplyInfo;
import cn.caijiajia.hbloandeal.bo.configs.RebuildPbcAgreementPopConfigs;
import cn.caijiajia.hbloandeal.bo.loan.UnionLoanReq;
import cn.caijiajia.hbloandeal.common.bo.AsyncBuildAgreementParamsBo;
import cn.caijiajia.hbloandeal.configuration.BankFaceIdentifyConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.delegator.*;
import cn.caijiajia.hbloandeal.lend.req.FaceIdentifyReq;
import cn.caijiajia.hbloandeal.lend.resp.*;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.AsyncBuildAgreementReq;
import cn.caijiajia.hbloandeal.lend.v4.AgreementEmailReq;
import cn.caijiajia.hbloandeal.lend.v4.AgreementEmailResp;
import cn.caijiajia.hbloandeal.service.*;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.correlation.CorrelationService;
import cn.caijiajia.hbloandeal.service.function.UnionLoanService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.lendengine.common.resp.PreLendApplyResp;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.InputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FaceIdentifyServiceTest {

    @Mock
    private DecisionflowFeignClient mockDecisionflowDelegator;
    @Mock
    private S3Service mockS3Service;
    @Mock
    private Configs mockConfigs;
    @Mock
    private ApplyCenterFeignClient mockApplyCenterFeignClient;
    @Mock
    private UserApplyInfoDelegator mockUserApplyInfoDelegator;
    @Mock
    private CacheService mockCacheService;
    @Mock
    private MagicQueryApiService mockMagicQueryApiService;
    @Mock
    private ExceptionCommonService mockExceptionCommonService;
    @Mock
    private CardDelegator mockCardDelegator;
    @Mock
    private LendV2CacheService mockLendV2CacheService;
    @Mock
    private CorrelationService mockCorrelationService;
    @Mock
    private UnionLoanService mockUnionLoanService;
    @Mock
    private LendMatchManage mockLendMatchManage;
    @Mock
    private BusinessSupplementRecordService mockRecordService;
    @Mock
    private CreditCoreDelegator mockCreditCoreDelegator;
    @Mock
    private SwitchConfigService mockSwitchConfigService;
    @Mock
    private EsignFeignDelegator mockEsignFeignDelegator;
    @Mock
    private FaceIdentifyService mockFaceIdentifyService;
    @Mock
    private ContractFeignClient mockContractFeignClient;
    @Mock
    private PersonalInformationService mockPersonalInformationService;
    @Mock
    private CustomerSdkSupportService mockCustomerSdk;
    @Mock
    private MagicService mockMagicService;
    @Mock
    private LendUpgradeConfigs mockUpgradeConfigs;

    @InjectMocks
    private FaceIdentifyService faceIdentifyServiceUnderTest;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(faceIdentifyServiceUnderTest, "bucketName", "bucketName");
    }

    @Test
    void testQueryLicenseAgreement() {
        // Setup
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());

        // Run the test
        final LicenseAgreementResp result = faceIdentifyServiceUnderTest.queryLicenseAgreement("assetBank");

        // Verify the results
    }

    @Test
    void testQueryAgreementConfigInLendSubmit() {
        // Setup
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockLendV2CacheService.getAccountType("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Configure UnionLoanService.preLend(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.preLend(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        // Run the test
        final PbcAgreementPopBo result = faceIdentifyServiceUnderTest.queryAgreementConfigInLendSubmit("assetBanks",
                "loanLifeToken", "uid", 0, 0);

        // Verify the results
    }

    @Test
    void testQueryAgreementConfigInLendSubmit_SwitchConfigServiceReturnsTrue() {
        // Setup
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(true);

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Configure UnionLoanService.preLend(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.preLend(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        // Run the test
        final PbcAgreementPopBo result = faceIdentifyServiceUnderTest.queryAgreementConfigInLendSubmit("assetBanks",
                "loanLifeToken", "uid", 0, 0);

        // Verify the results
    }

    @Test
    void testQueryAgreementConfigInLendSubmit_ConfigsGetShowAgreementBankListReturnsNoItems() {
        // Setup
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Collections.emptyList());

        // Run the test
        final PbcAgreementPopBo result = faceIdentifyServiceUnderTest.queryAgreementConfigInLendSubmit("assetBanks",
                "loanLifeToken", "uid", 0, 0);

        // Verify the results
    }

    @Test
    void testQueryAgreementConfig() {
        // Setup
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockLendV2CacheService.getAccountType("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);

        // Run the test
        final PbcAgreementPopBo result = faceIdentifyServiceUnderTest.queryAgreementConfig("assetBanks",
                "loanLifeToken");

        // Verify the results
    }

    @Test
    void testQueryAgreementConfig_SwitchConfigServiceReturnsTrue() {
        // Setup
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(true);

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);

        // Run the test
        final PbcAgreementPopBo result = faceIdentifyServiceUnderTest.queryAgreementConfig("assetBanks",
                "loanLifeToken");

        // Verify the results
    }

    @Test
    void testGetPbcAgreementPopBo() {
        // Setup
        final Map<String, PbcAgreementPopBo> licenseAgreementMap = new HashMap<>();
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockLendV2CacheService.getAccountType("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);

        // Run the test
        final PbcAgreementPopBo result = faceIdentifyServiceUnderTest.getPbcAgreementPopBo("assetBanks",
                licenseAgreementMap, "loanLifeToken");

        // Verify the results
    }

    @Test
    void testGetPbcAgreementPopBo_SwitchConfigServiceReturnsTrue() {
        // Setup
        final Map<String, PbcAgreementPopBo> licenseAgreementMap = new HashMap<>();
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(true);

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);

        // Run the test
        final PbcAgreementPopBo result = faceIdentifyServiceUnderTest.getPbcAgreementPopBo("assetBanks",
                licenseAgreementMap, "loanLifeToken");

        // Verify the results
    }

    @Test
    void testQueryNeedPeopleCreditByTrialScheme() {
        // Setup
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockLendV2CacheService.getNeedPeopleCreditByCache("loanLifeToken")).thenReturn(false);

        // Run the test
        final boolean result = faceIdentifyServiceUnderTest.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                rebuildPbcAgreementPopConfigs);

        // Verify the results
        assertThat(result).isFalse();
    }

    @Test
    void testQueryNeedPeopleCreditByTrialScheme_LendV2CacheServiceGetNeedPeopleCreditByCacheReturnsNull() {
        // Setup
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockLendV2CacheService.getNeedPeopleCreditByCache("loanLifeToken")).thenReturn(null);

        // Configure EsignFeignDelegator.querySnapshotsInfo(...).
        final SnapshotResponse snapshotResponse = new SnapshotResponse();
        snapshotResponse.setSnapshotId(0L);
        snapshotResponse.setDetailId(0L);
        snapshotResponse.setReqSerial("reqSerial");
        snapshotResponse.setBizSerial("bizSerial");
        snapshotResponse.setSealTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<SnapshotResponse> snapshotResponses = Arrays.asList(snapshotResponse);
        final QuerySnapshotsReq querySnapshotsReq = new QuerySnapshotsReq();
        querySnapshotsReq.setUid("uid");
        querySnapshotsReq.setSource("source");
        querySnapshotsReq.setBizSerial("bizSerial");
        querySnapshotsReq.setReqSerial("reqSerial");
        querySnapshotsReq.setTemplateCodes(Arrays.asList("value"));
        when(mockEsignFeignDelegator.querySnapshotsInfo(querySnapshotsReq)).thenReturn(snapshotResponses);

        // Run the test
        final boolean result = faceIdentifyServiceUnderTest.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                rebuildPbcAgreementPopConfigs);

        // Verify the results
        assertThat(result).isFalse();
        verify(mockLendV2CacheService).cacheNeedPeopleCreditByTrialScheme("loanLifeToken", false);
    }

    @Test
    void testQueryNeedPeopleCreditByTrialScheme_LendV2CacheServiceGetNeedPeopleCreditByCacheReturnsTrue() {
        // Setup
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockLendV2CacheService.getNeedPeopleCreditByCache("loanLifeToken")).thenReturn(true);

        // Configure EsignFeignDelegator.querySnapshotsInfo(...).
        final SnapshotResponse snapshotResponse = new SnapshotResponse();
        snapshotResponse.setSnapshotId(0L);
        snapshotResponse.setDetailId(0L);
        snapshotResponse.setReqSerial("reqSerial");
        snapshotResponse.setBizSerial("bizSerial");
        snapshotResponse.setSealTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<SnapshotResponse> snapshotResponses = Arrays.asList(snapshotResponse);
        final QuerySnapshotsReq querySnapshotsReq = new QuerySnapshotsReq();
        querySnapshotsReq.setUid("uid");
        querySnapshotsReq.setSource("source");
        querySnapshotsReq.setBizSerial("bizSerial");
        querySnapshotsReq.setReqSerial("reqSerial");
        querySnapshotsReq.setTemplateCodes(Arrays.asList("value"));
        when(mockEsignFeignDelegator.querySnapshotsInfo(querySnapshotsReq)).thenReturn(snapshotResponses);

        // Run the test
        final boolean result = faceIdentifyServiceUnderTest.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                rebuildPbcAgreementPopConfigs);

        // Verify the results
        assertThat(result).isFalse();
        verify(mockLendV2CacheService).cacheNeedPeopleCreditByTrialScheme("loanLifeToken", false);
    }

    @Test
    void testQueryNeedPeopleCreditByTrialScheme_EsignFeignDelegatorReturnsNoItems() {
        // Setup
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockLendV2CacheService.getNeedPeopleCreditByCache("loanLifeToken")).thenReturn(true);

        // Configure EsignFeignDelegator.querySnapshotsInfo(...).
        final QuerySnapshotsReq querySnapshotsReq = new QuerySnapshotsReq();
        querySnapshotsReq.setUid("uid");
        querySnapshotsReq.setSource("source");
        querySnapshotsReq.setBizSerial("bizSerial");
        querySnapshotsReq.setReqSerial("reqSerial");
        querySnapshotsReq.setTemplateCodes(Arrays.asList("value"));
        when(mockEsignFeignDelegator.querySnapshotsInfo(querySnapshotsReq)).thenReturn(Collections.emptyList());

        // Run the test
        final boolean result = faceIdentifyServiceUnderTest.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                rebuildPbcAgreementPopConfigs);

        // Verify the results
        assertThat(result).isTrue();
        verify(mockLendV2CacheService).cacheNeedPeopleCreditByTrialScheme("loanLifeToken", false);
    }

    @Test
    void testJudgeNeedSignPeopleCredit() {
        // Setup
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();

        // Configure EsignFeignDelegator.querySnapshotsInfo(...).
        final SnapshotResponse snapshotResponse = new SnapshotResponse();
        snapshotResponse.setSnapshotId(0L);
        snapshotResponse.setDetailId(0L);
        snapshotResponse.setReqSerial("reqSerial");
        snapshotResponse.setBizSerial("bizSerial");
        snapshotResponse.setSealTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<SnapshotResponse> snapshotResponses = Arrays.asList(snapshotResponse);
        final QuerySnapshotsReq querySnapshotsReq = new QuerySnapshotsReq();
        querySnapshotsReq.setUid("uid");
        querySnapshotsReq.setSource("source");
        querySnapshotsReq.setBizSerial("bizSerial");
        querySnapshotsReq.setReqSerial("reqSerial");
        querySnapshotsReq.setTemplateCodes(Arrays.asList("value"));
        when(mockEsignFeignDelegator.querySnapshotsInfo(querySnapshotsReq)).thenReturn(snapshotResponses);

        // Run the test
        final boolean result = faceIdentifyServiceUnderTest.judgeNeedSignPeopleCredit(rebuildPbcAgreementPopConfigs);

        // Verify the results
        assertThat(result).isFalse();
    }

    @Test
    void testJudgeNeedSignPeopleCredit_EsignFeignDelegatorReturnsNoItems() {
        // Setup
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();

        // Configure EsignFeignDelegator.querySnapshotsInfo(...).
        final QuerySnapshotsReq querySnapshotsReq = new QuerySnapshotsReq();
        querySnapshotsReq.setUid("uid");
        querySnapshotsReq.setSource("source");
        querySnapshotsReq.setBizSerial("bizSerial");
        querySnapshotsReq.setReqSerial("reqSerial");
        querySnapshotsReq.setTemplateCodes(Arrays.asList("value"));
        when(mockEsignFeignDelegator.querySnapshotsInfo(querySnapshotsReq)).thenReturn(Collections.emptyList());

        // Run the test
        final boolean result = faceIdentifyServiceUnderTest.judgeNeedSignPeopleCredit(rebuildPbcAgreementPopConfigs);

        // Verify the results
        assertThat(result).isTrue();
    }

    @Test
    void testQueryAssetLoanAgreement() {
        // Setup
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockLendV2CacheService.getAccountType("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.queryAssetLoanAgreement("assetBanks",
                "loanLifeToken");

        // Verify the results
    }

    @Test
    void testQueryAssetLoanAgreement_SwitchConfigServiceReturnsTrue() {
        // Setup
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(true);

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.queryAssetLoanAgreement("assetBanks",
                "loanLifeToken");

        // Verify the results
    }

    @Test
    void testObtainAssetLoanAgreement() {
        // Setup
        when(mockSwitchConfigService.asyncBuildAgreementSwitch("assetBank")).thenReturn(false);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockUnionLoanService.getAssetProtocolUrl(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn("assetProtocolUrl");
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getLendV3Gray()).thenReturn(0);
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockLendV2CacheService.getAccountType("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.obtainAssetLoanAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
    }

    @Test
    void testObtainAssetLoanAgreement_SwitchConfigServiceAsyncBuildAgreementSwitchReturnsTrue() {
        // Setup
        when(mockSwitchConfigService.asyncBuildAgreementSwitch("assetBank")).thenReturn(true);
        when(mockConfigs.getLendV2CacheTimeout()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.obtainAssetLoanAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
        verify(mockCacheService).set("key", "value", 0L, TimeUnit.SECONDS);
    }

    @Test
    void testObtainAssetLoanAgreement_ConfigsGetAgreementBankNameListConfigReturnsNoItems() {
        // Setup
        when(mockSwitchConfigService.asyncBuildAgreementSwitch("assetBank")).thenReturn(true);
        when(mockConfigs.getLendV2CacheTimeout()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Collections.emptyList());
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.obtainAssetLoanAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
        verify(mockCacheService).set("key", "value", 0L, TimeUnit.SECONDS);
    }

    @Test
    void testObtainAssetLoanAgreement_ConfigsGetSpecialBanksForLandInsureReturnsNoItems() {
        // Setup
        when(mockSwitchConfigService.asyncBuildAgreementSwitch("assetBank")).thenReturn(true);
        when(mockConfigs.getLendV2CacheTimeout()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Collections.emptyList());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.obtainAssetLoanAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
        verify(mockCacheService).set("key", "value", 0L, TimeUnit.SECONDS);
    }

    @Test
    void testObtainAssetLoanAgreement_ConfigsGetMoreAgreementLightBanksReturnsNoItems() {
        // Setup
        when(mockSwitchConfigService.asyncBuildAgreementSwitch("assetBank")).thenReturn(true);
        when(mockConfigs.getLendV2CacheTimeout()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Collections.emptyList());
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.obtainAssetLoanAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
        verify(mockCacheService).set("key", "value", 0L, TimeUnit.SECONDS);
    }

    @Test
    void testObtainAssetLoanAgreement_ConfigsGetShowAgreementBankListReturnsNoItems() {
        // Setup
        when(mockSwitchConfigService.asyncBuildAgreementSwitch("assetBank")).thenReturn(true);
        when(mockConfigs.getLendV2CacheTimeout()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Collections.emptyList());

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.obtainAssetLoanAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
        verify(mockCacheService).set("key", "value", 0L, TimeUnit.SECONDS);
    }

    @Test
    void testObtainAssetLoanAgreement_ConfigsGetAgreementFromAssetListReturnsNull() {
        // Setup
        when(mockSwitchConfigService.asyncBuildAgreementSwitch("assetBank")).thenReturn(false);
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockUnionLoanService.getAssetProtocolUrl(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn("assetProtocolUrl");
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(null);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getLendV3Gray()).thenReturn(0);
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockLendV2CacheService.getAccountType("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.obtainAssetLoanAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
    }

    @Test
    void testObtainAssetLoanAgreement_ConfigsGetAgreementFromAssetListReturnsNoItems() {
        // Setup
        when(mockSwitchConfigService.asyncBuildAgreementSwitch("assetBank")).thenReturn(false);
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockUnionLoanService.getAssetProtocolUrl(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn("assetProtocolUrl");
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Collections.emptyList());

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getLendV3Gray()).thenReturn(0);
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockLendV2CacheService.getAccountType("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.obtainAssetLoanAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
    }

    @Test
    void testObtainAssetLoanAgreement_SwitchConfigServiceJudgeLendPbcAgreementPopupSwitchReturnsTrue() {
        // Setup
        when(mockSwitchConfigService.asyncBuildAgreementSwitch("assetBank")).thenReturn(false);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockUnionLoanService.getAssetProtocolUrl(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn("assetProtocolUrl");
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getLendV3Gray()).thenReturn(0);
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(true);
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.obtainAssetLoanAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
    }

    @Test
    void testAsyncBuildAgreement1() {
        // Setup
        when(mockConfigs.getLendV2CacheTimeout()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.asyncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
        verify(mockCacheService).set("key", "value", 0L, TimeUnit.SECONDS);
    }

    @Test
    void testAsyncBuildAgreement1_ConfigsGetAgreementBankNameListConfigReturnsNoItems() {
        // Setup
        when(mockConfigs.getLendV2CacheTimeout()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Collections.emptyList());
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.asyncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
        verify(mockCacheService).set("key", "value", 0L, TimeUnit.SECONDS);
    }

    @Test
    void testAsyncBuildAgreement1_ConfigsGetSpecialBanksForLandInsureReturnsNoItems() {
        // Setup
        when(mockConfigs.getLendV2CacheTimeout()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Collections.emptyList());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.asyncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
        verify(mockCacheService).set("key", "value", 0L, TimeUnit.SECONDS);
    }

    @Test
    void testAsyncBuildAgreement1_ConfigsGetMoreAgreementLightBanksReturnsNoItems() {
        // Setup
        when(mockConfigs.getLendV2CacheTimeout()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Collections.emptyList());
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.asyncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
        verify(mockCacheService).set("key", "value", 0L, TimeUnit.SECONDS);
    }

    @Test
    void testAsyncBuildAgreement1_ConfigsGetShowAgreementBankListReturnsNoItems() {
        // Setup
        when(mockConfigs.getLendV2CacheTimeout()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Collections.emptyList());

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.asyncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
        verify(mockCacheService).set("key", "value", 0L, TimeUnit.SECONDS);
    }

    @Test
    void testCacheAsyncBuildAgreementParams() {
        // Setup
        final AsyncBuildAgreementParamsBo asyncBuildAgreementParamsBo = AsyncBuildAgreementParamsBo.builder()
                .uid("uid")
                .loanLifeToken("loanLifeToken")
                .assetBank("assetBank")
                .bizType("bizType")
                .lendAmount(0)
                .stage(0)
                .lendCardNo("lendCardId")
                .repayCardNo("repayCardNo")
                .assetId("assetId")
                .lendType("lendType")
                .build();
        when(mockConfigs.getLendV2CacheTimeout()).thenReturn(0);

        // Run the test
        faceIdentifyServiceUnderTest.cacheAsyncBuildAgreementParams(asyncBuildAgreementParamsBo, "asyncAgreementKey");

        // Verify the results
        verify(mockCacheService).set("key", "value", 0L, TimeUnit.SECONDS);
    }

    @Test
    void testSyncBuildAgreement() {
        // Setup
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockUnionLoanService.getAssetProtocolUrl(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn("assetProtocolUrl");
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Arrays.asList("value"));

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLendV3Gray()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockLendV2CacheService.getAccountType("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.syncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
    }

    @Test
    void testSyncBuildAgreement_ConfigsGetAgreementFromAssetListReturnsNull() {
        // Setup
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockUnionLoanService.getAssetProtocolUrl(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn("assetProtocolUrl");
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(null);
        when(mockConfigs.getLendV3Gray()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockLendV2CacheService.getAccountType("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.syncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
    }

    @Test
    void testSyncBuildAgreement_ConfigsGetAgreementFromAssetListReturnsNoItems() {
        // Setup
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockUnionLoanService.getAssetProtocolUrl(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn("assetProtocolUrl");
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Collections.emptyList());

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLendV3Gray()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockLendV2CacheService.getAccountType("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.syncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
    }

    @Test
    void testSyncBuildAgreement_UnionLoanServiceGetOrFlashPreLendApplyRespReturnsNull() {
        // Setup
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockUnionLoanService.getAssetProtocolUrl(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn("assetProtocolUrl");
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Arrays.asList("value"));
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(null);
        when(mockConfigs.getLendV3Gray()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockLendV2CacheService.getAccountType("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.syncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
    }

    @Test
    void testSyncBuildAgreement_SwitchConfigServiceReturnsTrue() {
        // Setup
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockUnionLoanService.getAssetProtocolUrl(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn("assetProtocolUrl");
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Arrays.asList("value"));

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLendV3Gray()).thenReturn(0);
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(true);

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.syncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
    }

    @Test
    void testSyncBuildAgreement_ConfigsGetAgreementBankNameListConfigReturnsNoItems() {
        // Setup
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockUnionLoanService.getAssetProtocolUrl(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn("assetProtocolUrl");
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Arrays.asList("value"));

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLendV3Gray()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Collections.emptyList());
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.syncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
    }

    @Test
    void testSyncBuildAgreement_ConfigsGetSpecialBanksForLandInsureReturnsNoItems() {
        // Setup
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockUnionLoanService.getAssetProtocolUrl(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn("assetProtocolUrl");
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Arrays.asList("value"));

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLendV3Gray()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Collections.emptyList());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.syncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
    }

    @Test
    void testSyncBuildAgreement_ConfigsGetMoreAgreementLightBanksReturnsNoItems() {
        // Setup
        when(mockConfigs.getUnionLendV2Switch()).thenReturn(0);
        when(mockUnionLoanService.getAssetProtocolUrl(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn("assetProtocolUrl");
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Arrays.asList("value"));

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLendV3Gray()).thenReturn(0);

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Collections.emptyList());
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Run the test
        final AssetLoanAgreementResp result = faceIdentifyServiceUnderTest.syncBuildAgreement("lendType", "uid",
                "loanLifeToken", "assetBank", "bizType", 0, 0, "lendCardId", "repayCardNo", "assetId");

        // Verify the results
    }

    @Test
    void testObtainAssetOpenAccountAgreement() {
        // Setup
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getTrialSchemeLandAgreement()).thenReturn(new HashMap<>());

        // Run the test
        final AssetOpenAccountAgreement result = faceIdentifyServiceUnderTest.obtainAssetOpenAccountAgreement(
                "assetBank");

        // Verify the results
    }

    @Test
    void testObtainAssetOpenAccountAgreement_ConfigsGetSpecialBanksForLandInsureReturnsNoItems() {
        // Setup
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Collections.emptyList());

        // Run the test
        final AssetOpenAccountAgreement result = faceIdentifyServiceUnderTest.obtainAssetOpenAccountAgreement(
                "assetBank");

        // Verify the results
        assertThat(result).isNull();
    }

    @Test
    void testBuildLendProtocolParam() {
        // Setup
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Run the test
        final String result = faceIdentifyServiceUnderTest.buildLendProtocolParam("lendType", "agreementUrl",
                "assetBank", "bizType", 0, 0, "lendCardId", "repayCardId", "uid", "loanLifeToken", "assetId",
                AgreementParamType.STATIC);

        // Verify the results
        assertThat(result).isEqualTo("agreementUrl");
    }

    @Test
    void testBuildLendProtocolParam_ConfigsGetAgreementBankNameListConfigReturnsNoItems() {
        // Setup
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Collections.emptyList());
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Run the test
        final String result = faceIdentifyServiceUnderTest.buildLendProtocolParam("lendType", "agreementUrl",
                "assetBank", "bizType", 0, 0, "lendCardId", "repayCardId", "uid", "loanLifeToken", "assetId",
                AgreementParamType.STATIC);

        // Verify the results
        assertThat(result).isEqualTo("agreementUrl");
    }

    @Test
    void testBuildLendProtocolParam_ConfigsGetSpecialBanksForLandInsureReturnsNoItems() {
        // Setup
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Collections.emptyList());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Run the test
        final String result = faceIdentifyServiceUnderTest.buildLendProtocolParam("lendType", "agreementUrl",
                "assetBank", "bizType", 0, 0, "lendCardId", "repayCardId", "uid", "loanLifeToken", "assetId",
                AgreementParamType.STATIC);

        // Verify the results
        assertThat(result).isEqualTo("agreementUrl");
    }

    @Test
    void testBuildLendProtocolParam_ConfigsGetMoreAgreementLightBanksReturnsNoItems() {
        // Setup
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Collections.emptyList());
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");

        // Run the test
        final String result = faceIdentifyServiceUnderTest.buildLendProtocolParam("lendType", "agreementUrl",
                "assetBank", "bizType", 0, 0, "lendCardId", "repayCardId", "uid", "loanLifeToken", "assetId",
                AgreementParamType.STATIC);

        // Verify the results
        assertThat(result).isEqualTo("agreementUrl");
    }

    @Test
    void testQueryPbcAgreement() {
        // Setup
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockLendV2CacheService.getAccountType("loanLifeToken")).thenReturn("result");

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Configure UnionLoanService.preLend(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.preLend(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        // Run the test
        final PbcAgreementResp result = faceIdentifyServiceUnderTest.queryPbcAgreement("assetBanks", 0, 0,
                "loanLifeToken", "uid");

        // Verify the results
    }

    @Test
    void testQueryPbcAgreement_SwitchConfigServiceReturnsTrue() {
        // Setup
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(true);

        // Configure Configs.getRebuildPbcAgreementPopConfigs(...).
        final RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = RebuildPbcAgreementPopConfigs.builder()
                .needZhx(false)
                .peopleCreditSignDays(0)
                .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build())
                .title("title")
                .needQueryTemplateCodes(Arrays.asList("value"))
                .build();
        when(mockConfigs.getRebuildPbcAgreementPopConfigs()).thenReturn(rebuildPbcAgreementPopConfigs);

        when(mockFaceIdentifyService.queryNeedPeopleCreditByTrialScheme("loanLifeToken",
                RebuildPbcAgreementPopConfigs.builder()
                        .needZhx(false)
                        .peopleCreditSignDays(0)
                        .zhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .peopleCreditAndZhxAgreementBo(PbcAgreementPopBo.AgreementBo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .isOldLendProtocol(false)
                                .build())
                        .title("title")
                        .needQueryTemplateCodes(Arrays.asList("value"))
                        .build())).thenReturn(false);
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Configure UnionLoanService.preLend(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.preLend(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        // Run the test
        final PbcAgreementResp result = faceIdentifyServiceUnderTest.queryPbcAgreement("assetBanks", 0, 0,
                "loanLifeToken", "uid");

        // Verify the results
    }

    @Test
    void testQueryPbcAgreement_ConfigsGetShowAgreementBankListReturnsNoItems() {
        // Setup
        when(mockConfigs.getPbcAgreementPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockSwitchConfigService.judgeLendPbcAgreementPopupSwitch()).thenReturn(false);
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Collections.emptyList());

        // Run the test
        final PbcAgreementResp result = faceIdentifyServiceUnderTest.queryPbcAgreement("assetBanks", 0, 0,
                "loanLifeToken", "uid");

        // Verify the results
    }

    @Test
    void testNeedFaceIdentify() {
        // Setup
        when(mockCacheService.get("key")).thenReturn("result");

        // Configure BusinessSupplementRecordService.queryRecord(...).
        final BusinessSupplementRecord businessSupplementRecord = BusinessSupplementRecord.builder()
                .enTerFaceIdentityTimes(0)
                .build();
        when(mockRecordService.queryRecord()).thenReturn(businessSupplementRecord);

        // Configure Configs.getBankFaceIdentifyConfig(...).
        final BankFaceIdentifyConfig bankFaceIdentifyConfig = BankFaceIdentifyConfig.builder()
                .bankFaceIdentifyMap(new HashMap<>())
                .build();
        when(mockConfigs.getBankFaceIdentifyConfig()).thenReturn(bankFaceIdentifyConfig);

        when(mockConfigs.getFaceIdentifyPopConfig()).thenReturn(new HashMap<>());
        when(mockConfigs.getMagicQueryGrayConfig()).thenReturn(0);
        when(mockMagicService.getMagicDataV2("uid", Arrays.asList("value"))).thenReturn(new HashMap<>());

        // Configure MagicQueryApiService.getValuesV2(...).
        final CommonResponseV2 commonResponseV2 = new CommonResponseV2(0, "message", new HashMap<>());
        when(mockMagicQueryApiService.getValuesV2("uid", Arrays.asList("value"), new HashMap<>()))
                .thenReturn(commonResponseV2);

        when(mockConfigs.getTencentFaceAssetList()).thenReturn(Arrays.asList("value"));

        // Configure UserApplyInfoDelegator.getUserApplyInfo(...).
        final UserApplyInfo userApplyInfo = new UserApplyInfo();
        userApplyInfo.setUid("uid");
        userApplyInfo.setName("name");
        userApplyInfo.setIdentificationNo("identificationNo");
        userApplyInfo.setMobile("mobile");
        userApplyInfo.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockUserApplyInfoDelegator.getUserApplyInfo("uid")).thenReturn(userApplyInfo);

        // Configure ApplyCenterFeignClient.judgeNeedFaceRecognize(...).
        final JudgeNeedFaceRecognizeResp judgeNeedFaceRecognizeResp = new JudgeNeedFaceRecognizeResp();
        judgeNeedFaceRecognizeResp.setNeedFaceRecognition(false);
        judgeNeedFaceRecognizeResp.setSupplier(InfoSupplerEnum.FACE_QCLOUD);
        final QCloudFacePreData qCloudFacePreData = new QCloudFacePreData();
        qCloudFacePreData.setSign("sign");
        qCloudFacePreData.setOrderNo("orderNo");
        qCloudFacePreData.setFaceId("faceId");
        qCloudFacePreData.setLivingType(QCloudLivingTypeEnum.None);
        qCloudFacePreData.setNonceStr("nonce");
        judgeNeedFaceRecognizeResp.setQCloudFacePreData(qCloudFacePreData);
        when(mockApplyCenterFeignClient.judgeNeedFaceRecognize(
                new JudgeNeedFaceRecognizeReq("uid", "mobile", "idNo", "name",
                        InfoCollectSceneEnum.LEND_FOR_QCLOUD_FACE))).thenReturn(judgeNeedFaceRecognizeResp);

        // Run the test
        final NeedFaceIdentifyResp result = faceIdentifyServiceUnderTest.needFaceIdentify("assetBank", "loanLifeToken");

        // Verify the results
        verify(mockRecordService).storageRecord(any(BusinessSupplementRecord.class));
        verify(mockExceptionCommonService).dealMagicResp(new CommonResponseV2(0, "message", new HashMap<>()));
    }

    @Test
    void testNeedFaceIdentify_MagicQueryApiServiceReturnsNull() {
        // Setup
        when(mockConfigs.getMagicQueryGrayConfig()).thenReturn(0);
        when(mockMagicQueryApiService.getValuesV2("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(null);

        // Run the test
        final NeedFaceIdentifyResp result = faceIdentifyServiceUnderTest.needFaceIdentify("assetBank", "loanLifeToken");

        // Verify the results
    }

    @Test
    void testNeedFaceIdentify_ConfigsGetTencentFaceAssetListReturnsNoItems() {
        // Setup
        when(mockConfigs.getTencentFaceAssetList()).thenReturn(Collections.emptyList());

        // Run the test
        final NeedFaceIdentifyResp result = faceIdentifyServiceUnderTest.needFaceIdentify("assetBank", "loanLifeToken");

        // Verify the results
    }

    @Test
    void testFaceIdentify() {
        // Setup
        final FaceIdentifyReq faceIdentifyReq = FaceIdentifyReq.builder()
                .queryImages(Arrays.asList("value"))
                .livenessData("livenessData")
                .uid("uid")
                .assetId("assetId")
                .infoSupplier("infoSupplier")
                .sign("sign")
                .liveRate("liveRate")
                .similarity("similarity")
                .faceId("faceId")
                .orderNo("orderNo")
                .userImageString("userImageString")
                .loanLifeToken("loanLifeToken")
                .livingType(QCloudLivingTypeEnum.None)
                .protobufSign("protobufSign")
                .build();
        when(mockLendV2CacheService.getAssetBank("loanLifeToken")).thenReturn("assetId");

        // Run the test
        faceIdentifyServiceUnderTest.faceIdentify(faceIdentifyReq);

        // Verify the results
        verify(mockS3Service).uploadFile(eq("bucketName"), eq("/face/photo/"), eq("keyName"), any(InputStream.class),
                eq("contentType"), eq(0L));
        verify(mockCreditCoreDelegator).verifySignSt("uid", "protobufSign", "livenessData");

        // Confirm ApplyCenterFeignClient.saveFaceInfo(...).
        final SaveFaceInfoReq saveFaceInfoReq = new SaveFaceInfoReq();
        saveFaceInfoReq.setUid("uid");
        saveFaceInfoReq.setSupplementScene("LEND");
        saveFaceInfoReq.setSubScene("assetId");
        saveFaceInfoReq.setNeedQuerySupplier(false);
        saveFaceInfoReq.setLivenessData("livenessData");
        final ImageInfoBO photo1 = new ImageInfoBO();
        saveFaceInfoReq.setPhoto1(photo1);
        final ImageInfoBO photo2 = new ImageInfoBO();
        saveFaceInfoReq.setPhoto2(photo2);
        final ImageInfoBO photo3 = new ImageInfoBO();
        saveFaceInfoReq.setPhoto3(photo3);
        final ImageInfoBO photo4 = new ImageInfoBO();
        saveFaceInfoReq.setPhoto4(photo4);
        saveFaceInfoReq.setSupplier("infoSupplier");
        final QCloudFaceDataBo qCloudFaceDataBo = new QCloudFaceDataBo();
        saveFaceInfoReq.setQCloudFaceDataBo(qCloudFaceDataBo);
        verify(mockApplyCenterFeignClient).saveFaceInfo(saveFaceInfoReq);
        verify(mockCacheService).set("key", "assetId", 1L, TimeUnit.HOURS);
        verify(mockCorrelationService).sendFaceCorrelationData(any(FaceIdentifyReq.class), eq("bucketName"),
                eq(Arrays.asList("value")), eq("/face/photo/"));
    }

    @Test
    void testBuildValueByMagic() {
        // Setup
        final BankFaceIdentifyConfig bankFaceIdentifyConfig = BankFaceIdentifyConfig.builder()
                .bankFaceIdentifyMap(new HashMap<>())
                .build();
        final NeedFaceIdentifyResp resp = NeedFaceIdentifyResp.builder()
                .needFaceIdentify(false)
                .assetId("assetId")
                .needHalfScreenPop(false)
                .halfScreenPop(NeedFaceIdentifyResp.HalfScreenPop.builder()
                        .title("popTitle")
                        .popContent("popContent")
                        .imageUrl("imageUrl")
                        .popButtonName("popButtonName")
                        .build())
                .failPop(NeedFaceIdentifyResp.FailPop.builder()
                        .failContent("failContent")
                        .failLeftButtonName("failLeftButtonName")
                        .failRightButtonName("failRightButtonName")
                        .build())
                .toastContent("toastContent")
                .orderNo("orderNo")
                .nonce("nonce")
                .sign("sign")
                .faceId("faceId")
                .apiVersion("apiVersion")
                .livingType(QCloudLivingTypeEnum.None)
                .infoSupplier("infoSupplier")
                .mobile("mobile")
                .build();
        when(mockConfigs.getMagicQueryGrayConfig()).thenReturn(0);
        when(mockMagicService.getMagicDataV2("uid", Arrays.asList("value"))).thenReturn(new HashMap<>());

        // Configure MagicQueryApiService.getValuesV2(...).
        final CommonResponseV2 commonResponseV2 = new CommonResponseV2(0, "message", new HashMap<>());
        when(mockMagicQueryApiService.getValuesV2("uid", Arrays.asList("value"), new HashMap<>()))
                .thenReturn(commonResponseV2);

        when(mockConfigs.getTencentFaceAssetList()).thenReturn(Arrays.asList("value"));

        // Configure UserApplyInfoDelegator.getUserApplyInfo(...).
        final UserApplyInfo userApplyInfo = new UserApplyInfo();
        userApplyInfo.setUid("uid");
        userApplyInfo.setName("name");
        userApplyInfo.setIdentificationNo("identificationNo");
        userApplyInfo.setMobile("mobile");
        userApplyInfo.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockUserApplyInfoDelegator.getUserApplyInfo("uid")).thenReturn(userApplyInfo);

        // Configure ApplyCenterFeignClient.judgeNeedFaceRecognize(...).
        final JudgeNeedFaceRecognizeResp judgeNeedFaceRecognizeResp = new JudgeNeedFaceRecognizeResp();
        judgeNeedFaceRecognizeResp.setNeedFaceRecognition(false);
        judgeNeedFaceRecognizeResp.setSupplier(InfoSupplerEnum.FACE_QCLOUD);
        final QCloudFacePreData qCloudFacePreData = new QCloudFacePreData();
        qCloudFacePreData.setSign("sign");
        qCloudFacePreData.setOrderNo("orderNo");
        qCloudFacePreData.setFaceId("faceId");
        qCloudFacePreData.setLivingType(QCloudLivingTypeEnum.None);
        qCloudFacePreData.setNonceStr("nonce");
        judgeNeedFaceRecognizeResp.setQCloudFacePreData(qCloudFacePreData);
        when(mockApplyCenterFeignClient.judgeNeedFaceRecognize(
                new JudgeNeedFaceRecognizeReq("uid", "mobile", "idNo", "name",
                        InfoCollectSceneEnum.LEND_FOR_QCLOUD_FACE))).thenReturn(judgeNeedFaceRecognizeResp);

        // Run the test
        final Boolean result = faceIdentifyServiceUnderTest.buildValueByMagic("bank", bankFaceIdentifyConfig, "uid",
                resp);

        // Verify the results
        assertThat(result).isFalse();
        verify(mockExceptionCommonService).dealMagicResp(new CommonResponseV2(0, "message", new HashMap<>()));
    }

    @Test
    void testBuildValueByMagic_MagicQueryApiServiceReturnsNull() {
        // Setup
        final BankFaceIdentifyConfig bankFaceIdentifyConfig = BankFaceIdentifyConfig.builder()
                .bankFaceIdentifyMap(new HashMap<>())
                .build();
        final NeedFaceIdentifyResp resp = NeedFaceIdentifyResp.builder()
                .needFaceIdentify(false)
                .assetId("assetId")
                .needHalfScreenPop(false)
                .halfScreenPop(NeedFaceIdentifyResp.HalfScreenPop.builder()
                        .title("popTitle")
                        .popContent("popContent")
                        .imageUrl("imageUrl")
                        .popButtonName("popButtonName")
                        .build())
                .failPop(NeedFaceIdentifyResp.FailPop.builder()
                        .failContent("failContent")
                        .failLeftButtonName("failLeftButtonName")
                        .failRightButtonName("failRightButtonName")
                        .build())
                .toastContent("toastContent")
                .orderNo("orderNo")
                .nonce("nonce")
                .sign("sign")
                .faceId("faceId")
                .apiVersion("apiVersion")
                .livingType(QCloudLivingTypeEnum.None)
                .infoSupplier("infoSupplier")
                .mobile("mobile")
                .build();
        when(mockConfigs.getMagicQueryGrayConfig()).thenReturn(0);
        when(mockMagicQueryApiService.getValuesV2("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(null);

        // Run the test
        final Boolean result = faceIdentifyServiceUnderTest.buildValueByMagic("bank", bankFaceIdentifyConfig, "uid",
                resp);

        // Verify the results
        assertThat(result).isNull();
    }

    @Test
    void testBuildValueByMagic_ConfigsGetTencentFaceAssetListReturnsNoItems() {
        // Setup
        final BankFaceIdentifyConfig bankFaceIdentifyConfig = BankFaceIdentifyConfig.builder()
                .bankFaceIdentifyMap(new HashMap<>())
                .build();
        final NeedFaceIdentifyResp resp = NeedFaceIdentifyResp.builder()
                .needFaceIdentify(false)
                .assetId("assetId")
                .needHalfScreenPop(false)
                .halfScreenPop(NeedFaceIdentifyResp.HalfScreenPop.builder()
                        .title("popTitle")
                        .popContent("popContent")
                        .imageUrl("imageUrl")
                        .popButtonName("popButtonName")
                        .build())
                .failPop(NeedFaceIdentifyResp.FailPop.builder()
                        .failContent("failContent")
                        .failLeftButtonName("failLeftButtonName")
                        .failRightButtonName("failRightButtonName")
                        .build())
                .toastContent("toastContent")
                .orderNo("orderNo")
                .nonce("nonce")
                .sign("sign")
                .faceId("faceId")
                .apiVersion("apiVersion")
                .livingType(QCloudLivingTypeEnum.None)
                .infoSupplier("infoSupplier")
                .mobile("mobile")
                .build();
        when(mockConfigs.getTencentFaceAssetList()).thenReturn(Collections.emptyList());

        // Run the test
        final Boolean result = faceIdentifyServiceUnderTest.buildValueByMagic("bank", bankFaceIdentifyConfig, "uid",
                resp);

        // Verify the results
        assertThat(result).isTrue();
    }

    @Test
    void testGetAssetProtocolUrl() {
        // Setup
        final UnionLoanReq unionLoanReq = UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build();
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Arrays.asList("value"));

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        // Run the test
        final String result = faceIdentifyServiceUnderTest.getAssetProtocolUrl(unionLoanReq);

        // Verify the results
        assertThat(result).isEqualTo("assetProtocolUrl");
    }

    @Test
    void testGetAssetProtocolUrl_ConfigsReturnsNull() {
        // Setup
        final UnionLoanReq unionLoanReq = UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build();
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(null);

        // Run the test
        final String result = faceIdentifyServiceUnderTest.getAssetProtocolUrl(unionLoanReq);

        // Verify the results
        assertThat(result).isNull();
    }

    @Test
    void testGetAssetProtocolUrl_ConfigsReturnsNoItems() {
        // Setup
        final UnionLoanReq unionLoanReq = UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build();
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Collections.emptyList());

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        // Run the test
        final String result = faceIdentifyServiceUnderTest.getAssetProtocolUrl(unionLoanReq);

        // Verify the results
        assertThat(result).isEqualTo("assetProtocolUrl");
    }

    @Test
    void testGetAssetProtocolUrl_UnionLoanServiceReturnsNull() {
        // Setup
        final UnionLoanReq unionLoanReq = UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build();
        when(mockConfigs.getAgreementFromAssetList()).thenReturn(Arrays.asList("value"));
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(null);

        // Run the test
        final String result = faceIdentifyServiceUnderTest.getAssetProtocolUrl(unionLoanReq);

        // Verify the results
        assertThat(result).isNull();
    }

    @Test
    void testAsyncBuildAgreement2() {
        // Setup
        final AsyncBuildAgreementReq asyncBuildAgreementReq = AsyncBuildAgreementReq.builder()
                .asyncAgreementKey("asyncAgreementKey")
                .userAction(false)
                .build();
        final AsyncBuildAgreementResp expectedResult = AsyncBuildAgreementResp.builder()
                .assetLoanAgreement(AssetLoanAgreementResp.builder()
                        .defaultCheck(false)
                        .checkDesc("checkDesc")
                        .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .build()))
                        .tipForUnchecked("tipForUnchecked")
                        .needAsyncAgreement(false)
                        .asyncAgreementKey("asyncAgreementKey")
                        .build())
                .pbcAgreement(PbcAgreementResp.builder()
                        .popContractBeanList(Arrays.asList(PbcAgreementResp.PbcAgreement.builder()
                                .title("title")
                                .protocolUrl("popupProtocolUrl")
                                .popButtonName("popButtonName")
                                .needCountDown(false)
                                .countDownTimes(0)
                                .build()))
                        .build())
                .build();
        when(mockCacheService.get("asyncAgreementKey")).thenReturn("result");

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Run the test
        final AsyncBuildAgreementResp result = faceIdentifyServiceUnderTest.asyncBuildAgreement(asyncBuildAgreementReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testAsyncBuildAgreement2_ConfigsGetAgreementBankNameListConfigReturnsNoItems() {
        // Setup
        final AsyncBuildAgreementReq asyncBuildAgreementReq = AsyncBuildAgreementReq.builder()
                .asyncAgreementKey("asyncAgreementKey")
                .userAction(false)
                .build();
        final AsyncBuildAgreementResp expectedResult = AsyncBuildAgreementResp.builder()
                .assetLoanAgreement(AssetLoanAgreementResp.builder()
                        .defaultCheck(false)
                        .checkDesc("checkDesc")
                        .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .build()))
                        .tipForUnchecked("tipForUnchecked")
                        .needAsyncAgreement(false)
                        .asyncAgreementKey("asyncAgreementKey")
                        .build())
                .pbcAgreement(PbcAgreementResp.builder()
                        .popContractBeanList(Arrays.asList(PbcAgreementResp.PbcAgreement.builder()
                                .title("title")
                                .protocolUrl("popupProtocolUrl")
                                .popButtonName("popButtonName")
                                .needCountDown(false)
                                .countDownTimes(0)
                                .build()))
                        .build())
                .build();
        when(mockCacheService.get("asyncAgreementKey")).thenReturn("result");

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Collections.emptyList());
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Run the test
        final AsyncBuildAgreementResp result = faceIdentifyServiceUnderTest.asyncBuildAgreement(asyncBuildAgreementReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testAsyncBuildAgreement2_ConfigsGetSpecialBanksForLandInsureReturnsNoItems() {
        // Setup
        final AsyncBuildAgreementReq asyncBuildAgreementReq = AsyncBuildAgreementReq.builder()
                .asyncAgreementKey("asyncAgreementKey")
                .userAction(false)
                .build();
        final AsyncBuildAgreementResp expectedResult = AsyncBuildAgreementResp.builder()
                .assetLoanAgreement(AssetLoanAgreementResp.builder()
                        .defaultCheck(false)
                        .checkDesc("checkDesc")
                        .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .build()))
                        .tipForUnchecked("tipForUnchecked")
                        .needAsyncAgreement(false)
                        .asyncAgreementKey("asyncAgreementKey")
                        .build())
                .pbcAgreement(PbcAgreementResp.builder()
                        .popContractBeanList(Arrays.asList(PbcAgreementResp.PbcAgreement.builder()
                                .title("title")
                                .protocolUrl("popupProtocolUrl")
                                .popButtonName("popButtonName")
                                .needCountDown(false)
                                .countDownTimes(0)
                                .build()))
                        .build())
                .build();
        when(mockCacheService.get("asyncAgreementKey")).thenReturn("result");

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Collections.emptyList());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Run the test
        final AsyncBuildAgreementResp result = faceIdentifyServiceUnderTest.asyncBuildAgreement(asyncBuildAgreementReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testAsyncBuildAgreement2_ConfigsGetMoreAgreementLightBanksReturnsNoItems() {
        // Setup
        final AsyncBuildAgreementReq asyncBuildAgreementReq = AsyncBuildAgreementReq.builder()
                .asyncAgreementKey("asyncAgreementKey")
                .userAction(false)
                .build();
        final AsyncBuildAgreementResp expectedResult = AsyncBuildAgreementResp.builder()
                .assetLoanAgreement(AssetLoanAgreementResp.builder()
                        .defaultCheck(false)
                        .checkDesc("checkDesc")
                        .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .build()))
                        .tipForUnchecked("tipForUnchecked")
                        .needAsyncAgreement(false)
                        .asyncAgreementKey("asyncAgreementKey")
                        .build())
                .pbcAgreement(PbcAgreementResp.builder()
                        .popContractBeanList(Arrays.asList(PbcAgreementResp.PbcAgreement.builder()
                                .title("title")
                                .protocolUrl("popupProtocolUrl")
                                .popButtonName("popButtonName")
                                .needCountDown(false)
                                .countDownTimes(0)
                                .build()))
                        .build())
                .build();
        when(mockCacheService.get("asyncAgreementKey")).thenReturn("result");

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Collections.emptyList());
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Arrays.asList("value"));

        // Run the test
        final AsyncBuildAgreementResp result = faceIdentifyServiceUnderTest.asyncBuildAgreement(asyncBuildAgreementReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testAsyncBuildAgreement2_ConfigsGetShowAgreementBankListReturnsNoItems() {
        // Setup
        final AsyncBuildAgreementReq asyncBuildAgreementReq = AsyncBuildAgreementReq.builder()
                .asyncAgreementKey("asyncAgreementKey")
                .userAction(false)
                .build();
        final AsyncBuildAgreementResp expectedResult = AsyncBuildAgreementResp.builder()
                .assetLoanAgreement(AssetLoanAgreementResp.builder()
                        .defaultCheck(false)
                        .checkDesc("checkDesc")
                        .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                                .agreementName("agreementName")
                                .agreementUrl("assetProtocolUrl")
                                .build()))
                        .tipForUnchecked("tipForUnchecked")
                        .needAsyncAgreement(false)
                        .asyncAgreementKey("asyncAgreementKey")
                        .build())
                .pbcAgreement(PbcAgreementResp.builder()
                        .popContractBeanList(Arrays.asList(PbcAgreementResp.PbcAgreement.builder()
                                .title("title")
                                .protocolUrl("popupProtocolUrl")
                                .popButtonName("popButtonName")
                                .needCountDown(false)
                                .countDownTimes(0)
                                .build()))
                        .build())
                .build();
        when(mockCacheService.get("asyncAgreementKey")).thenReturn("result");

        // Configure FaceIdentifyService.queryAgreementConfig(...).
        final PbcAgreementPopBo pbcAgreementPopBo = PbcAgreementPopBo.builder()
                .defaultCheck(false)
                .agreementList(Arrays.asList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .isOldLendProtocol(false)
                        .build()))
                .checkDesc("checkDesc")
                .tipForUnchecked("tipForUnchecked")
                .showAgreement(false)
                .needCheckBox(false)
                .title("title")
                .protocolUrl("popupProtocolUrl")
                .popButtonName("popButtonName")
                .needCountDown(false)
                .countDownTimes(0)
                .build();
        when(mockFaceIdentifyService.queryAgreementConfig("assetBank", "loanLifeToken")).thenReturn(pbcAgreementPopBo);

        // Configure LendMatchManage.buildAssetLoanAgreementLendV3(...).
        final AssetLoanAgreementResp assetLoanAgreementResp = AssetLoanAgreementResp.builder()
                .defaultCheck(false)
                .checkDesc("checkDesc")
                .agreementList(Arrays.asList(AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName("agreementName")
                        .agreementUrl("assetProtocolUrl")
                        .build()))
                .tipForUnchecked("tipForUnchecked")
                .needAsyncAgreement(false)
                .asyncAgreementKey("asyncAgreementKey")
                .build();
        when(mockLendMatchManage.buildAssetLoanAgreementLendV3(any(PbcAgreementPopBo.class)))
                .thenReturn(assetLoanAgreementResp);

        // Configure UnionLoanService.getOrFlashPreLendApplyResp(...).
        final PreLendApplyResp preLendApplyResp = PreLendApplyResp.builder()
                .url("assetProtocolUrl")
                .popupProtocolUrl("popupProtocolUrl")
                .build();
        when(mockUnionLoanService.getOrFlashPreLendApplyResp(UnionLoanReq.builder()
                .uid("uid")
                .amount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .bank("assetBank")
                .lendType("lendType")
                .lendCardId("lendCardId")
                .build())).thenReturn(preLendApplyResp);

        when(mockConfigs.getLightLendAgreement()).thenReturn(new HashMap<>());
        when(mockConfigs.getLendAgreementAddGray()).thenReturn(0);
        when(mockLendV2CacheService.queryFreeRepayProductCd("loanLifeToken")).thenReturn("result");

        // Configure CardDelegator.getCardsByCardId(...).
        final CardBo cardBo = new CardBo();
        cardBo.setCardName("cardName");
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardNo("cardNo");
        when(mockCardDelegator.getCardsByCardId("lendCardId")).thenReturn(cardBo);

        when(mockConfigs.getAgreementBankNameListConfig()).thenReturn(Arrays.asList("value"));
        when(mockConfigs.getSpecialBanksForLandInsure()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryLandBankCacheRate("uid")).thenReturn(new HashMap<>());
        when(mockConfigs.getMoreAgreementLightBanks()).thenReturn(Arrays.asList("value"));
        when(mockLendV2CacheService.queryBusinessModel("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryFundGuaranteeMode("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryChoosePurpose("loanLifeToken")).thenReturn("result");
        when(mockLendV2CacheService.queryCapitalIRRPreposition("loanLifeToken")).thenReturn("result");
        when(mockConfigs.getShowAgreementBankList()).thenReturn(Collections.emptyList());

        // Run the test
        final AsyncBuildAgreementResp result = faceIdentifyServiceUnderTest.asyncBuildAgreement(asyncBuildAgreementReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testQueryAgreementEmailAddress() {
        // Setup
        // Configure CustomerSdkSupportService.getUserApplyInfo(...).
        final UserApplyInfoResp userApplyInfoResp = new UserApplyInfoResp();
        userApplyInfoResp.setUid("uid");
        userApplyInfoResp.setModifyTimestamp(0L);
        userApplyInfoResp.setIdCardFront("idCardFront");
        userApplyInfoResp.setIdCardBack("idCardBack");
        userApplyInfoResp.setEmail("email");
        final List<UserApplyInfoResp> respList = Arrays.asList(userApplyInfoResp);
        when(mockCustomerSdk.getUserApplyInfo(
                new UserApplyInfoReq("uid", "mobile", "idCard", "auditMobile", false,null))).thenReturn(respList);

        // Run the test
        final String result = faceIdentifyServiceUnderTest.queryAgreementEmailAddress("uid");

        // Verify the results
        assertThat(result).isEqualTo("email");
    }

    @Test
    void testQueryAgreementEmailAddress_CustomerSdkSupportServiceReturnsNoItems() {
        // Setup
        when(mockCustomerSdk.getUserApplyInfo(
                new UserApplyInfoReq("uid", "mobile", "idCard", "auditMobile", false,null)))
                .thenReturn(Collections.emptyList());

        // Run the test
        final String result = faceIdentifyServiceUnderTest.queryAgreementEmailAddress("uid");

        // Verify the results
        assertThat(result).isNull();
    }

    @Test
    void testSendAgreementEmail() {
        // Setup
        final AgreementEmailReq agreementEmailReq = AgreementEmailReq.builder()
                .uid("uid")
                .templateCodes(Arrays.asList("value"))
                .email("email")
                .bizSerial("bizSerial")
                .build();
        when(mockConfigs.getAgreementEmailCustomerConfig()).thenReturn(new HashMap<>());

        // Configure ContractFeignClient.contractReconSubmit(...).
        final ContractReconResp contractReconResp = new ContractReconResp();
        contractReconResp.setUid("uid");
        contractReconResp.setBizSerial("bizSerial");
        contractReconResp.setBatchNo("batchNo");
        final ContractReconResp.ReconInfo reconInfo = new ContractReconResp.ReconInfo();
        reconInfo.setReconStatus("reconStatus");
        contractReconResp.setReconInfo(Arrays.asList(reconInfo));
        when(mockContractFeignClient.contractReconSubmit(any(ContractReconSubmitReq.class)))
                .thenReturn(contractReconResp);

        // Run the test
        final AgreementEmailResp result = faceIdentifyServiceUnderTest.sendAgreementEmail(agreementEmailReq);

        // Verify the results
        verify(mockPersonalInformationService).saveEmailManage("uid", "email", "bizSerial", "infoSupplier");
    }

    @Test
    void testSendAgreementEmail_ContractFeignClientReturnsNull() {
        // Setup
        final AgreementEmailReq agreementEmailReq = AgreementEmailReq.builder()
                .uid("uid")
                .templateCodes(Arrays.asList("value"))
                .email("email")
                .bizSerial("bizSerial")
                .build();
        when(mockConfigs.getAgreementEmailCustomerConfig()).thenReturn(new HashMap<>());
        when(mockContractFeignClient.contractReconSubmit(any(ContractReconSubmitReq.class))).thenReturn(null);

        // Run the test
        final AgreementEmailResp result = faceIdentifyServiceUnderTest.sendAgreementEmail(agreementEmailReq);

        // Verify the results
        verify(mockPersonalInformationService).saveEmailManage("uid", "email", "bizSerial", "infoSupplier");
    }
}
