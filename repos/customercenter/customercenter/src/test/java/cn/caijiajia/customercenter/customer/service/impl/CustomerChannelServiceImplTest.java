package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.customer.po.CustomerChannelInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerChannelInfoRepo;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.hutool.core.bean.BeanUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerChannelServiceImplTest {

    @InjectMocks
    private CustomerChannelServiceImpl customerChannelService;

    @Mock
    private CustomerChannelInfoRepo customerChannelInfoRepo;

    @Mock
    private CustomerSnapshotService snapshotService;

    @Mock
    private ModelMapper modelMapper;

    private static final String UID = "testUid";
    private static final String CHANNEL = "HB";
    private static final String CUSTOMER_NO = "testCustomerNo";
    private static final String ACCOUNT = "testAccount";

    @BeforeEach
    public void setUp() {
        // 初始化被测试的服务实例
        customerChannelService = new CustomerChannelServiceImpl();

        // 设置mock对象到服务中
        Whitebox.setInternalState(customerChannelService, "customerChannelInfoRepo", customerChannelInfoRepo);
        Whitebox.setInternalState(customerChannelService, "snapshotService", snapshotService);
        Whitebox.setInternalState(customerChannelService, "modelMapper", modelMapper);
    }

    // TC01：正常查询存在的渠道信息
    @Test
    public void testFindChannelCustomer_Exists() {
        CustomerChannelInfo expected = new CustomerChannelInfo();
        when(customerChannelInfoRepo.findOne(UID, CHANNEL)).thenReturn(expected);

        CustomerChannelInfo result = customerChannelService.findChannelCustomer(UID, CHANNEL);

        assertNotNull(result);
        assertEquals(expected, result);
        verify(customerChannelInfoRepo, times(1)).findOne(UID, CHANNEL);
    }

    // TC02：查询不存在的渠道信息
    @Test
    public void testFindChannelCustomer_NotExists() {
        when(customerChannelInfoRepo.findOne(UID, CHANNEL)).thenReturn(null);

        CustomerChannelInfo result = customerChannelService.findChannelCustomer(UID, CHANNEL);

        assertNull(result);
        verify(customerChannelInfoRepo, times(1)).findOne(UID, CHANNEL);
    }

    // TC03：正常查询渠道信息列表
    @Test
    public void testChannelInfoList_Exists() {
        CustomerChannelInfo info = new CustomerChannelInfo();
        when(customerChannelInfoRepo.findByUid(UID)).thenReturn(Collections.singletonList(info));

        List<CustomerChannelInfo> result = customerChannelService.channelInfoList(UID);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(customerChannelInfoRepo, times(1)).findByUid(UID);
    }

    // TC04：查询空的渠道信息列表
    @Test
    public void testChannelInfoList_Empty() {
        when(customerChannelInfoRepo.findByUid(UID)).thenReturn(Collections.emptyList());

        List<CustomerChannelInfo> result = customerChannelService.channelInfoList(UID);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(customerChannelInfoRepo, times(1)).findByUid(UID);
    }

    // TC05：正常查询最近修改的渠道信息
    @Test
    public void testLastChannelInfo_Exists() {
        CustomerChannelInfo expected = new CustomerChannelInfo();
        when(customerChannelInfoRepo.findByCustomerNoLast(CUSTOMER_NO)).thenReturn(expected);

        CustomerChannelInfo result = customerChannelService.lastChannelInfo(CUSTOMER_NO);

        assertNotNull(result);
        assertEquals(expected, result);
        verify(customerChannelInfoRepo, times(1)).findByCustomerNoLast(CUSTOMER_NO);
    }

    // TC06：查询不存在的最近修改渠道信息
    @Test
    public void testLastChannelInfo_NotExists() {
        when(customerChannelInfoRepo.findByCustomerNoLast(CUSTOMER_NO)).thenReturn(null);

        CustomerChannelInfo result = customerChannelService.lastChannelInfo(CUSTOMER_NO);

        assertNull(result);
        verify(customerChannelInfoRepo, times(1)).findByCustomerNoLast(CUSTOMER_NO);
    }

    // TC07：正常创建客户渠道信息
    @Test
    public void testCreateCustomerChannelInfo() {
        CustomerCreateReq req = new CustomerCreateReq();
        req.setUid(UID);
        req.setChannel(CHANNEL);
        req.setAddress("testAddress");

        CustomerChannelInfo targetChannelInfo = new CustomerChannelInfo();
        BeanUtil.copyProperties(req, targetChannelInfo);
        targetChannelInfo.setDetailAddress(req.getAddress());

        CustomerChannelInfo expected = new CustomerChannelInfo();
        expected.setUid(UID);
        expected.setChannel(CHANNEL);
        expected.setDetailAddress("testAddress");

        when(customerChannelInfoRepo.save(any(CustomerChannelInfo.class))).thenReturn(1);

        CustomerChannelInfo result = customerChannelService.createCustomerChannelInfo(req);

        assertNotNull(result);
        assertEquals(expected.getUid(), result.getUid());
        assertEquals(expected.getChannel(), result.getChannel());
        assertEquals(expected.getDetailAddress(), result.getDetailAddress());
        verify(customerChannelInfoRepo, times(1)).save(any(CustomerChannelInfo.class));
        verify(snapshotService, times(1)).setAfterChannelInfo(any(CustomerChannelInfo.class));
    }

    // TC09：新建客户渠道信息
    @Test
    public void testUpdateChannelCustomer_New() {
        CustomerChannelInfo customerChannelInfo = new CustomerChannelInfo();
        customerChannelInfo.setUid(UID);
        customerChannelInfo.setChannel(CHANNEL);

        when(customerChannelInfoRepo.findOne(UID, CHANNEL)).thenReturn(null);
        when(customerChannelInfoRepo.save(any(CustomerChannelInfo.class))).thenReturn(1);

        CustomerChannelInfo result = customerChannelService.updateChannelCustomer(customerChannelInfo);

        assertNotNull(result);
        verify(customerChannelInfoRepo, times(1)).findOne(UID, CHANNEL);
        verify(customerChannelInfoRepo, times(1)).save(customerChannelInfo);
        verify(snapshotService, times(1)).setAfterChannelInfo(customerChannelInfo);
    }

    // TC10：更新客户渠道信息（收入上下限为空）
    @Test
    public void testUpdateChannelCustomer_UpdateWithoutIncomeLimits() {
        CustomerChannelInfo srcChannelInfo = new CustomerChannelInfo();
        srcChannelInfo.setUid(UID);
        srcChannelInfo.setChannel(CHANNEL);
        srcChannelInfo.setCreatedAt(new Date());

        CustomerChannelInfo customerChannelInfo = new CustomerChannelInfo();
        customerChannelInfo.setUid(UID);
        customerChannelInfo.setChannel(CHANNEL);

        CustomerChannelInfo mappedChannelInfo = new CustomerChannelInfo();
        mappedChannelInfo.setUid(UID);
        mappedChannelInfo.setChannel(CHANNEL);
        mappedChannelInfo.setCreatedAt(new Date());

        when(customerChannelInfoRepo.findOne(UID, CHANNEL)).thenReturn(srcChannelInfo);
        when(modelMapper.map(srcChannelInfo, CustomerChannelInfo.class)).thenReturn(mappedChannelInfo);
        when(modelMapper.map(customerChannelInfo, CustomerChannelInfo.class)).thenReturn(mappedChannelInfo);

        Date beforeUpdate = new Date(System.currentTimeMillis() - 1000);
        mappedChannelInfo.setUpdatedAt(beforeUpdate);

        customerChannelService.updateChannelCustomer(customerChannelInfo);

        verify(customerChannelInfoRepo, times(1)).findOne(UID, CHANNEL);
        verify(modelMapper, times(1)).map(srcChannelInfo, CustomerChannelInfo.class);
        verify(modelMapper, times(1)).map(customerChannelInfo, mappedChannelInfo.getClass());
        verify(customerChannelInfoRepo, times(1)).updateByPrimaryKeyHints(any(CustomerChannelInfo.class), any());
        assertTrue(mappedChannelInfo.getUpdatedAt().after(beforeUpdate));
        verify(snapshotService, times(1)).setBeforeChannelInfo(srcChannelInfo);
        verify(snapshotService, times(1)).setAfterChannelInfo(mappedChannelInfo);
    }

    // TC12：空参数直接返回
    @Test
    public void testUpdateCustomerAlipayAccount_NullParams() {
        assertDoesNotThrow(() -> customerChannelService.updateCustomerAlipayAccount(null, null));
        verify(customerChannelInfoRepo, never()).findOne(anyString(), anyString());
    }

    // TC13：客户不存在抛出异常
    @Test
    public void testUpdateCustomerAlipayAccount_CustomerNotExist() {
        when(customerChannelInfoRepo.findOne(UID, CHANNEL)).thenReturn(null);

        Exception exception = assertThrows(RuntimeException.class, () ->
                customerChannelService.updateCustomerAlipayAccount(UID, ACCOUNT));

        assertTrue(exception.getMessage().contains(CodeEnum.CUSTOMER_NOT_EXIST.toString()));
        verify(customerChannelInfoRepo, times(1)).findOne(UID, CHANNEL);
    }

    // TC15：正常删除客户信息
    @Test
    public void testDeleteByUid_Exists() {
        CustomerChannelInfo channelInfo = new CustomerChannelInfo();
        when(customerChannelInfoRepo.findOne(UID, CHANNEL)).thenReturn(channelInfo);

        assertDoesNotThrow(() -> customerChannelService.deleteByUid(UID));

        verify(snapshotService, times(1)).setBeforeChannelInfo(channelInfo);
        verify(snapshotService, times(1)).setAfterChannelInfo(null);
        verify(customerChannelInfoRepo, times(1)).deleteByUid(UID);
    }

    // TC16：删除不存在的客户信息
    @Test
    public void testDeleteByUid_NotExists() {
        when(customerChannelInfoRepo.findOne(UID, CHANNEL)).thenReturn(null);

        assertDoesNotThrow(() -> customerChannelService.deleteByUid(UID));

        verify(snapshotService, times(1)).setBeforeChannelInfo(null);
        verify(snapshotService, times(1)).setAfterChannelInfo(null);
        verify(customerChannelInfoRepo, times(1)).deleteByUid(UID);
    }
}

class Whitebox {
    public static void setInternalState(Object target, String field, Object value) {
        try {
            java.lang.reflect.Field declaredField = target.getClass().getDeclaredField(field);
            declaredField.setAccessible(true);
            declaredField.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
