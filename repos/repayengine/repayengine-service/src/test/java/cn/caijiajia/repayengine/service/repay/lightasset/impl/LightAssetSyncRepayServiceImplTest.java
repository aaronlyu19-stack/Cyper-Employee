package cn.caijiajia.repayengine.service.repay.lightasset.impl;

import cn.caijiajia.bankgateway.common.req.RepayCancelReq;
import cn.caijiajia.bankgateway.common.req.VerifyCodeReq;
import cn.caijiajia.bankgateway.common.resp.RepayCancelResp;
import cn.caijiajia.bankgateway.common.resp.VerifyCodeResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.enums.ExpireResultEnum;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.VerifyResultEnum;
import cn.caijiajia.repayengine.common.req.LightAssetSyncExpireReq;
import cn.caijiajia.repayengine.common.req.LightAssetSyncVerifyReq;
import cn.caijiajia.repayengine.common.resp.LightAssetSyncExpireResp;
import cn.caijiajia.repayengine.common.resp.LightAssetSyncVerifyResp;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 轻资产同步还款服务集成测试
 *
 * @author RepayEngine
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class LightAssetSyncRepayServiceImplTest {

    @InjectMocks
    private LightAssetSyncRepayServiceImpl lightAssetSyncRepayService;

    @Mock
    private BankGateWayClient bankGateWayClient;

    @Mock
    private IRepayApplyService repayApplyService;

    @Mock
    private IDeductBillService deductBillService;

    private static final String BIZ_SERIAL = "BIZ20260312001";
    private static final String UID = "U123456";
    private static final String REPAY_APPLY_NO = "RA20260312001";
    private static final String VERIFY_CODE = "123456";

    private RepayApply processingRepayApply;
    private DeductBill deductBill;

    @Before
    public void setUp() {
        // 构建 PROCESSING 状态且 verifyRequired=true 的还款申请
        processingRepayApply = RepayApply.builder()
                .bizSerial(BIZ_SERIAL)
                .repayApplyNo(REPAY_APPLY_NO)
                .uid(UID)
                .repayStatus(RepayStatus.PROCESSING)
                .extField("{\"verifyRequired\":\"true\"}")
                .build();

        // 构建扣款单
        deductBill = DeductBill.builder()
                .repayApplyNo(REPAY_APPLY_NO)
                .assetBank(BankEnum.SELF)
                .build();
    }

    // ======================== verify 验码测试 ========================

    @Test
    public void verify_success() {
        // mock 还款申请查询
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(processingRepayApply);
        // mock 扣款单查询
        when(deductBillService.getByRepayApplyNo(REPAY_APPLY_NO)).thenReturn(Lists.newArrayList(deductBill));
        // mock BG验码成功
        VerifyCodeResp verifyCodeResp = new VerifyCodeResp();
        verifyCodeResp.setVerifyResult("SUCCESS");
        when(bankGateWayClient.verifySmsCode(any(VerifyCodeReq.class))).thenReturn(verifyCodeResp);

        LightAssetSyncVerifyReq req = LightAssetSyncVerifyReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .verifyCode(VERIFY_CODE)
                .build();

        LightAssetSyncVerifyResp resp = lightAssetSyncRepayService.verify(req);

        Assert.assertNotNull(resp);
        Assert.assertEquals(REPAY_APPLY_NO, resp.getRepayApplyNo());
        Assert.assertEquals(VerifyResultEnum.SUCCESS, resp.getVerifyResult());
        Assert.assertEquals("验码成功", resp.getDesc());

        // 验证 extInfo 中设置了 verifyCompleted 标记
        verify(repayApplyService).addExtInfoKV(REPAY_APPLY_NO, Constant.EXT_VERIFY_COMPLETED, Boolean.TRUE.toString());
    }

    @Test
    public void verify_bgReturnFail() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(processingRepayApply);
        when(deductBillService.getByRepayApplyNo(REPAY_APPLY_NO)).thenReturn(Lists.newArrayList(deductBill));

        VerifyCodeResp verifyCodeResp = new VerifyCodeResp();
        verifyCodeResp.setVerifyResult("FAIL");
        verifyCodeResp.setFailReason("验证码错误");
        when(bankGateWayClient.verifySmsCode(any(VerifyCodeReq.class))).thenReturn(verifyCodeResp);

        LightAssetSyncVerifyReq req = LightAssetSyncVerifyReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .verifyCode(VERIFY_CODE)
                .build();

        LightAssetSyncVerifyResp resp = lightAssetSyncRepayService.verify(req);

        Assert.assertNotNull(resp);
        Assert.assertEquals(REPAY_APPLY_NO, resp.getRepayApplyNo());
        Assert.assertEquals(VerifyResultEnum.FAIL, resp.getVerifyResult());
        Assert.assertEquals("验证码错误", resp.getDesc());

        // 验码失败不应该设置 verifyCompleted 标记
        verify(repayApplyService, never()).addExtInfoKV(any(), eq(Constant.EXT_VERIFY_COMPLETED), any());
    }

    @Test
    public void verify_bgReturnNull() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(processingRepayApply);
        when(deductBillService.getByRepayApplyNo(REPAY_APPLY_NO)).thenReturn(Lists.newArrayList(deductBill));
        when(bankGateWayClient.verifySmsCode(any(VerifyCodeReq.class))).thenReturn(null);

        LightAssetSyncVerifyReq req = LightAssetSyncVerifyReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .verifyCode(VERIFY_CODE)
                .build();

        LightAssetSyncVerifyResp resp = lightAssetSyncRepayService.verify(req);

        Assert.assertNotNull(resp);
        Assert.assertEquals(VerifyResultEnum.FAIL, resp.getVerifyResult());
        Assert.assertEquals("验码失败", resp.getDesc());

        verify(repayApplyService, never()).addExtInfoKV(any(), eq(Constant.EXT_VERIFY_COMPLETED), any());
    }

    @Test
    public void verify_requestParamsPassedCorrectly() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(processingRepayApply);
        when(deductBillService.getByRepayApplyNo(REPAY_APPLY_NO)).thenReturn(Lists.newArrayList(deductBill));

        VerifyCodeResp verifyCodeResp = new VerifyCodeResp();
        verifyCodeResp.setVerifyResult("SUCCESS");
        ArgumentCaptor<VerifyCodeReq> captor = ArgumentCaptor.forClass(VerifyCodeReq.class);
        when(bankGateWayClient.verifySmsCode(captor.capture())).thenReturn(verifyCodeResp);

        LightAssetSyncVerifyReq req = LightAssetSyncVerifyReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .verifyCode(VERIFY_CODE)
                .build();

        lightAssetSyncRepayService.verify(req);

        // 验证传递给BG的参数正确
        VerifyCodeReq captured = captor.getValue();
        Assert.assertEquals(BIZ_SERIAL, captured.getBizSerial());
        Assert.assertEquals(UID, captured.getUid());
        Assert.assertEquals(VERIFY_CODE, captured.getVCode());
        Assert.assertEquals(BankEnum.SELF.name(), captured.getBank());
    }

    // ======================== expire 失效测试 ========================

    @Test
    public void expire_success() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(processingRepayApply);
        when(deductBillService.getByRepayApplyNo(REPAY_APPLY_NO)).thenReturn(Lists.newArrayList(deductBill));

        RepayCancelResp repayCancelResp = new RepayCancelResp();
        repayCancelResp.setCancelResult("SUCCESS");
        when(bankGateWayClient.cancelRepay(any(RepayCancelReq.class))).thenReturn(repayCancelResp);

        LightAssetSyncExpireReq req = LightAssetSyncExpireReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .expireReason("用户取消")
                .build();

        LightAssetSyncExpireResp resp = lightAssetSyncRepayService.expire(req);

        Assert.assertNotNull(resp);
        Assert.assertEquals(REPAY_APPLY_NO, resp.getRepayApplyNo());
        Assert.assertEquals(ExpireResultEnum.SUCCESS, resp.getExpireResult());
        Assert.assertEquals("取消成功", resp.getDesc());
    }

    @Test
    public void expire_bgReturnFail() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(processingRepayApply);
        when(deductBillService.getByRepayApplyNo(REPAY_APPLY_NO)).thenReturn(Lists.newArrayList(deductBill));

        RepayCancelResp repayCancelResp = new RepayCancelResp();
        repayCancelResp.setCancelResult("FAIL");
        when(bankGateWayClient.cancelRepay(any(RepayCancelReq.class))).thenReturn(repayCancelResp);

        LightAssetSyncExpireReq req = LightAssetSyncExpireReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .build();

        LightAssetSyncExpireResp resp = lightAssetSyncRepayService.expire(req);

        Assert.assertNotNull(resp);
        Assert.assertEquals(ExpireResultEnum.FAIL, resp.getExpireResult());
        Assert.assertEquals("取消失败", resp.getDesc());
    }

    @Test
    public void expire_bgReturnNull() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(processingRepayApply);
        when(deductBillService.getByRepayApplyNo(REPAY_APPLY_NO)).thenReturn(Lists.newArrayList(deductBill));
        when(bankGateWayClient.cancelRepay(any(RepayCancelReq.class))).thenReturn(null);

        LightAssetSyncExpireReq req = LightAssetSyncExpireReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .build();

        LightAssetSyncExpireResp resp = lightAssetSyncRepayService.expire(req);

        Assert.assertNotNull(resp);
        Assert.assertEquals(ExpireResultEnum.FAIL, resp.getExpireResult());
        Assert.assertEquals("取消失败", resp.getDesc());
    }

    @Test
    public void expire_requestParamsPassedCorrectly() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(processingRepayApply);
        when(deductBillService.getByRepayApplyNo(REPAY_APPLY_NO)).thenReturn(Lists.newArrayList(deductBill));

        RepayCancelResp repayCancelResp = new RepayCancelResp();
        repayCancelResp.setCancelResult("SUCCESS");
        ArgumentCaptor<RepayCancelReq> captor = ArgumentCaptor.forClass(RepayCancelReq.class);
        when(bankGateWayClient.cancelRepay(captor.capture())).thenReturn(repayCancelResp);

        LightAssetSyncExpireReq req = LightAssetSyncExpireReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .build();

        lightAssetSyncRepayService.expire(req);

        // 验证传递给BG的参数正确
        RepayCancelReq captured = captor.getValue();
        Assert.assertEquals(BankEnum.SELF.name(), captured.getBank());
        Assert.assertEquals(UID, captured.getUid());
        Assert.assertEquals(BIZ_SERIAL, captured.getBizSerial());
    }

    // ======================== 前置校验测试 ========================

    @Test(expected = CjjClientException.class)
    public void verify_repayApplyNotFound_throwsException() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(null);

        LightAssetSyncVerifyReq req = LightAssetSyncVerifyReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .verifyCode(VERIFY_CODE)
                .build();

        lightAssetSyncRepayService.verify(req);
    }

    @Test(expected = CjjClientException.class)
    public void verify_repayStatusNotProcessing_throwsException() {
        RepayApply successRepayApply = RepayApply.builder()
                .bizSerial(BIZ_SERIAL)
                .repayApplyNo(REPAY_APPLY_NO)
                .repayStatus(RepayStatus.SUCCESS)
                .extField("{\"verifyRequired\":\"true\"}")
                .build();
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(successRepayApply);

        LightAssetSyncVerifyReq req = LightAssetSyncVerifyReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .verifyCode(VERIFY_CODE)
                .build();

        lightAssetSyncRepayService.verify(req);
    }

    @Test(expected = CjjClientException.class)
    public void verify_verifyRequiredFalse_throwsException() {
        RepayApply noVerifyApply = RepayApply.builder()
                .bizSerial(BIZ_SERIAL)
                .repayApplyNo(REPAY_APPLY_NO)
                .repayStatus(RepayStatus.PROCESSING)
                .extField("{\"verifyRequired\":\"false\"}")
                .build();
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(noVerifyApply);

        LightAssetSyncVerifyReq req = LightAssetSyncVerifyReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .verifyCode(VERIFY_CODE)
                .build();

        lightAssetSyncRepayService.verify(req);
    }

    @Test(expected = CjjClientException.class)
    public void verify_extFieldEmpty_throwsException() {
        RepayApply noExtFieldApply = RepayApply.builder()
                .bizSerial(BIZ_SERIAL)
                .repayApplyNo(REPAY_APPLY_NO)
                .repayStatus(RepayStatus.PROCESSING)
                .extField("")
                .build();
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(noExtFieldApply);

        LightAssetSyncVerifyReq req = LightAssetSyncVerifyReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .verifyCode(VERIFY_CODE)
                .build();

        lightAssetSyncRepayService.verify(req);
    }

    @Test(expected = CjjClientException.class)
    public void verify_extFieldNull_throwsException() {
        RepayApply nullExtFieldApply = RepayApply.builder()
                .bizSerial(BIZ_SERIAL)
                .repayApplyNo(REPAY_APPLY_NO)
                .repayStatus(RepayStatus.PROCESSING)
                .extField(null)
                .build();
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(nullExtFieldApply);

        LightAssetSyncVerifyReq req = LightAssetSyncVerifyReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .verifyCode(VERIFY_CODE)
                .build();

        lightAssetSyncRepayService.verify(req);
    }

    @Test(expected = CjjClientException.class)
    public void expire_repayApplyNotFound_throwsException() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(null);

        LightAssetSyncExpireReq req = LightAssetSyncExpireReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .build();

        lightAssetSyncRepayService.expire(req);
    }

    @Test(expected = CjjClientException.class)
    public void expire_repayStatusNotProcessing_throwsException() {
        RepayApply failureRepayApply = RepayApply.builder()
                .bizSerial(BIZ_SERIAL)
                .repayApplyNo(REPAY_APPLY_NO)
                .repayStatus(RepayStatus.FAILURE)
                .extField("{\"verifyRequired\":\"true\"}")
                .build();
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(failureRepayApply);

        LightAssetSyncExpireReq req = LightAssetSyncExpireReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .build();

        lightAssetSyncRepayService.expire(req);
    }

    @Test(expected = CjjClientException.class)
    public void verify_deductBillNotFound_throwsException() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(processingRepayApply);
        when(deductBillService.getByRepayApplyNo(REPAY_APPLY_NO)).thenReturn(Collections.emptyList());

        LightAssetSyncVerifyReq req = LightAssetSyncVerifyReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .verifyCode(VERIFY_CODE)
                .build();

        lightAssetSyncRepayService.verify(req);
    }

    @Test(expected = CjjClientException.class)
    public void expire_deductBillNotFound_throwsException() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(processingRepayApply);
        when(deductBillService.getByRepayApplyNo(REPAY_APPLY_NO)).thenReturn(Collections.emptyList());

        LightAssetSyncExpireReq req = LightAssetSyncExpireReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid(UID)
                .build();

        lightAssetSyncRepayService.expire(req);
    }

    @Test(expected = CjjClientException.class)
    public void verify_uidMismatch_throwsException() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(processingRepayApply);

        LightAssetSyncVerifyReq req = LightAssetSyncVerifyReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid("OTHER_UID")
                .verifyCode(VERIFY_CODE)
                .build();

        lightAssetSyncRepayService.verify(req);
    }

    @Test(expected = CjjClientException.class)
    public void expire_uidMismatch_throwsException() {
        when(repayApplyService.getByBizSerial(BIZ_SERIAL, false)).thenReturn(processingRepayApply);

        LightAssetSyncExpireReq req = LightAssetSyncExpireReq.builder()
                .bizSerial(BIZ_SERIAL)
                .uid("OTHER_UID")
                .build();

        lightAssetSyncRepayService.expire(req);
    }
}