package cn.caijiajia.channelcore.test.loancoreapi.handler;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractListQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractListQueryResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractPageUrlReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractPageUrlResp;
import cn.caijiajia.channelcoreapi.api.handler.contract.ContractListApiHandlerImpl;
import cn.caijiajia.channelcoreapi.api.handler.contract.ContractPageUrlApiHandlerImpl;
import cn.caijiajia.channelcoreapi.config.ContractConfig;
import cn.caijiajia.channelcoreapi.constants.contract.ContractPageScene;
import cn.caijiajia.channelcoreapi.domain.contract.ContractViewBO;
import cn.caijiajia.channelcoreapi.integration.contract.impl.HbContractDelegator;
import cn.caijiajia.channelcoreapi.integration.fundconfig.impl.HbFundConfigDelegator;
import cn.caijiajia.channelcoreapi.service.JwtTokenService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.contract.ContractQueryService;
import cn.caijiajia.channelcoreapi.service.contract.ContractViewService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.contract.common.resp.ContractPreviewResp;
import cn.caijiajia.contract.common.resp.StaticContractCatalogV2Resp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.fundconfig.common.base.ResponseWrapper;
import cn.caijiajia.fundconfig.common.workshop.vo.resp.FundPartnerRespVO;
import cn.caijiajia.fundconfig.feignclient.FundConfigFeignClient;
import cn.hutool.core.util.IdUtil;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author 黄士民
 * @date 2025/3/5 19:25
 */
public class ContractIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private ContractQueryService contractQueryService;

    @Autowired
    private ContractViewService contractViewService;

    @Autowired
    private ContractListApiHandlerImpl contractListApiHandler;
    @Mock
    private UserService userService;

    @Autowired
    private HbFundConfigDelegator hbFundconfigDelegator;

    @Autowired
    private HbContractDelegator hbContractDelegator;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private ContractPageUrlApiHandlerImpl contractPageUrlApiHandler;


    private void mockTest() {
        // 获取资金配置中心配置
        final FundConfigFeignClient fundConfigFeignClient = mock(FundConfigFeignClient.class);
        ReflectionTestUtils.setField(hbFundconfigDelegator, "fundConfigFeignClient", fundConfigFeignClient);
        final FundPartnerRespVO fundPartnerRespVO = super.parseObject("contract/partner_list.json", FundPartnerRespVO.class);
        ResponseWrapper fundPartnerRespVOWrapper = new ResponseWrapper<>();
        fundPartnerRespVOWrapper.setData(fundPartnerRespVO);
        when(fundConfigFeignClient.confplusPartnerList()).thenReturn(fundPartnerRespVOWrapper);
        final FundConfigLendConfig lendConfig = super.parseObject("contract/lend_config.json", FundConfigLendConfig.class);
        ResponseWrapper lendConfigWrapper = new ResponseWrapper<>();
        lendConfigWrapper.setData(lendConfig);
        when(fundConfigFeignClient.getLendConfig(any(), any())).thenReturn(lendConfigWrapper);
    }

    @Test
    public void testContractListNoMerge() {
        // 非合并协议测试
        when(userService.getUid(any(), any(), any())).thenReturn(Optional.ofNullable(IdUtil.fastSimpleUUID()));
        contractQueryService.setUserService(userService);
        mockTest();

        final ContractFeignClient contractFeignClient = mock(ContractFeignClient.class);
        ReflectionTestUtils.setField(hbContractDelegator, "contractFeignClient", contractFeignClient);
        final StaticContractCatalogV2Resp staticContractCatalogV2Resp = super.parseObject("contract/static_contract_catalog_bo.json", StaticContractCatalogV2Resp.class);
        when(contractFeignClient.showStaticCatalogsV4(any())).thenReturn(staticContractCatalogV2Resp);
        final ContractPreviewResp contractPreviewResp = super.parseObject("contract/contract_preview_bo.json", ContractPreviewResp.class);
        when(contractFeignClient.staticContractByIds(any())).thenReturn(contractPreviewResp);

        final ChannelConfigService channelConfigService = mock(ChannelConfigService.class);
        ReflectionTestUtils.setField(contractQueryService, "channelConfigService", channelConfigService);
        ReflectionTestUtils.setField(jwtTokenService, "channelConfigService", channelConfigService);
        final ContractConfig contractConfig = super.parseObject("contract/no_merge_contract_config.json", ContractConfig.class);
        when(channelConfigService.getContractConfig(any())).thenReturn(contractConfig);

        ContractListQueryReq contractListReq = new ContractListQueryReq();
        contractListReq.setCuid("C" + IdUtil.fastSimpleUUID());
        contractListReq.setChannel("hb");
        contractListReq.setContractScene(ContractPageScene.BIND_CARD);
        ContractListQueryResp handle = contractListApiHandler.handle(contractListReq);
        Assertions.assertNotNull(handle);
    }

    @Test
    public void testContractListMerge() {
        // 合并协议与非合并协议测试
        when(userService.getUid(any(), any(), any())).thenReturn(Optional.ofNullable(IdUtil.fastSimpleUUID()));
        contractQueryService.setUserService(userService);
        mockTest();

        final ContractFeignClient contractFeignClient = mock(ContractFeignClient.class);
        ReflectionTestUtils.setField(hbContractDelegator, "contractFeignClient", contractFeignClient);
        final StaticContractCatalogV2Resp staticContractCatalogV2Resp = super.parseObject("contract/static_contract_catalog_bo.json", StaticContractCatalogV2Resp.class);
        when(contractFeignClient.showStaticCatalogsV4(any())).thenReturn(staticContractCatalogV2Resp);
        final ContractPreviewResp contractPreviewResp = super.parseObject("contract/contract_preview_bo.json", ContractPreviewResp.class);
        when(contractFeignClient.staticContractByIds(any())).thenReturn(contractPreviewResp);

        final ChannelConfigService channelConfigService = mock(ChannelConfigService.class);
        ReflectionTestUtils.setField(contractQueryService, "channelConfigService", channelConfigService);
        ReflectionTestUtils.setField(jwtTokenService, "channelConfigService", channelConfigService);
        final ContractConfig contractConfig = super.parseObject("contract/merge_contract_config.json", ContractConfig.class);
        when(channelConfigService.getContractConfig(any())).thenReturn(contractConfig);

        ContractListQueryReq contractListQueryReq = new ContractListQueryReq();
        contractListQueryReq.setCuid("C" + IdUtil.fastSimpleUUID());
        contractListQueryReq.setChannel("hb");
        contractListQueryReq.setContractScene(ContractPageScene.BIND_CARD);
        ContractListQueryResp handle = contractListApiHandler.handle(contractListQueryReq);
        Assertions.assertNotNull(handle);
    }

    @Test
    public void testContractListPostLoan() {
        // 贷后协议
        when(userService.getUid(any(), any(), any())).thenReturn(Optional.ofNullable(IdUtil.fastSimpleUUID()));
        contractQueryService.setUserService(userService);
        mockTest();

        final ContractFeignClient contractFeignClient = mock(ContractFeignClient.class);
        ReflectionTestUtils.setField(hbContractDelegator, "contractFeignClient", contractFeignClient);
        final StaticContractCatalogV2Resp staticContractCatalogV2Resp = super.parseObject("contract/static_contract_catalog_bo.json", StaticContractCatalogV2Resp.class);
        when(contractFeignClient.showStaticCatalogsV4(any())).thenReturn(staticContractCatalogV2Resp);
        final ContractPreviewResp contractPreviewResp = super.parseObject("contract/contract_preview_bo.json", ContractPreviewResp.class);
        when(contractFeignClient.staticContractByIds(any())).thenReturn(contractPreviewResp);

        final ChannelConfigService channelConfigService = mock(ChannelConfigService.class);
        ReflectionTestUtils.setField(contractQueryService, "channelConfigService", channelConfigService);
        ReflectionTestUtils.setField(jwtTokenService, "channelConfigService", channelConfigService);
        final ContractConfig contractConfig = super.parseObject("contract/merge_contract_config.json", ContractConfig.class);
        when(channelConfigService.getContractConfig(any())).thenReturn(contractConfig);

        final EsignFeignDelegator esignFeignDelegator = mock(EsignFeignDelegator.class);
        ReflectionTestUtils.setField(hbContractDelegator, "esignFeignDelegator", esignFeignDelegator);
        final List<SnapshotResponse> snapshotResponses = super.parseArray("contract/snapshot_responses.json", SnapshotResponse.class);
        when(esignFeignDelegator.querySnapShotsByScene(any(), any(), any(), any(), any(), any(), any())).thenReturn(snapshotResponses);

        ContractListQueryReq contractListReq = new ContractListQueryReq();
        contractListReq.setCuid("C" + IdUtil.fastSimpleUUID());
        contractListReq.setChannelLoanId("b4fc9c6b-5d83-4bdb-9c26-d2e695c5635a");
        contractListReq.setChannel("hb");
        contractListReq.setContractScene(ContractPageScene.REPAY);
        ContractListQueryResp handle = contractListApiHandler.handle(contractListReq);
        Assertions.assertNotNull(handle);
    }

    @Test
    public void testContractListPreview() {
        // 贷前协议预览
        when(userService.getUid(any(), any(), any())).thenReturn(Optional.ofNullable(IdUtil.fastSimpleUUID()));
        contractQueryService.setUserService(userService);
        mockTest();

        final ContractFeignClient contractFeignClient = mock(ContractFeignClient.class);
        ReflectionTestUtils.setField(hbContractDelegator, "contractFeignClient", contractFeignClient);
        final ContractPreviewResp contractPreviewResp = super.parseObject("contract/contract_preview_bo.json", ContractPreviewResp.class);
        when(contractFeignClient.staticContractByIds(any())).thenReturn(contractPreviewResp);

        final ChannelConfigService channelConfigService = mock(ChannelConfigService.class);
        ReflectionTestUtils.setField(contractQueryService, "channelConfigService", channelConfigService);
        ReflectionTestUtils.setField(jwtTokenService, "channelConfigService", channelConfigService);
        final ContractConfig contractConfig = super.parseObject("contract/merge_contract_config.json", ContractConfig.class);
        when(channelConfigService.getContractConfig(any())).thenReturn(contractConfig);
        Map<String, Object> data = new HashMap<>();
        data.put("cuid", "C" + IdUtil.fastSimpleUUID());
        data.put("contractCodeId", "111");
        String preContractPreViewToken = jwtTokenService.generateToken("hb", data);
        ContractViewBO preLoanContractPreviewResp = contractViewService.preLoanContractView("hb", preContractPreViewToken);
        Assertions.assertNotNull(preLoanContractPreviewResp);
    }

    @Test
    public void testContractPageUrl() {
        mockTest();

        ContractPageUrlReq contractPageUrlReq = new ContractPageUrlReq();
        contractPageUrlReq.setCuid("C" + IdUtil.fastSimpleUUID());
        contractPageUrlReq.setChannelLoanId("b4fc9c6b-5d83-4bdb-9c26-d2e695c5635a");
        contractPageUrlReq.setChannel("hb");
        contractPageUrlReq.setContractPage(ContractPageScene.BIND_CARD);
        ContractPageUrlResp handle = contractPageUrlApiHandler.handle(contractPageUrlReq);
        Assertions.assertNotNull(handle);
    }
}

