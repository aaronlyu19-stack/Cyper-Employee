package cn.caijiajia.channelcoreapi.integration.applycenter.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.SystemOrg;
import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import cn.caijiajia.channelcoreapi.convertor.ZhxLendApplyMapping;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.credit.*;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.tradengine.apply.common.constant.ApplyBizSceneEnum;
import cn.caijiajia.tradengine.apply.common.constant.AuditResultEnum;
import cn.caijiajia.tradengine.apply.common.req.ApplyReq;
import cn.caijiajia.tradengine.apply.common.req.AuditSyncReq;
import cn.caijiajia.tradengine.apply.common.req.CustomerSupplementReq;
import cn.caijiajia.tradengine.apply.common.resp.AccountSyncResp;
import cn.caijiajia.tradengine.apply.common.resp.ApplyResp;
import cn.caijiajia.tradengine.apply.common.resp.ApplyResultResp;
import cn.caijiajia.tradengine.apply.feignclient.TradengineApplyFeignClient;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * ZhxApplyCenterDelegator单元测试
 *
 * @author wangtaotao
 * @date 2025/12/9
 */
@RunWith(MockitoJUnitRunner.class)
public class ZhxApplyCenterDelegatorTest {

    private static final String TEST_CHANNEL = "ZHX";
    private static final String TEST_UID = "1234567890";
    private static final String TEST_LAW_ID = "LAW123456";
    private static final String TEST_APPLY_SERIAL = "REQ202512090001";
    @InjectMocks
    private ZhxApplyCenterDelegator zhxApplyCenterDelegator;
    @Mock
    private TradengineApplyFeignClient tradengineApplyFeignClient;

    @Before
    public void setUp() {
        // MockitoJUnitRunner will initialize mocks
    }

    /**
     * 测试channelApply方法 - 正常场景
     */
    @Test
    public void testChannelApply_Success() {
        // 准备测试数据
        CreditApplyBO creditApplyBO = createCreditApplyBO();

        ApplyResp applyResp = new ApplyResp();
        applyResp.setLawId(TEST_LAW_ID);
        applyResp.setUid(TEST_UID);

        // Mock feign client
        when(tradengineApplyFeignClient.chanelApply(any(ApplyReq.class))).thenReturn(applyResp);

        // 执行测试
        CreditApplySubmitBO result = zhxApplyCenterDelegator.channelApply(creditApplyBO);

        // 验证结果
        assertNotNull(result);
        assertEquals(TEST_LAW_ID, result.getLawId());
        assertEquals(TEST_UID, result.getUid());

        // 验证调用参数
        ArgumentCaptor<ApplyReq> captor = ArgumentCaptor.forClass(ApplyReq.class);
        verify(tradengineApplyFeignClient, times(1)).chanelApply(captor.capture());

        ApplyReq capturedReq = captor.getValue();
        assertNotNull(capturedReq);
        assertEquals(ApplyBizSceneEnum.APPLY.name(), capturedReq.getApplyScene());
        assertEquals(TEST_CHANNEL + "_" + ApplyBizSceneEnum.APPLY.name(), capturedReq.getApplyTemplate());
    }

    /**
     * 测试channelApply方法 - feign调用异常
     */
    @Test(expected = ApiBizException.class)
    public void testChannelApply_FeignException() {
        // 准备测试数据
        CreditApplyBO creditApplyBO = createCreditApplyBO();

        // Mock feign client抛出异常
        when(tradengineApplyFeignClient.chanelApply(any(ApplyReq.class)))
                .thenThrow(new RuntimeException("Feign call failed"));

        // 执行测试 - 应该抛出ApiBizException
        zhxApplyCenterDelegator.channelApply(creditApplyBO);
    }

    /**
     * 测试supplementInfoV1方法 - 空实现
     */
    @Test
    public void testSupplementInfoV1() {
        // 准备测试数据
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setUid(TEST_UID);
        lendSubmitBO.setChannel(TEST_CHANNEL);

        // 执行测试 - 空实现，不应该抛异常
        zhxApplyCenterDelegator.supplementInfoV1(lendSubmitBO);

        // 验证没有调用feign client
        verifyNoInteractions(tradengineApplyFeignClient);
    }

    /**
     * 测试supplementInfoV1方法 - null参数
     */
    @Test
    public void testSupplementInfoV1_Null() {
        // 执行测试 - null参数，不应该抛异常
        zhxApplyCenterDelegator.supplementInfoV1(null);

        // 验证没有调用feign client
        verifyNoInteractions(tradengineApplyFeignClient);
    }

    /**
     * 测试sceneSupplyment方法(LendSubmitBO) - 正常场景
     */
    @Test
    public void testSceneSupplyment_LendSubmitBO_Success() {
        // 准备测试数据
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setUid(TEST_UID);
        lendSubmitBO.setChannel(TEST_CHANNEL);
        lendSubmitBO.setChannelLendSerial("LEND123");

        // Mock feign client
        doNothing().when(tradengineApplyFeignClient).customerSupplement(any(CustomerSupplementReq.class));

        // 执行测试
        zhxApplyCenterDelegator.sceneSupplyment(lendSubmitBO);

        // 验证调用
        verify(tradengineApplyFeignClient, times(1)).customerSupplement(any(CustomerSupplementReq.class));
    }

    /**
     * 测试sceneSupplyment方法(LendSubmitBO) - feign调用异常
     */
    @Test(expected = ApiBizException.class)
    public void testSceneSupplyment_LendSubmitBO_FeignException() {
        // 准备测试数据
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setUid(TEST_UID);
        lendSubmitBO.setChannel(TEST_CHANNEL);

        // Mock feign client抛出异常
        doThrow(new RuntimeException("Feign call failed"))
                .when(tradengineApplyFeignClient).customerSupplement(any(CustomerSupplementReq.class));

        // 执行测试 - 应该抛出ApiBizException
        zhxApplyCenterDelegator.sceneSupplyment(lendSubmitBO);
    }

    /**
     * 测试sceneSupplyment方法(CreditSupplementInfoBo) - 正常场景
     */
    @Test
    public void testSceneSupplyment_CreditSupplementInfoBo_Success() {
        // 准备测试数据
        CreditSupplementInfoBo supplementInfoBo = new CreditSupplementInfoBo();
        supplementInfoBo.setUid(TEST_UID);
        supplementInfoBo.setChannel(TEST_CHANNEL);
        supplementInfoBo.setBizSerial(TEST_LAW_ID);

        // Mock feign client
        doNothing().when(tradengineApplyFeignClient).customerSupplement(any(CustomerSupplementReq.class));

        // 执行测试
        zhxApplyCenterDelegator.sceneSupplyment(supplementInfoBo);

        // 验证调用
        verify(tradengineApplyFeignClient, times(1)).customerSupplement(any(CustomerSupplementReq.class));
    }

    /**
     * 测试sceneSupplyment方法(CreditSupplementInfoBo) - feign调用异常
     */
    @Test(expected = ApiBizException.class)
    public void testSceneSupplyment_CreditSupplementInfoBo_FeignException() {
        // 准备测试数据
        CreditSupplementInfoBo supplementInfoBo = new CreditSupplementInfoBo();
        supplementInfoBo.setUid(TEST_UID);
        supplementInfoBo.setChannel(TEST_CHANNEL);

        // Mock feign client抛出异常
        doThrow(new RuntimeException("Feign call failed"))
                .when(tradengineApplyFeignClient).customerSupplement(any(CustomerSupplementReq.class));

        // 执行测试 - 应该抛出ApiBizException
        zhxApplyCenterDelegator.sceneSupplyment(supplementInfoBo);
    }

    /**
     * 测试supplementInformation方法 - 正常场景
     */
    @Test
    public void testSupplementInformation_Success() {
        // 准备测试数据
        CreditApplyBO creditApplyBO = createCreditApplyBO();
        ImageDataBO imageDataBO = new ImageDataBO();
        String supplier = "SUPPLIER_A";

        // Mock feign client
        doNothing().when(tradengineApplyFeignClient).customerSupplement(any(CustomerSupplementReq.class));

        // 执行测试
        zhxApplyCenterDelegator.supplementInformation(creditApplyBO, imageDataBO, supplier);

        // 验证调用
        verify(tradengineApplyFeignClient, times(1)).customerSupplement(any(CustomerSupplementReq.class));
    }

    /**
     * 测试supplementInformation方法 - feign调用异常
     */
    @Test(expected = ApiBizException.class)
    public void testSupplementInformation_FeignException() {
        // 准备测试数据
        CreditApplyBO creditApplyBO = createCreditApplyBO();
        ImageDataBO imageDataBO = new ImageDataBO();
        String supplier = "SUPPLIER_A";

        // Mock feign client抛出异常
        doThrow(new RuntimeException("Feign call failed"))
                .when(tradengineApplyFeignClient).customerSupplement(any(CustomerSupplementReq.class));

        // 执行测试 - 应该抛出ApiBizException
        zhxApplyCenterDelegator.supplementInformation(creditApplyBO, imageDataBO, supplier);
    }

    /**
     * 测试getApplySubmitRecord方法 - 审核通过场景
     */
    @Test
    public void testGetApplySubmitRecord_Approved() {
        // 准备测试数据
        ApplyResultResp applyResultResp = new ApplyResultResp();
        applyResultResp.setUid(TEST_UID);
        applyResultResp.setLawId(TEST_LAW_ID);
        applyResultResp.setStatus(AuditResultEnum.ACCEPTED);
        applyResultResp.setErrorCode("0000");
        applyResultResp.setReturnMessage("审核通过");

        // Mock feign client
        when(tradengineApplyFeignClient.getApplyResult(eq(TEST_UID), eq(TEST_LAW_ID)))
                .thenReturn(applyResultResp);

        // 执行测试
        CreditApplyAuditBO result = zhxApplyCenterDelegator.getApplySubmitRecord(TEST_UID, TEST_LAW_ID);

        // 验证结果
        assertNotNull(result);
        assertEquals(TEST_UID, result.getUid());
        assertEquals(TEST_LAW_ID, result.getLawId());
        assertEquals(CreditAuditStatus.ACCEPTED, result.getResult());
        assertEquals("0000", result.getErrorCode());
        assertEquals("审核通过", result.getReason());

        // 验证调用
        verify(tradengineApplyFeignClient, times(1)).getApplyResult(TEST_UID, TEST_LAW_ID);
    }

    /**
     * 测试getApplySubmitRecord方法 - 审核拒绝场景
     */
    @Test
    public void testGetApplySubmitRecord_Denied() {
        // 准备测试数据
        ApplyResultResp applyResultResp = new ApplyResultResp();
        applyResultResp.setUid(TEST_UID);
        applyResultResp.setLawId(TEST_LAW_ID);
        applyResultResp.setStatus(AuditResultEnum.DENIED);
        applyResultResp.setErrorCode("1001");
        applyResultResp.setReturnMessage("审核拒绝");

        // Mock feign client
        when(tradengineApplyFeignClient.getApplyResult(eq(TEST_UID), eq(TEST_LAW_ID)))
                .thenReturn(applyResultResp);

        // 执行测试
        CreditApplyAuditBO result = zhxApplyCenterDelegator.getApplySubmitRecord(TEST_UID, TEST_LAW_ID);

        // 验证结果
        assertNotNull(result);
        assertEquals(TEST_UID, result.getUid());
        assertEquals(TEST_LAW_ID, result.getLawId());
        assertEquals(CreditAuditStatus.DENIED, result.getResult());
        assertEquals("1001", result.getErrorCode());
        assertEquals("审核拒绝", result.getReason());
    }

    /**
     * 测试getApplySubmitRecord方法 - 审核中场景
     */
    @Test
    public void testGetApplySubmitRecord_Auditing() {
        // 准备测试数据
        ApplyResultResp applyResultResp = new ApplyResultResp();
        applyResultResp.setUid(TEST_UID);
        applyResultResp.setLawId(TEST_LAW_ID);
        applyResultResp.setStatus(AuditResultEnum.AUDITING);
        applyResultResp.setReturnMessage("审核中");

        // Mock feign client
        when(tradengineApplyFeignClient.getApplyResult(eq(TEST_UID), eq(TEST_LAW_ID)))
                .thenReturn(applyResultResp);

        // 执行测试
        CreditApplyAuditBO result = zhxApplyCenterDelegator.getApplySubmitRecord(TEST_UID, TEST_LAW_ID);

        // 验证结果 - 非最终状态应该转换为AUDITING
        assertNotNull(result);
        assertEquals(TEST_UID, result.getUid());
        assertEquals(TEST_LAW_ID, result.getLawId());
        assertEquals(CreditAuditStatus.AUDITING, result.getResult());
    }

    /**
     * 测试getApplySubmitRecord方法 - status为null场景
     */
    @Test
    public void testGetApplySubmitRecord_StatusNull() {
        // 准备测试数据
        ApplyResultResp applyResultResp = new ApplyResultResp();
        applyResultResp.setUid(TEST_UID);
        applyResultResp.setLawId(TEST_LAW_ID);
        applyResultResp.setStatus(null); // status为null
        applyResultResp.setReturnMessage("状态未知");

        // Mock feign client
        when(tradengineApplyFeignClient.getApplyResult(eq(TEST_UID), eq(TEST_LAW_ID)))
                .thenReturn(applyResultResp);

        // 执行测试
        CreditApplyAuditBO result = zhxApplyCenterDelegator.getApplySubmitRecord(TEST_UID, TEST_LAW_ID);

        // 验证结果 - status为null时应该设置为AUDITING
        assertNotNull(result);
        assertEquals(TEST_UID, result.getUid());
        assertEquals(TEST_LAW_ID, result.getLawId());
        assertEquals(CreditAuditStatus.AUDITING, result.getResult());
    }

    /**
     * 测试getApplySubmitRecord方法 - NOT_FUND场景转换为DENIED
     */
    @Test
    public void testGetApplySubmitRecord_NotFund() {
        // 准备测试数据
        ApplyResultResp applyResultResp = new ApplyResultResp();
        applyResultResp.setUid(TEST_UID);
        applyResultResp.setLawId(TEST_LAW_ID);
        applyResultResp.setStatus(AuditResultEnum.NOT_FUND);
        applyResultResp.setReturnMessage("未找到记录");

        // Mock feign client
        when(tradengineApplyFeignClient.getApplyResult(eq(TEST_UID), eq(TEST_LAW_ID)))
                .thenReturn(applyResultResp);

        // 执行测试
        CreditApplyAuditBO result = zhxApplyCenterDelegator.getApplySubmitRecord(TEST_UID, TEST_LAW_ID);

        // 验证结果 - NOT_FUND应该转换为DENIED
        assertNotNull(result);
        assertEquals(TEST_UID, result.getUid());
        assertEquals(TEST_LAW_ID, result.getLawId());
        assertEquals(CreditAuditStatus.DENIED, result.getResult());
    }

    /**
     * 测试getApplySubmitRecord方法 - feign调用异常
     */
    @Test(expected = ApiBizException.class)
    public void testGetApplySubmitRecord_FeignException() {
        // Mock feign client抛出异常
        when(tradengineApplyFeignClient.getApplyResult(eq(TEST_UID), eq(TEST_LAW_ID)))
                .thenThrow(new RuntimeException("Feign call failed"));

        // 执行测试 - 应该抛出ApiBizException
        zhxApplyCenterDelegator.getApplySubmitRecord(TEST_UID, TEST_LAW_ID);
    }

    /**
     * 测试syncAuditResult方法 - 正常场景
     */
    @Test
    public void testSyncAuditResult_Success() {
        // 准备测试数据
        CreditApplyAuditBO creditApplyAuditBO = new CreditApplyAuditBO();
        creditApplyAuditBO.setUid(TEST_UID);
        creditApplyAuditBO.setLawId(TEST_LAW_ID);
        creditApplyAuditBO.setResult(CreditAuditStatus.AUDITING);

        AccountSyncResp accountSyncResp = new AccountSyncResp();
        accountSyncResp.setSyncSuccess(true);

        // Mock feign client
        when(tradengineApplyFeignClient.syncAuditResult(any(AuditSyncReq.class)))
                .thenReturn(accountSyncResp);

        // 执行测试
        CreditApplyAuditBO result = zhxApplyCenterDelegator.syncAuditResult(creditApplyAuditBO);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.getSyncSuccess());
        assertEquals("同步成功", result.getReason());

        // 验证调用
        verify(tradengineApplyFeignClient, times(1)).syncAuditResult(any(AuditSyncReq.class));
    }

    /**
     * 测试syncAuditResult方法 - 同步失败场景
     */
    @Test
    public void testSyncAuditResult_Failed() {
        // 准备测试数据
        CreditApplyAuditBO creditApplyAuditBO = new CreditApplyAuditBO();
        creditApplyAuditBO.setUid(TEST_UID);
        creditApplyAuditBO.setLawId(TEST_LAW_ID);
        creditApplyAuditBO.setResult(CreditAuditStatus.DENIED);

        AccountSyncResp accountSyncResp = new AccountSyncResp();
        accountSyncResp.setSyncSuccess(false);

        // Mock feign client
        when(tradengineApplyFeignClient.syncAuditResult(any(AuditSyncReq.class)))
                .thenReturn(accountSyncResp);

        // 执行测试
        CreditApplyAuditBO result = zhxApplyCenterDelegator.syncAuditResult(creditApplyAuditBO);

        // 验证结果
        assertNotNull(result);
        assertFalse(result.getSyncSuccess());
        assertEquals("同步失败", result.getReason());
    }

    /**
     * 测试syncAuditResult方法 - feign调用异常
     */
    @Test(expected = ApiBizException.class)
    public void testSyncAuditResult_FeignException() {
        // 准备测试数据
        CreditApplyAuditBO creditApplyAuditBO = new CreditApplyAuditBO();
        creditApplyAuditBO.setUid(TEST_UID);
        creditApplyAuditBO.setLawId(TEST_LAW_ID);

        // Mock feign client抛出异常
        when(tradengineApplyFeignClient.syncAuditResult(any(AuditSyncReq.class)))
                .thenThrow(new RuntimeException("Feign call failed"));

        // 执行测试 - 应该抛出ApiBizException
        zhxApplyCenterDelegator.syncAuditResult(creditApplyAuditBO);
    }

    /**
     * 测试callError方法
     */
    @Test
    public void testCallError() {
        // 通过反射调用protected方法
        String errorMsg = zhxApplyCenterDelegator.callError();

        // 验证结果
        assertNotNull(errorMsg);
        assertEquals(CallError.CALL_APPLY_CENTER_ERROR.getMsg(), errorMsg);
    }

    /**
     * 测试org方法 - 继承自BaseZhxDelegator
     */
    @Test
    public void testOrg() {
        // 执行测试
        SystemOrg org = zhxApplyCenterDelegator.org();

        // 验证结果
        assertNotNull(org);
        assertEquals(SystemOrg.ZHX, org);
    }

    /**
     * 测试多次调用channelApply方法
     */
    @Test
    public void testChannelApply_MultipleCalls() {
        // 准备测试数据
        CreditApplyBO creditApplyBO = createCreditApplyBO();

        ApplyResp applyResp = new ApplyResp();
        applyResp.setLawId(TEST_LAW_ID);
        applyResp.setUid(TEST_UID);

        // Mock feign client
        when(tradengineApplyFeignClient.chanelApply(any(ApplyReq.class))).thenReturn(applyResp);

        // 执行测试 - 多次调用
        CreditApplySubmitBO result1 = zhxApplyCenterDelegator.channelApply(creditApplyBO);
        CreditApplySubmitBO result2 = zhxApplyCenterDelegator.channelApply(creditApplyBO);
        CreditApplySubmitBO result3 = zhxApplyCenterDelegator.channelApply(creditApplyBO);

        // 验证结果
        assertNotNull(result1);
        assertNotNull(result2);
        assertNotNull(result3);

        // 验证调用了3次
        verify(tradengineApplyFeignClient, times(3)).chanelApply(any(ApplyReq.class));
    }

    /**
     * 测试getApplySubmitRecord方法 - 不同的审核状态
     */
    @Test
    public void testGetApplySubmitRecord_DifferentStatuses() {
        String[] uids = {TEST_UID + "1", TEST_UID + "2", TEST_UID + "3"};
        AuditResultEnum[] statuses = {AuditResultEnum.ACCEPTED, AuditResultEnum.DENIED, AuditResultEnum.AUDITING};
        CreditAuditStatus[] expectedResults = {CreditAuditStatus.ACCEPTED, CreditAuditStatus.DENIED, CreditAuditStatus.AUDITING};

        for (int i = 0; i < uids.length; i++) {
            String uid = uids[i];
            AuditResultEnum status = statuses[i];
            CreditAuditStatus expectedResult = expectedResults[i];

            ApplyResultResp applyResultResp = new ApplyResultResp();
            applyResultResp.setUid(uid);
            applyResultResp.setLawId(TEST_LAW_ID);
            applyResultResp.setStatus(status);

            when(tradengineApplyFeignClient.getApplyResult(eq(uid), eq(TEST_LAW_ID)))
                    .thenReturn(applyResultResp);

            CreditApplyAuditBO result = zhxApplyCenterDelegator.getApplySubmitRecord(uid, TEST_LAW_ID);

            assertNotNull(result);
            assertEquals(uid, result.getUid());
            assertEquals(expectedResult, result.getResult());
        }

        // 验证调用了3次
        verify(tradengineApplyFeignClient, times(3)).getApplyResult(anyString(), eq(TEST_LAW_ID));
    }

    /**
     * 辅助方法：创建CreditApplyBO对象
     */
    private CreditApplyBO createCreditApplyBO() {
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setChannel(TEST_CHANNEL);
        creditApplyBO.setApplySerial(TEST_APPLY_SERIAL);
        creditApplyBO.setUid(TEST_UID);
        creditApplyBO.setLawId(TEST_LAW_ID);

        // 用户基本信息
        UserBaseInfo userBaseInfo = new UserBaseInfo();
        userBaseInfo.setName("张三");
        userBaseInfo.setMobile("13800138000");
        userBaseInfo.setIdentificationNo("110101199001011234");
        creditApplyBO.setUserBaseInfo(userBaseInfo);

        // 身份证信息
        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setIdentificationNo("110101199001011234");
        identificationInfo.setIdentificationAddress("北京市朝阳区");
        creditApplyBO.setIdentificationInfo(identificationInfo);

        return creditApplyBO;
    }
}
