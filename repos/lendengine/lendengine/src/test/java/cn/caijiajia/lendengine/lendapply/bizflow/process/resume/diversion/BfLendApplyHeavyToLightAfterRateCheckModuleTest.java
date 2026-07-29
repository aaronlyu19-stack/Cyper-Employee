package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.diversion;

import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.BlockSceneOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BfLendApplyHeavyToLightAfterRateCheckModuleTest {

    @Mock
    private LendEngineLogSupport mockLendEngineLogSupport;
    @Mock
    private BankGatewayProxyService mockBankGatewayProxyService;

    @InjectMocks
    private BfLendApplyHeavyToLightAfterRateCheckModule bfLendApplyHeavyToLightAfterRateCheckModuleUnderTest;

    @Test
    void testProcess() {
        // Setup
        final ProcessContext<LendApplyCommitContext> processContext = null;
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
        input.setBank("bankCode");
        input.setAssetId("assetId");
        input.setStage(0);
        input.setLendSource(LendSourceCode.H5.name());
        input.setBizTypeTag("bizTypeTag");
        input.setCycleInterval(0);
        input.setCycleType("cycleType");
        input.setFundLendMode("fundLendMode");
        context.setInput(input);
        final LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setParentBizSerial("parentBizSerial");
        final LendApplyBo.BankRoute bankRoute = new LendApplyBo.BankRoute();
        final LendApplyBo.BankRoute.RouteBankInfo bankInfo = new LendApplyBo.BankRoute.RouteBankInfo();
        bankInfo.setBank("bankCode");
        bankInfo.setAssetId("assetId");
        bankInfo.setFundLendMode("fundLendMode");
        bankInfo.setAnnualFeeRate(new BigDecimal("0.00"));
        bankRoute.setBankInfo(bankInfo);
        lendApplyBo.setBankRoute(bankRoute);
        lendApplyBo.setLendApplyNo("lendApplyNo");
        lendApplyBo.setStageOrderNo("stageOrderNo");
        lendApplyBo.setCusOrderNo("cusOrderNo");
        lendApplyBo.setStage(0);
        lendApplyBo.setLendSource(LendSourceCode.H5.name());
        lendApplyBo.setRequestParam(new HashMap<>());
        lendApplyBo.setExtField(new HashMap<>());
        lendApplyBo.setHeavyToLightHeavy(false);
        lendApplyBo.setFundLendMode("fundLendMode");
        lendApplyBo.setHeavyActualAnnualFeeRate("heavyActualAnnualFeeRate");
        context.setLendApplyBo(lendApplyBo);

        final ProcessResult expectedResult = ProcessResult.builder().processExecStatus(BizFlowStatus.INIT).message("message").isSaveProcessInfo(false).build();;

        // Configure BankGatewayProxyService.queryCreditInfo(...).
        final CreditInfoMsg creditInfoMsg = new CreditInfoMsg();
        creditInfoMsg.setUid("uid");
        creditInfoMsg.setChannel("channel");
        creditInfoMsg.setCreditStatus("creditStatus");
        creditInfoMsg.setCreditLimit(0);
        creditInfoMsg.setFundInterestRate(new BigDecimal("0.00"));
        when(mockBankGatewayProxyService.queryCreditInfo(any(CreditInfoDto.class))).thenReturn(creditInfoMsg);

        // Run the test
        final ProcessResult result = bfLendApplyHeavyToLightAfterRateCheckModuleUnderTest.process(processContext,
                context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockLendEngineLogSupport).saveForH2LRateCheck("stageOrderNo", "lightFeeRate", "heavyAnnualFeeRate");
    }

    @Test
    void testProcess_BankGatewayProxyServiceReturnsNull() {
        // Setup
        final ProcessContext<LendApplyCommitContext> processContext = null;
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
        input.setBank("bankCode");
        input.setAssetId("assetId");
        input.setStage(0);
        input.setLendSource(LendSourceCode.H5.name());
        input.setBizTypeTag("bizTypeTag");
        input.setCycleInterval(0);
        input.setCycleType("cycleType");
        input.setFundLendMode("fundLendMode");
        context.setInput(input);
        final LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setParentBizSerial("parentBizSerial");
        final LendApplyBo.BankRoute bankRoute = new LendApplyBo.BankRoute();
        final LendApplyBo.BankRoute.RouteBankInfo bankInfo = new LendApplyBo.BankRoute.RouteBankInfo();
        bankInfo.setBank("bankCode");
        bankInfo.setAssetId("assetId");
        bankInfo.setFundLendMode("fundLendMode");
        bankInfo.setAnnualFeeRate(new BigDecimal("0.00"));
        bankRoute.setBankInfo(bankInfo);
        lendApplyBo.setBankRoute(bankRoute);
        lendApplyBo.setLendApplyNo("lendApplyNo");
        lendApplyBo.setStageOrderNo("stageOrderNo");
        lendApplyBo.setCusOrderNo("cusOrderNo");
        lendApplyBo.setStage(0);
        lendApplyBo.setLendSource(LendSourceCode.H5.name());
        lendApplyBo.setRequestParam(new HashMap<>());
        lendApplyBo.setExtField(new HashMap<>());
        lendApplyBo.setHeavyToLightHeavy(false);
        lendApplyBo.setFundLendMode("fundLendMode");
        lendApplyBo.setHeavyActualAnnualFeeRate("heavyActualAnnualFeeRate");
        context.setLendApplyBo(lendApplyBo);

        final ProcessResult expectedResult = ProcessResult.builder().processExecStatus(BizFlowStatus.INIT).message("message").isSaveProcessInfo(false).build();
        when(mockBankGatewayProxyService.queryCreditInfo(any(CreditInfoDto.class))).thenReturn(null);

        // Run the test
        final ProcessResult result = bfLendApplyHeavyToLightAfterRateCheckModuleUnderTest.process(processContext,
                context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockLendEngineLogSupport).saveForH2LRateCheck("stageOrderNo", "lightFeeRate", "heavyAnnualFeeRate");
    }
}
