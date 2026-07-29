package cn.caijiajia.hbloandeal.service.lendv2.prelend;

import cn.caijiajia.contract.common.req.show.ShowStaticContractsReq;
import cn.caijiajia.contract.common.resp.show.ShowStaticContractsBatchResp;
import cn.caijiajia.contract.common.resp.show.ShowStaticContractsResp;
import cn.caijiajia.hbloandeal.bo.BusinessSupplementRecord;
import cn.caijiajia.hbloandeal.bo.PbcAgreementPopBo;
import cn.caijiajia.hbloandeal.bo.agreement.AgreementContextParamsBo;
import cn.caijiajia.hbloandeal.common.bo.CostDetailSeparateConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.lend.resp.PbcAgreementResp;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.service.BusinessSupplementRecordService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.impl.AgreementAppendService;
import cn.caijiajia.hbloandeal.service.impl.FaceIdentifyService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.lendengine.common.bo.RoutableFundBo;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.core.task.TaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

/**
 * 借款提交-强制阅读测试
 *
 * @author 郭永康
 * @date 2022/01/06 2:52 下午
 */
public class AgreePbcAgreementResolverTest extends BaseMockTest {

    @InjectMocks
    private AgreePbcAgreementResolver agreePbcAgreementResolver;

    @Mock
    private LendV2CacheService lendV2CacheService;

    @Mock
    private BusinessSupplementRecordService recordService;

    @Mock
    private Configs configs;

    @Mock
    private PersonasFeignClient personasFeignClient;

    @Mock
    private FaceIdentifyService faceIdentifyService;

    @Mock
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Mock
    private TaskExecutor taskExecutor;

    @Mock
    private AssetBankConfigService assetBankConfigService;

    @Mock
    private AgreementAppendService agreementAppendService;

    @Mock
    private SwitchConfigService switchConfigService;

    @Mock
    private LendMatchManage lendMatchManage;


    private PreLendV2Req buildMockRequest() {
        return toObject("mockData/PreLendReq.json", PreLendV2Req.class);
    }

    private PbcAgreementResp buildMockPbcAgreementResp() {
        return toObject("mockData/PbcAgreement.json", PbcAgreementResp.class);
    }


    @Test
    public void test() {
        String assetBank = "XIANBANK";
        when(lendV2CacheService.getAssetBank(Mockito.any())).thenReturn(assetBank);

        String agreePbcAgreementBank = "XIANBANK";
//        when(lendV2CacheService.getAgreePbcAgreementBank(null)).thenReturn(agreePbcAgreementBank);

        BusinessSupplementRecord record = BusinessSupplementRecord.builder().accountType("accountType").build();
        when(recordService.queryRecord()).thenReturn(record);

        Integer convenientLendAgreementGray = 0;
        when(configs.getConvenientLendAgreementGray()).thenReturn(convenientLendAgreementGray);

        String lastBank = "lastBank";
//        when(lendV2CacheService.queryConvenientResultBank(null)).thenReturn(lastBank);

        CustomerInfoRes customerInfoRes = null;
//        when(personasFeignClient.queryCustomerInfo(null)).thenReturn(customerInfoRes);

        Map<String, PbcAgreementPopBo.AgreementBo> lightLendAgreement = Maps.newHashMap();
        lightLendAgreement.put("XIANBANK",PbcAgreementPopBo.AgreementBo.builder().build());
        when(configs.getLightLendAgreement()).thenReturn(lightLendAgreement);

        when(faceIdentifyService.queryPbcAgreement(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(buildMockPbcAgreementResp());


        PreLendV2Resp resp = agreePbcAgreementResolver.resolveLendProcess(buildMockRequest());

        Assert.assertEquals(resp.getLendSubmitNextStep(), LendSubmitNextStep.SHOW_PBC_AGREEMENT);

    }

    @Test
    public void mapToLenderAgreementShouldUseDisplayNameToGuest() {
        ShowStaticContractsResp.Contract contract = new ShowStaticContractsResp.Contract();
        contract.setContractName("富邦华一个人借款合同");
        contract.setContractUrl("https://example.com/contract");
        contract.setForceRead(true);

        ShowStaticContractsResp staticContractsResp = new ShowStaticContractsResp();
        staticContractsResp.setStaticContracts(Collections.singletonList(contract));

        ShowStaticContractsBatchResp.BankAssetContracts bankAssetContracts =
                new ShowStaticContractsBatchResp.BankAssetContracts();
        bankAssetContracts.setBank("FBHYBANK");
        bankAssetContracts.setAssetId("sjzql");
        bankAssetContracts.setShowStaticContractsResp(staticContractsResp);

        when(assetBankConfigService.getDisplayNameToGuest("FBHYBANK", "sjzql")).thenReturn("富邦华一");

        PbcAgreementResp.LenderAgreementV2 result = ReflectionTestUtils.invokeMethod(
                agreePbcAgreementResolver, "mapToLenderAgreement",
                bankAssetContracts, Collections.emptyList(), AgreementContextParamsBo.builder().build());

        Assert.assertNotNull(result);
        Assert.assertEquals("FBHYBANK", result.getBankCode());
        Assert.assertEquals("富邦华一", result.getBankName());
    }

    /**
     * REQ-34839：固定借款协议应追加到该资方协议列表末尾，且按该资方 bankCode/assetId 取配置
     */
    @Test
    public void mapToLenderAgreementShouldAppendFixedConfigAgreementsAtEnd() {
        ShowStaticContractsResp.Contract contract = new ShowStaticContractsResp.Contract();
        contract.setContractName("中信个人借款合同");
        contract.setContractUrl("https://example.com/contract");
        contract.setForceRead(true);

        ShowStaticContractsResp staticContractsResp = new ShowStaticContractsResp();
        staticContractsResp.setStaticContracts(Collections.singletonList(contract));

        ShowStaticContractsBatchResp.BankAssetContracts bankAssetContracts =
                new ShowStaticContractsBatchResp.BankAssetContracts();
        bankAssetContracts.setBank("CITICCFC");
        bankAssetContracts.setAssetId("CITICCFC_ZSPH_SJ_24");
        bankAssetContracts.setShowStaticContractsResp(staticContractsResp);

        when(assetBankConfigService.getDisplayNameToGuest("CITICCFC", "CITICCFC_ZSPH_SJ_24")).thenReturn("中信消金");
        // 固定协议按当前资方自己的 bankCode/assetId 取配置
        when(agreementAppendService.getFixedConfigAgreements(
                Mockito.eq("CITICCFC"), Mockito.eq("CITICCFC_ZSPH_SJ_24"), Mockito.any()))
                .thenReturn(Collections.singletonList(PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName("借款协议")
                        .agreementUrl("https://example.com/lend?assetBank=CITICCFC")
                        .build()));

        PbcAgreementResp.LenderAgreementV2 result = ReflectionTestUtils.invokeMethod(
                agreePbcAgreementResolver, "mapToLenderAgreement",
                bankAssetContracts, Collections.emptyList(), AgreementContextParamsBo.builder().build());

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.getAgreementList().size());
        // 强弹协议在前，固定借款协议在末尾
        Assert.assertEquals("中信个人借款合同", result.getAgreementList().get(0).getAgreementName());
        Assert.assertEquals("借款协议", result.getAgreementList().get(1).getAgreementName());
        Assert.assertEquals("https://example.com/lend?assetBank=CITICCFC",
                result.getAgreementList().get(1).getProtocolUrl());
        // fixedLendAgreement 标记区分：强弹协议 false，固定借款协议 true
        Assert.assertEquals(Boolean.FALSE, result.getAgreementList().get(0).getFixedLendAgreement());
        Assert.assertEquals(Boolean.TRUE, result.getAgreementList().get(1).getFixedLendAgreement());
    }

    @Test
    public void fetchLenderAgreementsBatchShouldFollowExposedLenderOrderAndSkipMissingContracts() {
        String loanLifeToken = "loanLifeToken";
        PreLendV2Req req = new PreLendV2Req();
        req.setUid("uid");

        List<RoutableFundBo> exposedLenders = Arrays.asList(
                buildRoutableFund("FOCUS_LOAN", "FOCUS_LOAN"),
                buildRoutableFund("CHANGYINCFC", "CHANGYINCFC_ZHX_23.97"),
                buildRoutableFund("CITICCFC", "CITICCFC_ZSPH_SJ_24")
        );

        ShowStaticContractsBatchResp batchResp = new ShowStaticContractsBatchResp();
        batchResp.setBankAssetContractsList(Arrays.asList(
                buildBankAssetContracts("CITICCFC", "CITICCFC_ZSPH_SJ_24", "中信协议"),
                buildBankAssetContracts("FOCUS_LOAN", "FOCUS_LOAN", "焦点协议")
        ));

        when(agreementAppendService.buildStaticContractReq(Mockito.any())).thenReturn(new ShowStaticContractsReq());
        when(agreementAppendService.getStaticContractsBatch(Mockito.any(), Mockito.anyList())).thenReturn(batchResp);
        when(assetBankConfigService.getDisplayNameToGuest("FOCUS_LOAN", "FOCUS_LOAN")).thenReturn("焦点借款");
        when(assetBankConfigService.getDisplayNameToGuest("CITICCFC", "CITICCFC_ZSPH_SJ_24")).thenReturn("中信消金");

        List<PbcAgreementResp.LenderAgreementV2> result = ReflectionTestUtils.invokeMethod(
                agreePbcAgreementResolver, "fetchLenderAgreementsBatch",
                req, loanLifeToken, exposedLenders, Collections.emptyList());

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertEquals("FOCUS_LOAN", result.get(0).getBankCode());
        Assert.assertEquals("焦点协议", result.get(0).getAgreementList().get(0).getAgreementName());
        Assert.assertEquals("CITICCFC", result.get(1).getBankCode());
        Assert.assertEquals("中信协议", result.get(1).getAgreementList().get(0).getAgreementName());
    }

    /**
     * REQ-35108：分区确认组装——同一资方协议按 contractType 拆到费用分区/协议分区，
     * 各分区进度条名/按钮/倒计时全部取资方配置，renderType=SEPARATE。
     */
    @Test
    public void buildSeparateCostDetailResponseShouldSplitByContractType() {
        String assetBank = "CITICCFC";
        // 分区配置：息费表 contractType 列表（支持多类型，本例命中 COST_DETAIL）
        when(configs.getCostDetailSeparateConfig()).thenReturn(CostDetailSeparateConfig.builder()
                .gray(1).costDetailContractTypes(Arrays.asList("COST_DETAIL", "COST_DETAIL_V2")).build());
        // 资方弹窗配置：费用分区与协议分区各自的进度条名/按钮/倒计时
        PbcAgreementPopBo popBo = PbcAgreementPopBo.builder()
                .popStyle("separate")
                .costProgressName("确认费用").costButtonName("我知道了").costCountDownTimes(3)
                .agreementProgressName("确认协议").popButtonName("同意并继续")
                .needCountDown(true).countDownTimes(5).needSlideDown(true)
                .build();
        Map<String, PbcAgreementPopBo> agreementConf = Maps.newHashMap();
        agreementConf.put(assetBank, popBo);
        when(configs.getAgreementConf()).thenReturn(agreementConf);
        Map<String, String> styleConf = Maps.newHashMap();
        styleConf.put("HEAVY", "heavy");
        when(configs.getAgreementStyleConf()).thenReturn(styleConf);

        // 一个资方，两条协议：一条息费表(COST_DETAIL) + 一条借款协议(LOAN)
        PbcAgreementResp.LenderAgreementV2 lender = PbcAgreementResp.LenderAgreementV2.builder()
                .bankName("中信消金").bankCode(assetBank)
                .agreementList(Arrays.asList(
                        PbcAgreementResp.PbcAgreementV2.builder()
                                .agreementName("综合融资成本明细").protocolUrl("https://x/cost")
                                .contractType("COST_DETAIL").fixedLendAgreement(false).build(),
                        PbcAgreementResp.PbcAgreementV2.builder()
                                .agreementName("借款协议").protocolUrl("https://x/loan")
                                .contractType("LOAN").fixedLendAgreement(true).build()))
                .build();

        PbcAgreementResp resp = ReflectionTestUtils.invokeMethod(agreePbcAgreementResolver,
                "buildSeparateCostDetailResponse", assetBank, Collections.singletonList(lender));

        Assert.assertNotNull(resp);
        Assert.assertEquals("SEPARATE", resp.getAgreementRenderType());
        Assert.assertNotNull(resp.getPopContractBeanV3());
        // 费用分区：进度条名/按钮/倒计时取 cost* 配置，仅含息费表协议
        PbcAgreementResp.AgreementTabV3 costTab = resp.getPopContractBeanV3().getCostDetailTab();
        Assert.assertNotNull(costTab);
        Assert.assertEquals("确认费用", costTab.getProgressName());
        Assert.assertEquals("我知道了", costTab.getButtonName());
        Assert.assertEquals(Boolean.TRUE, costTab.getNeedCountDown());
        Assert.assertEquals(Integer.valueOf(3), costTab.getCountDownTimes());
        Assert.assertEquals(Boolean.FALSE, costTab.getNeedSlideDown());
        Assert.assertEquals(1, costTab.getLenderList().size());
        Assert.assertEquals("综合融资成本明细",
                costTab.getLenderList().get(0).getAgreementList().get(0).getAgreementName());
        // 协议分区：进度条名取 agreementProgressName，倒计时/滑动取一期强弹配置，仅含借款协议
        PbcAgreementResp.AgreementTabV3 loanTab = resp.getPopContractBeanV3().getLoanAgreementTab();
        Assert.assertNotNull(loanTab);
        Assert.assertEquals("确认协议", loanTab.getProgressName());
        Assert.assertEquals("同意并继续", loanTab.getButtonName());
        Assert.assertEquals(Integer.valueOf(5), loanTab.getCountDownTimes());
        Assert.assertEquals(1, loanTab.getLenderList().size());
        Assert.assertEquals("借款协议",
                loanTab.getLenderList().get(0).getAgreementList().get(0).getAgreementName());
    }

    /**
     * REQ-35108：资方名下无息费表协议时，费用分区返回 null（前端不展示费用步骤），协议分区正常。
     */
    @Test
    public void buildSeparateCostDetailResponseShouldReturnNullCostTabWhenNoCostContract() {
        String assetBank = "CITICCFC";
        when(configs.getCostDetailSeparateConfig()).thenReturn(CostDetailSeparateConfig.builder()
                .gray(1).costDetailContractTypes(Collections.singletonList("COST_DETAIL")).build());
        Map<String, PbcAgreementPopBo> agreementConf = Maps.newHashMap();
        agreementConf.put(assetBank, PbcAgreementPopBo.builder().agreementProgressName("确认协议").build());
        when(configs.getAgreementConf()).thenReturn(agreementConf);
        Map<String, String> styleConf = Maps.newHashMap();
        styleConf.put("HEAVY", "heavy");
        when(configs.getAgreementStyleConf()).thenReturn(styleConf);

        PbcAgreementResp.LenderAgreementV2 lender = PbcAgreementResp.LenderAgreementV2.builder()
                .bankName("中信消金").bankCode(assetBank)
                .agreementList(Collections.singletonList(
                        PbcAgreementResp.PbcAgreementV2.builder()
                                .agreementName("借款协议").protocolUrl("https://x/loan")
                                .contractType("LOAN").fixedLendAgreement(true).build()))
                .build();

        PbcAgreementResp resp = ReflectionTestUtils.invokeMethod(agreePbcAgreementResolver,
                "buildSeparateCostDetailResponse", assetBank, Collections.singletonList(lender));

        Assert.assertNotNull(resp);
        Assert.assertNull(resp.getPopContractBeanV3().getCostDetailTab());
        Assert.assertNotNull(resp.getPopContractBeanV3().getLoanAgreementTab());
        Assert.assertEquals(1, resp.getPopContractBeanV3().getLoanAgreementTab().getLenderList().size());
    }

    private RoutableFundBo buildRoutableFund(String bankCode, String assetId) {
        RoutableFundBo routableFundBo = new RoutableFundBo();
        routableFundBo.setBankCode(bankCode);
        routableFundBo.setAssetId(assetId);
        return routableFundBo;
    }

    private ShowStaticContractsBatchResp.BankAssetContracts buildBankAssetContracts(String bank, String assetId,
                                                                                    String contractName) {
        ShowStaticContractsResp.Contract contract = new ShowStaticContractsResp.Contract();
        contract.setContractName(contractName);
        contract.setContractUrl("https://example.com/" + contractName);
        contract.setForceRead(true);

        ShowStaticContractsResp staticContractsResp = new ShowStaticContractsResp();
        staticContractsResp.setStaticContracts(Collections.singletonList(contract));

        ShowStaticContractsBatchResp.BankAssetContracts bankAssetContracts =
                new ShowStaticContractsBatchResp.BankAssetContracts();
        bankAssetContracts.setBank(bank);
        bankAssetContracts.setAssetId(assetId);
        bankAssetContracts.setShowStaticContractsResp(staticContractsResp);
        return bankAssetContracts;
    }

}
