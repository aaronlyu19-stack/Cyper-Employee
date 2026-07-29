package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.lendengine.bo.IpAssetBo;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.domain.LendIpProxy;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.BlockSceneOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import cn.caijiajia.lendengine.lendapply.service.proxyroute.IpProxyRouteService;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.mapper.LendIpProxyMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BfLendApplyDoLendPreviousIpProxyRouteModuleTest {

    @Mock
    private Configs mockConfigs;
    @Mock
    private IpProxyRouteService mockIpProxyRouteService;
    @Mock
    private LendIpProxyMapper mockLendIpProxyMapper;

    @InjectMocks
    private BfLendApplyDoLendPreviousIpProxyRouteModule bfLendApplyDoLendPreviousIpProxyRouteModuleUnderTest;

    @Test
    void testProcess() {
        // Setup
        final LendApplyCommitContext context = new LendApplyCommitContext();
        final BlockSceneOutput blockSceneOutput = new BlockSceneOutput();
        blockSceneOutput.setInvalid(false);
        blockSceneOutput.setBlockScenePayload(BlockScenePayload.builder()
                .errorCode(0)
                .errorMessage("errorMessage")
                .blockedSceneSeqNo("blockedSceneSeqNo")
                .className("className")
                .method("method")
                .lineNumber(0)
                .build());
        context.setBlockSceneOutput(blockSceneOutput);
        context.setBfLaunchTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final LendApplyCommitInput input = new LendApplyCommitInput();
        input.setUid("uid");
        input.setBizSerial("bizSerial");
        input.setBizType(BizTypeCode.BALANCE_TRANSFER);
        input.setBfLendApplyFlowEntranceEnum(BfLendApplyFlowEntranceEnum.ASSET_ACCESS);
        input.setProductCd("productCd");
        input.setBank("bank");
        context.setInput(input);
        final LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setParentBizSerial("bizSerial");
        final LendApplyBo.LendRecordDataBo lendRecordDataBo = new LendApplyBo.LendRecordDataBo();
        lendRecordDataBo.setBank("assetBank");
        lendApplyBo.setLendRecordDataBo(lendRecordDataBo);
        context.setLendApplyBo(lendApplyBo);

        final ProcessResult expectedResult = ProcessResult.builder().processExecStatus(BizFlowStatus.INIT).message("message").isSaveProcessInfo(true).build();

        // Configure Configs.getProxyRandomBankEndList(...).
        final List<IpAssetBo> ipAssetBos = Arrays.asList(new IpAssetBo("assetBank", "zoneProxyTag"));
        when(mockConfigs.getProxyRandomBankEndList()).thenReturn(ipAssetBos);

        when(mockIpProxyRouteService.queryRandomIp("assetBank")).thenReturn("remoteAddress");
        when(mockLendIpProxyMapper.insertSelective(any(LendIpProxy.class))).thenReturn(0);

        // Run the test
        final ProcessResult result = bfLendApplyDoLendPreviousIpProxyRouteModuleUnderTest.process(null, context);

        // Verify the results
        assertEquals(expectedResult, result);
        verify(mockLendIpProxyMapper).insertSelective(any(LendIpProxy.class));
    }

    @Test
    void testProcess_ConfigsReturnsNoItems() {
        // Setup
        final LendApplyCommitContext context = new LendApplyCommitContext();
        final BlockSceneOutput blockSceneOutput = new BlockSceneOutput();
        blockSceneOutput.setInvalid(false);
        blockSceneOutput.setBlockScenePayload(BlockScenePayload.builder()
                .errorCode(0)
                .errorMessage("errorMessage")
                .blockedSceneSeqNo("blockedSceneSeqNo")
                .className("className")
                .method("method")
                .lineNumber(0)
                .build());
        context.setBlockSceneOutput(blockSceneOutput);
        context.setBfLaunchTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final LendApplyCommitInput input = new LendApplyCommitInput();
        input.setUid("uid");
        input.setBizSerial("bizSerial");
        input.setBizType(BizTypeCode.BALANCE_TRANSFER);
        input.setBfLendApplyFlowEntranceEnum(BfLendApplyFlowEntranceEnum.ASSET_ACCESS);
        input.setProductCd("productCd");
        input.setBank("bank");
        context.setInput(input);
        final LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setParentBizSerial("bizSerial");
        final LendApplyBo.LendRecordDataBo lendRecordDataBo = new LendApplyBo.LendRecordDataBo();
        lendRecordDataBo.setBank("assetBank");
        lendApplyBo.setLendRecordDataBo(lendRecordDataBo);
        context.setLendApplyBo(lendApplyBo);

        final ProcessResult expectedResult = ProcessResult.builder().processExecStatus(BizFlowStatus.INIT).message("message").isSaveProcessInfo(true).build();
        when(mockConfigs.getProxyRandomBankEndList()).thenReturn(Collections.emptyList());
        when(mockIpProxyRouteService.queryRandomIp("assetBank")).thenReturn("remoteAddress");
        when(mockLendIpProxyMapper.insertSelective(any(LendIpProxy.class))).thenReturn(0);

        // Run the test
        final ProcessResult result = bfLendApplyDoLendPreviousIpProxyRouteModuleUnderTest.process(null, context);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    void testLendIpProxyInsert() {
        // Setup
        final LendApplyCommitContext context = new LendApplyCommitContext();
        final BlockSceneOutput blockSceneOutput = new BlockSceneOutput();
        blockSceneOutput.setInvalid(false);
        blockSceneOutput.setBlockScenePayload(BlockScenePayload.builder()
                .errorCode(0)
                .errorMessage("errorMessage")
                .blockedSceneSeqNo("blockedSceneSeqNo")
                .className("className")
                .method("method")
                .lineNumber(0)
                .build());
        context.setBlockSceneOutput(blockSceneOutput);
        context.setBfLaunchTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final LendApplyCommitInput input = new LendApplyCommitInput();
        input.setUid("uid");
        input.setBizSerial("bizSerial");
        input.setBizType(BizTypeCode.BALANCE_TRANSFER);
        input.setBfLendApplyFlowEntranceEnum(BfLendApplyFlowEntranceEnum.ASSET_ACCESS);
        input.setProductCd("productCd");
        input.setBank("bank");
        context.setInput(input);
        final LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setParentBizSerial("bizSerial");
        final LendApplyBo.LendRecordDataBo lendRecordDataBo = new LendApplyBo.LendRecordDataBo();
        lendRecordDataBo.setBank("assetBank");
        lendApplyBo.setLendRecordDataBo(lendRecordDataBo);
        context.setLendApplyBo(lendApplyBo);

        when(mockLendIpProxyMapper.insertSelective(any(LendIpProxy.class))).thenReturn(0);

        // Run the test
        bfLendApplyDoLendPreviousIpProxyRouteModuleUnderTest.lendIpProxyInsert(context, "zoneProxyTag",
                "remoteAddress");

        // Verify the results
        verify(mockLendIpProxyMapper).insertSelective(any(LendIpProxy.class));
    }
}
