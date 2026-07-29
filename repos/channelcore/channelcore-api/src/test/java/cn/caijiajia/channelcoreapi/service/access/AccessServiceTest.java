package cn.caijiajia.channelcoreapi.service.access;

import cn.caijiajia.channelcoreapi.config.AccessConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessFactor;
import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.access.AccessType;
import cn.caijiajia.channelcoreapi.constants.customer.HashType;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.access.AccessExtendFacts;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerHashBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.etunnel.IEtunnelDelegator;
import cn.caijiajia.channelcoreapi.integration.user.IUserDelegator;
import cn.caijiajia.channelcoreapi.repository.AccessRepository;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.AccessRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AccessServiceTest {

    @Mock
    private AccessRepository accessRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RiskAccountService riskAccountService;
    @Mock
    private ChannelConfigService channelConfigService;
    @Mock
    private DelegatorFactory delegatorFactory;
    @Mock
    private IEtunnelDelegator etunnelDelegator;
    @Mock
    private ICustomerCenterDelegator customerCenterDelegator;
    @Mock
    private IUserDelegator userDelegator;

    @InjectMocks
    private AccessService accessService;

    @Test
    public void checkAccessIdempotent_shouldReturnExistingRecordWithPassWindow() {
        AccessRecord record = new AccessRecord();
        record.setChannel("DXM");
        record.setRequestSerial("serial-1");
        record.setAccessStatus(AccessStatus.ACCEPTED);
        record.setCode(ResponseEnum.SUCCESS);
        record.setMessage("ok");
        record.setCreatedAt(LocalDateTime.of(2025, 1, 1, 10, 0));

        when(accessRepository.findByChannelAndRequestSerial("DXM", "serial-1")).thenReturn(record);

        AccessConfig config = new AccessConfig();
        config.setNextAccessTimeAfterPass(3);
        config.setNextAccessTimeAfterReject(7);
        when(channelConfigService.getAccessConfig("DXM")).thenReturn(config);

        AccessBO result = accessService.checkAccessIdempotent("DXM", "serial-1");

        assertNotNull(result);
        assertEquals(ResponseEnum.SUCCESS, result.getCode());
        assertEquals("ok", result.getMsg());
        assertEquals(AccessStatus.ACCEPTED, result.getAccessStatus());
        assertEquals("serial-1", result.getChannelAccessSerial());
        assertEquals("2025-01-04 10:00:00", result.getNextAccessTime());
    }

    @Test
    public void checkAccessIdempotent_shouldUseRejectWindowWhenStatusIsReject() {
        AccessRecord record = new AccessRecord();
        record.setChannel("DXM");
        record.setRequestSerial("serial-2");
        record.setAccessStatus(AccessStatus.REJECT);
        record.setCode(ResponseEnum.ACCESS_REPEAT);
        record.setMessage("reject");
        record.setCreatedAt(LocalDateTime.of(2025, 2, 1, 8, 30));

        when(accessRepository.findByChannelAndRequestSerial("DXM", "serial-2")).thenReturn(record);

        AccessConfig config = new AccessConfig();
        config.setNextAccessTimeAfterPass(1);
        config.setNextAccessTimeAfterReject(5);
        when(channelConfigService.getAccessConfig("DXM")).thenReturn(config);

        AccessBO result = accessService.checkAccessIdempotent("DXM", "serial-2");

        assertNotNull(result);
        assertEquals("2025-02-06 08:30:00", result.getNextAccessTime());
    }

    @Test
    public void updateAccessRecord_shouldPropagateProvidedFields() {
        AccessRecord existing = new AccessRecord();
        existing.setChannel("DXM");
        existing.setRequestSerial("serial-3");

        when(accessRepository.findByChannelAndRequestSerialWithoutNull("DXM", "serial-3")).thenReturn(existing);

        AccessBO accessBO = new AccessBO();
        accessBO.setChannel("DXM");
        accessBO.setChannelAccessSerial("serial-3");
        accessBO.setCode(ResponseEnum.SYS_ERROR);
        accessBO.setMsg("updated");
        accessBO.setRiskAccessResult(Indicator.Y);
        accessBO.setLightAccessResult(Indicator.N);
        accessBO.setRiskAddCode("risk");
        accessBO.setAccessStatus(AccessStatus.ACCEPTED);
        accessBO.setAccessType(AccessType.AUDIT_CORE);
        accessBO.setAccessFactor(AccessFactor.MOBILE_MD5);
        accessBO.setUid("uid-1");
        accessBO.setMobile("13800000000");
        accessBO.setIdNo("440101199001011234");
        accessBO.setMobileMd5("mobileMd5");
        accessBO.setIdNoMd5("idNoMd5");

        accessService.updateAccessRecord(accessBO);

        ArgumentCaptor<AccessRecord> captor = ArgumentCaptor.forClass(AccessRecord.class);
        verify(accessRepository).update(captor.capture());
        AccessRecord saved = captor.getValue();

        assertEquals(ResponseEnum.SYS_ERROR, saved.getCode());
        assertEquals("updated", saved.getMessage());
        assertEquals(Indicator.Y, saved.getRiskAccessResult());
        assertEquals("risk", saved.getRiskAddCode());
        assertEquals(AccessStatus.ACCEPTED, saved.getAccessStatus());
        assertEquals(AccessType.AUDIT_CORE, saved.getAccessType());
        assertEquals(AccessFactor.MOBILE_MD5, saved.getAccessFactor());
        assertEquals("uid-1", saved.getUid());
        assertEquals("13800000000", saved.getMobile());
        assertEquals("440101199001011234", saved.getIdNo());
        assertEquals("mobileMd5", saved.getMobileMd5());
        assertEquals("idNoMd5", saved.getIdNoMd5());
    }

    @Test
    public void checkRejectLogAndAccessRepeat_shouldThrowWhenRecentRejectExists() {
        AccessBO accessBO = new AccessBO();
        accessBO.setChannel("DXM");
        accessBO.setAccessScene(AccessScene.ACCESS);
        accessBO.setMobileMd5("mobileMd5");
        accessBO.setIdNoMd5("idNoMd5");
        accessBO.setNameIdNoMd5("nameIdNoMd5");

        AccessConfig config = new AccessConfig();
        config.setNextAccessTimeAfterReject(10);

        when(accessRepository.findByChannelAndMobileMd5(eq("DXM"), eq("mobileMd5"), eq(AccessStatus.REJECT), any(), any(), eq(AccessScene.ACCESS)))
                .thenReturn(Collections.singletonList(new AccessRecord()));
        when(accessRepository.findByChannelAndIdNoMd5(eq("DXM"), eq("idNoMd5"), eq(AccessStatus.REJECT), any(), any(), eq(AccessScene.ACCESS)))
                .thenReturn(Collections.emptyList());
        when(accessRepository.findByChannelAndNameIdNoMd5(eq("DXM"), eq("nameIdNoMd5"), eq(AccessStatus.REJECT), any(), any(), eq(AccessScene.ACCESS)))
                .thenReturn(Collections.emptyList());

        assertThrows(ApiBizException.class, () -> accessService.checkRejectLogAndAccessRepeat(accessBO, config));
    }

    @Test
    public void checkActiveLimit_shouldThrowWhenIndicatorIsTrue() {
        AccessBO accessBO = new AccessBO();
        accessBO.setChannel("DXM");
        accessBO.setAccessScene(AccessScene.ACCESS);
        accessBO.setUid("uid-2");

        when(riskAccountService.checkActiveLimit("DXM", "uid-2")).thenReturn(Indicator.Y);

        assertThrows(ApiBizException.class, () -> accessService.checkActiveLimit(accessBO));
        verify(riskAccountService).checkActiveLimit("DXM", "uid-2");
    }

    @Test
    public void getUidFromUserMapping_shouldFallbackToIdAndNameLookups() {
        AccessBO accessBO = new AccessBO();
        accessBO.setChannel("DXM");
        accessBO.setCuid("cuid-1");
        accessBO.setIdNoMd5("idNo");
        accessBO.setMobileMd5("mobileMd5");
        accessBO.setNameIdNoMd5("nameIdNo");

        when(userRepository.findByChannelAndCuid("DXM", "cuid-1")).thenReturn(null);

        UserMapping mapping = new UserMapping();
        mapping.setUid("uid-from-id");
        when(userRepository.findByChannelAndIdNoMd5("DXM", "idNo")).thenReturn(mapping);

        String uid = accessService.getUidFromUserMapping(accessBO);

        assertEquals("uid-from-id", uid);
        verify(userRepository).findByChannelAndIdNoMd5("DXM", "idNo");
        verify(userRepository, never()).findByChannelAndMobileMd5(anyString(), anyString());
    }

    @Test
    public void fillRiskAccessExtendData_shouldPopulateDefaultsAndHistory() {
        AccessBO accessBO = new AccessBO();
        accessBO.setChannel("DXM");
        accessBO.setIdNoMd5("idMd5");
        accessBO.setMobileMd5("mobileMd5");
        accessBO.setNameIdNoMd5("nameId");
        accessBO.setName("张三");
        accessBO.setAccessScene(AccessScene.ACCESS);
        accessBO.setAccessExtendFacts(new AccessExtendFacts());

        AccessRecord lastAccess = new AccessRecord();
        lastAccess.setAccessStatus(AccessStatus.ACCEPTED);
        lastAccess.setCreatedAt(LocalDateTime.of(2025, 2, 10, 0, 0));

        AccessRecord lastApply = new AccessRecord();
        lastApply.setCreatedAt(LocalDateTime.of(2025, 1, 15, 0, 0));

        when(accessRepository.findByChannelAndIdNoMd5(eq("DXM"), eq("idMd5"), eq(AccessScene.ACCESS), any(), any()))
                .thenReturn(lastAccess);
        when(accessRepository.findByChannelAndIdNoMd5(eq("DXM"), eq("idMd5"), eq(AccessScene.CREDIT_APPLY), any(), any()))
                .thenReturn(lastApply);

        AccessBO result = accessService.fillRiskAccessExtendData(accessBO);
        AccessExtendFacts facts = result.getAccessExtendFacts();

        assertEquals("idMd5", facts.getIdNoMd5());
        assertEquals("mobileMd5", facts.getMobileMd5());
        assertEquals("nameId", facts.getNameIdNoMd5());
        assertEquals("张三", facts.getUserName());
        assertEquals(String.valueOf("张三".length()), facts.getUserNameLength());
        assertEquals("1", facts.getChannelCheck());
        assertEquals("1", facts.getApiAppenAuditNewVersion());
        assertEquals("1", facts.getAdminLastResult30days());
        assertEquals(DateUtil.format(lastAccess.getCreatedAt(), "yyyyMMdd"), facts.getAdminLastTime30days());
        assertEquals(DateUtil.format(lastApply.getCreatedAt(), "yyyyMMdd"), facts.getApplyLastTime30days());
    }


    /**
     * 测试新流程渠道撞库逻辑：手机号MD5换不出手机号明文，用身份证MD5兜底成功
     */
    @Test
    public void fillAccessUserInfo_MOBILE_MD5_AND_CERTIFICATE_NO_MD5_mobileMd5Fail_shouldUseIdNoMd5Fallback() {
        // Given
        AccessBO accessBO = new AccessBO();
        accessBO.setChannel("DXM");
        accessBO.setChannelAccessSerial("serial-test-2");
        accessBO.setMobileMd5("mobileMd5-456");
        accessBO.setIdNoMd5("idNoMd5-456");

        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessFactor(AccessFactor.MOBILE_MD5_AND_CERTIFICATE_NO_MD5);

        AccessRecord existingRecord = new AccessRecord();
        existingRecord.setChannel("DXM");
        existingRecord.setRequestSerial("serial-test-2");
        when(accessRepository.findByChannelAndRequestSerialWithoutNull("DXM", "serial-test-2"))
                .thenReturn(existingRecord);

        // Mock DelegatorFactory
        when(delegatorFactory.getDelegator(IEtunnelDelegator.class)).thenReturn(etunnelDelegator);
        when(delegatorFactory.getDelegator(ICustomerCenterDelegator.class)).thenReturn(customerCenterDelegator);

        // Mock 手机号MD5从彩虹表换不出手机号明文（返回null）
        when(etunnelDelegator.getMobileFromEtunnel("DXM", "mobileMd5-456"))
                .thenReturn(null);

        // Mock 手机号MD5从客户中心也查不到
        when(customerCenterDelegator.getUserHashByMd5("mobileMd5-456", HashType.MOBILE_MD5))
                .thenReturn(null);

        // Mock 身份证MD5从客户中心查询成功
        CustomerHashBO customerHashBO = new CustomerHashBO();
        customerHashBO.setUid("uid-from-idno");
        customerHashBO.setMobile("13800000002");
        customerHashBO.setCertificateNo("440101199001011234");
        when(customerCenterDelegator.getUserHashByMd5("idNoMd5-456", HashType.CERTIFICATE_NO_MD5))
                .thenReturn(customerHashBO);

        // When
        AccessBO result = accessService.fillAccessUserInfo(accessBO, accessConfig);

        // Then
        assertNotNull(result);
        assertEquals("13800000002", result.getMobile());
        assertEquals("uid-from-idno", result.getUid());
        assertEquals("440101199001011234", result.getIdNo());
        // 验证调用了身份证MD5查询
        verify(customerCenterDelegator).getUserHashByMd5("idNoMd5-456", HashType.CERTIFICATE_NO_MD5);
    }

    /**
     * 测试新流程渠道撞库逻辑：手机号MD5换不出，身份证MD5也换不出，手机号为空
     */
    @Test
    public void fillAccessUserInfo_MOBILE_MD5_AND_CERTIFICATE_NO_MD5_bothFail_shouldKeepMobileEmpty() {
        // Given
        AccessBO accessBO = new AccessBO();
        accessBO.setChannel("DXM");
        accessBO.setChannelAccessSerial("serial-test-3");
        accessBO.setMobileMd5("mobileMd5-789");
        accessBO.setIdNoMd5("idNoMd5-789");

        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessFactor(AccessFactor.MOBILE_MD5_AND_CERTIFICATE_NO_MD5);

        AccessRecord existingRecord = new AccessRecord();
        existingRecord.setChannel("DXM");
        existingRecord.setRequestSerial("serial-test-3");
        when(accessRepository.findByChannelAndRequestSerialWithoutNull("DXM", "serial-test-3"))
                .thenReturn(existingRecord);

        // Mock DelegatorFactory
        when(delegatorFactory.getDelegator(IEtunnelDelegator.class)).thenReturn(etunnelDelegator);
        when(delegatorFactory.getDelegator(ICustomerCenterDelegator.class)).thenReturn(customerCenterDelegator);

        // Mock 手机号MD5从彩虹表换不出手机号明文（返回null）
        when(etunnelDelegator.getMobileFromEtunnel("DXM", "mobileMd5-789"))
                .thenReturn(null);

        // Mock 手机号MD5从客户中心也查不到
        when(customerCenterDelegator.getUserHashByMd5("mobileMd5-789", HashType.MOBILE_MD5))
                .thenReturn(null);

        // Mock 身份证MD5从客户中心也查不到（返回null）
        when(customerCenterDelegator.getUserHashByMd5("idNoMd5-789", HashType.CERTIFICATE_NO_MD5))
                .thenReturn(null);

        // When
        AccessBO result = accessService.fillAccessUserInfo(accessBO, accessConfig);

        // Then
        assertNotNull(result);
        assertNull("手机号应该为空", result.getMobile());
        // 验证调用了身份证MD5查询
        verify(customerCenterDelegator).getUserHashByMd5("idNoMd5-789", HashType.CERTIFICATE_NO_MD5);
    }

    /**
     * 测试新流程渠道撞库逻辑：手机号MD5成功换出手机号明文，身份证MD5可以补充身份证信息但不覆盖手机号
     */
    @Test
    public void fillAccessUserInfo_MOBILE_MD5_AND_CERTIFICATE_NO_MD5_mobileMd5Success_idNoMd5CanSupplementIdNo() {
        // Given
        AccessBO accessBO = new AccessBO();
        accessBO.setChannel("DXM");
        accessBO.setChannelAccessSerial("serial-test-4");
        accessBO.setMobileMd5("mobileMd5-111");
        accessBO.setIdNoMd5("idNoMd5-111");

        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessFactor(AccessFactor.MOBILE_MD5_AND_CERTIFICATE_NO_MD5);

        AccessRecord existingRecord = new AccessRecord();
        existingRecord.setChannel("DXM");
        existingRecord.setRequestSerial("serial-test-4");
        when(accessRepository.findByChannelAndRequestSerialWithoutNull("DXM", "serial-test-4"))
                .thenReturn(existingRecord);

        // Mock DelegatorFactory
        when(delegatorFactory.getDelegator(IEtunnelDelegator.class)).thenReturn(etunnelDelegator);
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        when(delegatorFactory.getDelegator(ICustomerCenterDelegator.class)).thenReturn(customerCenterDelegator);

        // Mock 手机号MD5从彩虹表换出手机号明文
        String mobileFromEtunnel = "13800000001";
        when(etunnelDelegator.getMobileFromEtunnel("DXM", "mobileMd5-111"))
                .thenReturn(mobileFromEtunnel);

        // Mock 用户查询（只有uid，没有身份证）
        UserBO userBO = new UserBO();
        userBO.setUid("uid-from-mobile");
        when(userDelegator.getUserByMobileAndChannel(mobileFromEtunnel, "DXM"))
                .thenReturn(userBO);

        // Mock 身份证MD5查询可以补充身份证信息
        CustomerHashBO customerHashBO = new CustomerHashBO();
        customerHashBO.setUid("uid-from-idno"); // 这个uid会覆盖之前的uid
        customerHashBO.setMobile("13800000002"); // 这个mobile不会覆盖，因为已有mobile
        customerHashBO.setCertificateNo("440101199001011234");
        when(customerCenterDelegator.getUserHashByMd5("idNoMd5-111", HashType.CERTIFICATE_NO_MD5))
                .thenReturn(customerHashBO);

        // When
        AccessBO result = accessService.fillAccessUserInfo(accessBO, accessConfig);

        // Then
        assertNotNull(result);
        assertEquals("13800000001", result.getMobile()); // 来自手机号MD5，不被身份证MD5覆盖
        assertEquals("uid-from-idno", result.getUid()); // uid会被更新
        assertEquals("440101199001011234", result.getIdNo()); // 来自身份证MD5的补充
        // 验证调用了身份证MD5查询
        verify(customerCenterDelegator).getUserHashByMd5("idNoMd5-111", HashType.CERTIFICATE_NO_MD5);
    }

    /**
     * 测试身份证MD5查询不会覆盖已有的手机号和身份证信息
     */
    @Test
    public void fillAccessUserInfo_MOBILE_MD5_AND_CERTIFICATE_NO_MD5_idNoMd5ShouldNotOverwriteExistingFields() {
        // Given
        AccessBO accessBO = new AccessBO();
        accessBO.setChannel("DXM");
        accessBO.setChannelAccessSerial("serial-test-5");
        accessBO.setMobileMd5("mobileMd5-222");
        accessBO.setIdNoMd5("idNoMd5-222");

        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessFactor(AccessFactor.MOBILE_MD5_AND_CERTIFICATE_NO_MD5);

        AccessRecord existingRecord = new AccessRecord();
        existingRecord.setChannel("DXM");
        existingRecord.setRequestSerial("serial-test-5");
        when(accessRepository.findByChannelAndRequestSerialWithoutNull("DXM", "serial-test-5"))
                .thenReturn(existingRecord);

        // Mock DelegatorFactory
        when(delegatorFactory.getDelegator(IEtunnelDelegator.class)).thenReturn(etunnelDelegator);
        when(delegatorFactory.getDelegator(ICustomerCenterDelegator.class)).thenReturn(customerCenterDelegator);

        // Mock 手机号MD5从客户中心查询成功（返回完整信息）
        when(etunnelDelegator.getMobileFromEtunnel("DXM", "mobileMd5-222"))
                .thenReturn(null);

        CustomerHashBO mobileHashBO = new CustomerHashBO();
        mobileHashBO.setUid("uid-from-mobile-hash");
        mobileHashBO.setMobile("13800000003");
        mobileHashBO.setCertificateNo("440101199001011111");
        when(customerCenterDelegator.getUserHashByMd5("mobileMd5-222", HashType.MOBILE_MD5))
                .thenReturn(mobileHashBO);

        // Mock 身份证MD5查询返回不同的信息
        CustomerHashBO idNoHashBO = new CustomerHashBO();
        idNoHashBO.setUid("uid-from-idno-hash");
        idNoHashBO.setMobile("13800000004"); // 不同的手机号
        idNoHashBO.setCertificateNo("440101199001012222"); // 不同的身份证
        when(customerCenterDelegator.getUserHashByMd5("idNoMd5-222", HashType.CERTIFICATE_NO_MD5))
                .thenReturn(idNoHashBO);

        // When
        AccessBO result = accessService.fillAccessUserInfo(accessBO, accessConfig);

        // Then
        assertNotNull(result);
        // 验证手机号和身份证信息不会被覆盖
        assertEquals("13800000003", result.getMobile()); // 保持手机号MD5查询的结果
        assertEquals("440101199001011111", result.getIdNo()); // 保持手机号MD5查询的结果
        // uid会被更新（因为fillAccessUserInfoByIdNoMd5总是会设置uid）
        assertEquals("uid-from-idno-hash", result.getUid());
        // 验证两个查询都被调用了
        verify(customerCenterDelegator).getUserHashByMd5("mobileMd5-222", HashType.MOBILE_MD5);
        verify(customerCenterDelegator).getUserHashByMd5("idNoMd5-222", HashType.CERTIFICATE_NO_MD5);
    }

    /**
     * 测试手机号MD5成功但没有返回idNo时，身份证MD5可以补充idNo
     */
    @Test
    public void fillAccessUserInfo_MOBILE_MD5_AND_CERTIFICATE_NO_MD5_mobileMd5WithoutIdNo_idNoMd5CanSupplement() {
        // Given
        AccessBO accessBO = new AccessBO();
        accessBO.setChannel("DXM");
        accessBO.setChannelAccessSerial("serial-test-6");
        accessBO.setMobileMd5("mobileMd5-333");
        accessBO.setIdNoMd5("idNoMd5-333");

        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessFactor(AccessFactor.MOBILE_MD5_AND_CERTIFICATE_NO_MD5);

        AccessRecord existingRecord = new AccessRecord();
        existingRecord.setChannel("DXM");
        existingRecord.setRequestSerial("serial-test-6");
        when(accessRepository.findByChannelAndRequestSerialWithoutNull("DXM", "serial-test-6"))
                .thenReturn(existingRecord);

        // Mock DelegatorFactory
        when(delegatorFactory.getDelegator(IEtunnelDelegator.class)).thenReturn(etunnelDelegator);
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        when(delegatorFactory.getDelegator(ICustomerCenterDelegator.class)).thenReturn(customerCenterDelegator);

        // Mock 手机号MD5从彩虹表换出手机号明文
        String mobileFromEtunnel = "13800000005";
        when(etunnelDelegator.getMobileFromEtunnel("DXM", "mobileMd5-333"))
                .thenReturn(mobileFromEtunnel);

        // Mock 用户查询成功，但没有身份证信息
        UserBO userBO = new UserBO();
        userBO.setUid("uid-from-mobile");
        when(userDelegator.getUserByMobileAndChannel(mobileFromEtunnel, "DXM"))
                .thenReturn(userBO);

        // Mock 身份证MD5查询可以补充身份证信息
        CustomerHashBO customerHashBO = new CustomerHashBO();
        customerHashBO.setUid("uid-from-idno");
        customerHashBO.setMobile("13800000006");
        customerHashBO.setCertificateNo("440101199001013333");
        when(customerCenterDelegator.getUserHashByMd5("idNoMd5-333", HashType.CERTIFICATE_NO_MD5))
                .thenReturn(customerHashBO);

        // When
        AccessBO result = accessService.fillAccessUserInfo(accessBO, accessConfig);

        // Then
        assertNotNull(result);
        assertEquals("13800000005", result.getMobile()); // 保持手机号MD5的结果，不被覆盖
        assertEquals("440101199001013333", result.getIdNo()); // 从身份证MD5补充
        assertEquals("uid-from-idno", result.getUid()); // uid被更新为身份证查询的uid
        // 验证两个查询都被调用了
        verify(etunnelDelegator).getMobileFromEtunnel("DXM", "mobileMd5-333");
        verify(customerCenterDelegator).getUserHashByMd5("idNoMd5-333", HashType.CERTIFICATE_NO_MD5);
    }

    /**
     * 测试手机号MD5从客户中心查询成功，身份证MD5也查询成功，但不会覆盖已有mobile和idNo
     */
    @Test
    public void fillAccessUserInfo_MOBILE_MD5_AND_CERTIFICATE_NO_MD5_bothSuccess_shouldNotOverwrite() {
        // Given
        AccessBO accessBO = new AccessBO();
        accessBO.setChannel("DXM");
        accessBO.setChannelAccessSerial("serial-test-7");
        accessBO.setMobileMd5("mobileMd5-444");
        accessBO.setIdNoMd5("idNoMd5-444");

        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessFactor(AccessFactor.MOBILE_MD5_AND_CERTIFICATE_NO_MD5);

        AccessRecord existingRecord = new AccessRecord();
        existingRecord.setChannel("DXM");
        existingRecord.setRequestSerial("serial-test-7");
        when(accessRepository.findByChannelAndRequestSerialWithoutNull("DXM", "serial-test-7"))
                .thenReturn(existingRecord);

        // Mock DelegatorFactory
        when(delegatorFactory.getDelegator(IEtunnelDelegator.class)).thenReturn(etunnelDelegator);
        when(delegatorFactory.getDelegator(ICustomerCenterDelegator.class)).thenReturn(customerCenterDelegator);

        // Mock 手机号MD5从彩虹表换不出
        when(etunnelDelegator.getMobileFromEtunnel("DXM", "mobileMd5-444"))
                .thenReturn(null);

        // Mock 手机号MD5从客户中心查询成功
        CustomerHashBO mobileHashBO = new CustomerHashBO();
        mobileHashBO.setUid("uid-from-mobile");
        mobileHashBO.setMobile("13800000007");
        mobileHashBO.setCertificateNo("440101199001014444");
        when(customerCenterDelegator.getUserHashByMd5("mobileMd5-444", HashType.MOBILE_MD5))
                .thenReturn(mobileHashBO);

        // Mock 身份证MD5查询也成功，但返回不同的数据
        CustomerHashBO idNoHashBO = new CustomerHashBO();
        idNoHashBO.setUid("uid-from-idno");
        idNoHashBO.setMobile("13800000008"); // 不应该覆盖
        idNoHashBO.setCertificateNo("440101199001015555"); // 不应该覆盖
        when(customerCenterDelegator.getUserHashByMd5("idNoMd5-444", HashType.CERTIFICATE_NO_MD5))
                .thenReturn(idNoHashBO);

        // When
        AccessBO result = accessService.fillAccessUserInfo(accessBO, accessConfig);

        // Then
        assertNotNull(result);
        // 验证使用的是手机号MD5查询的结果，身份证MD5不会覆盖
        assertEquals("13800000007", result.getMobile());
        assertEquals("440101199001014444", result.getIdNo());
        // uid会被身份证MD5更新
        assertEquals("uid-from-idno", result.getUid());
        // 验证两个查询都被调用
        verify(customerCenterDelegator).getUserHashByMd5("mobileMd5-444", HashType.MOBILE_MD5);
        verify(customerCenterDelegator).getUserHashByMd5("idNoMd5-444", HashType.CERTIFICATE_NO_MD5);
    }
}

