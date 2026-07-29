package cn.caijiajia.lendengine.lendapply.bizflow.process.commit;

import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.coupon.common.form.CouponForm;
import cn.caijiajia.lendengine.client.delegator.CouponRpc;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.BlockSceneOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.safetyrpc.client.CreditAccountClient;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class BfLendApplyLendResourceTryModuleTest {

    @Mock
    private CreditAccountClient mockCreditAccountClient;
    @Mock
    private CouponRpc mockCouponRpc;
    @Mock
    private BusinessTypeBindUtil mockBusinessTypeBindUtil;

    @InjectMocks
    private BfLendApplyLendResourceTryModule bfLendApplyLendResourceTryModuleUnderTest;

    @Test
    public void testProcess() {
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
        input.setBank("bank");
        context.setInput(input);
        final LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setParentBizSerial("parentBizSerial");
        lendApplyBo.setStageOrderNo("orderId");
        lendApplyBo.setLendSource(LendSourceCode.H5.name());
        context.setLendApplyBo(lendApplyBo);

        // Configure CouponRpc.internalRedeemCoupon(...).
        final CouponVo couponVo = new CouponVo();
        couponVo.setCouponId("couponId");
        couponVo.setReqId("reqId");
        couponVo.setCampaignCode("campaignCode");
        couponVo.setTemplateCode("templateCode");
        couponVo.setType("type");
        couponVo.setApplyToApp("applyToApp");
        couponVo.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        couponVo.setEffectiveFrom(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        couponVo.setEffectiveTo(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        couponVo.setStatus(CouponStatus.NEW);
        couponVo.setStatusChangeReason("statusChangeReason");
        couponVo.setUsedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        couponVo.setOrderId("orderId");
        couponVo.setTemplateName("templateName");
        couponVo.setDesp("desp");
        when(mockCouponRpc.internalRedeemCoupon(new CouponForm())).thenReturn(couponVo);

        // Run the test
        final ProcessResult result = bfLendApplyLendResourceTryModuleUnderTest.process(processContext, context);

        // Verify the results
        verify(mockCreditAccountClient).accountLimitTry(any(LendApplyBo.class), eq(new LendApplyCommitInput()),
                eq(LoanServiceMapLeSceneEnum.DEFAULT_SCENE), null);
        verify(mockCouponRpc).internalRedeemCoupon(new CouponForm());
    }

    @Test
    public void testRedeemCoupon() {
        // Setup
        final LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setParentBizSerial("parentBizSerial");
        final LendApplyBo.LendRecordDataBo lendRecordDataBo = new LendApplyBo.LendRecordDataBo();
        lendRecordDataBo.setBizSerial("bizSerial");
        lendRecordDataBo.setBank("bank");
        lendRecordDataBo.setAssetId("assetId");
        lendRecordDataBo.setUserAccType(UserAccTypeCode.HEAVY_ASSET);
        lendRecordDataBo.setLendCardId("lendCardId");
        lendRecordDataBo.setRepayCardId("repayCardId");
        lendRecordDataBo.setReselectBank(false);
        lendRecordDataBo.setAnnualFeeRate("annualFeeRate");
        lendRecordDataBo.setActualAnnualFeeRate("actualAnnualFeeRate");
        final LendApplyBo.LendRecordDataBo.DockingResult dockingResult = new LendApplyBo.LendRecordDataBo.DockingResult();
        dockingResult.setNeedCmbcMerchPay(false);
        lendRecordDataBo.setDockingResult(dockingResult);
        lendApplyBo.setLendRecordDataBo(lendRecordDataBo);
        lendApplyBo.setStageOrderNo("orderId");
        lendApplyBo.setLendSource(LendSourceCode.H5.name());

        final LendApplyCommitInput input = new LendApplyCommitInput();
        input.setUid("uid");
        input.setBizSerial("bizSerial");
        input.setBizType(BizTypeCode.BALANCE_TRANSFER);
        input.setBfLendApplyFlowEntranceEnum(BfLendApplyFlowEntranceEnum.ASSET_ACCESS);
        input.setProductCd("productCd");
        input.setBank("bank");
        input.setAssetId("assetId");
        input.setLendAmount(0);
        input.setStage(0);
        input.setLendCardId("lendCardId");
        input.setRepayCardId("repayCardId");
        input.setLendPurpose("lendPurpose");
        input.setAnnualFeeRate("annualFeeRate");
        input.setCouponId("couponId");
        input.setLendSource(LendSourceCode.H5.name());

        // Configure CouponRpc.internalRedeemCoupon(...).
        final CouponVo couponVo = new CouponVo();
        couponVo.setCouponId("couponId");
        couponVo.setReqId("reqId");
        couponVo.setCampaignCode("campaignCode");
        couponVo.setTemplateCode("templateCode");
        couponVo.setType("type");
        couponVo.setApplyToApp("applyToApp");
        couponVo.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        couponVo.setEffectiveFrom(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        couponVo.setEffectiveTo(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        couponVo.setStatus(CouponStatus.NEW);
        couponVo.setStatusChangeReason("statusChangeReason");
        couponVo.setUsedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        couponVo.setOrderId("orderId");
        couponVo.setTemplateName("templateName");
        couponVo.setDesp("desp");
        when(mockCouponRpc.internalRedeemCoupon(new CouponForm())).thenReturn(couponVo);

        // Run the test
        bfLendApplyLendResourceTryModuleUnderTest.redeemCoupon(lendApplyBo, input);

        // Verify the results
        verify(mockCouponRpc).internalRedeemCoupon(new CouponForm());
    }
}
