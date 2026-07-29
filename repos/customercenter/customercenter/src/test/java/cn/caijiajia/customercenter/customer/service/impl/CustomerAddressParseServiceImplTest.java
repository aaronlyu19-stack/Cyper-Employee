package cn.caijiajia.customercenter.customer.service.impl;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.base.req.address.CustomerParseAddressInfoReq;
import cn.caijiajia.customercenter.base.resp.address.CustomerParseAddressInfoResp;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.po.CustomerAddressParseInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerAddressParseInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.DistrictCodeService;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.ICustomerAddressParseType;
import cn.caijiajia.customercenter.customer.service.events.CustomerAddressEventService;
import cn.caijiajia.customeroperation.common.resp.DistrictCodeResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CustomerAddressParseServiceImplTest extends BaseMockTest {

    @InjectMocks
    private CustomerAddressParseServiceImpl customerAddressParseService;

    @Mock
    private CustomerAddressParseInfoRepo customerAddressParseInfoRepo;

    @Mock
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Mock
    private List<ICustomerAddressParseType> customerAddressParseTypes;

    @Mock
    private CustomerAddressEventService customerAddressEventService;

    @Mock
    private ICustomerMainService customerMainService;

    @Mock
    private DistrictCodeService districtCodeService;

    private String uid;
    private List<Integer> addressTypes;


    @Before
    public void setUp() {
        uid = "testUid";
        addressTypes = Lists.newArrayList(
                CustomerParseAddressTypeEnum.ID_CARD_NO.getCode(),
                CustomerParseAddressTypeEnum.MOBILE.getCode()
        );
    }

    /**
     * 测试批量查询用户地址信息
     */
    @Test
    public void testListCustomerAddressInfo_OnlineTrue_ShouldParseAllTypes() {
        // 准备数据
        when(customerMainInfoRepo.findOneByUid(anyString())).thenReturn(null);
        
        // 创建一个模拟的地址解析类型实现
        ICustomerAddressParseType parseTypeMock = mock(ICustomerAddressParseType.class);
        when(parseTypeMock.isSupported(any(CustomerParseAddressTypeEnum.class))).thenReturn(true);
        
        CustomerAddressParseInfoBo parseResult = new CustomerAddressParseInfoBo();
        parseResult.setParseType(CustomerParseAddressTypeEnum.MOBILE.getCode());
        parseResult.setParseValue("13800138000");
        parseResult.setProvinceCode("110000");
        parseResult.setProvinceName("北京市");
        when(parseTypeMock.parseByUid(anyString())).thenReturn(parseResult);
        
        List<ICustomerAddressParseType> parseTypes = new ArrayList<>();
        parseTypes.add(parseTypeMock);
        // 使用反射设置私有字段
        setField(customerAddressParseService, "customerAddressParseTypes", parseTypes);
        
        // 执行方法
        List<CustomerParseAddressInfoResp> result = customerAddressParseService.listCustomerAddressInfo(uid, addressTypes, true);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size()); // 两个地址类型
        verify(customerAddressParseInfoRepo, never()).listUserAddressInfo(anyString(), anySet());
        verify(customerAddressEventService, times(2)).pushCustomerAddressParseEventListener(any(CustomerAddressParseInfoBo.class));
    }


    /**
     * 测试批量查询用户地址信息
     */
    @Test
    public void testListCustomerAddressInfo_OnlineFalse_ExistInDb_ShouldReturnFromDb() {
        // 准备数据
        List<CustomerAddressParseInfo> dbResults = new ArrayList<>();
        CustomerAddressParseInfo info = new CustomerAddressParseInfo();
        info.setParseType(CustomerParseAddressTypeEnum.ID_CARD_NO.getCode());
        info.setProvinceCode("110000");
        info.setProvinceName("北京市");
        info.setParseValue("110101199003072117");
        dbResults.add(info);
        
        when(customerAddressParseInfoRepo.listUserAddressInfo(anyString(), anySet())).thenReturn(dbResults);
        
        // 执行方法
        List<CustomerParseAddressInfoResp> result = customerAddressParseService.listCustomerAddressInfo(uid, addressTypes, false);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(customerAddressParseInfoRepo, times(1)).listUserAddressInfo(anyString(), anySet());
    }


    @Test(expected = CjjClientException.class)
    public void testListCustomerAddressInfo_InvalidAddressType_ShouldThrowException() {
        // 准备数据 - 包含无效的地址类型
        List<Integer> invalidTypes = Lists.newArrayList(999);
        
        // 执行方法，期望抛出异常
        customerAddressParseService.listCustomerAddressInfo(uid, invalidTypes, false);
    }

    /**
     * 测试查询用户地址信息
     */
    @Test
    public void testQueryCustomerAddressInfo_ShouldReturnSingleResult() {
        // 准备数据
        Integer addressType = CustomerParseAddressTypeEnum.ID_CARD_NO.getCode();
        when(customerAddressParseInfoRepo.listUserAddressInfo(anyString(), anySet())).thenReturn(new ArrayList<>());
        when(customerMainInfoRepo.findOneByUid(anyString())).thenReturn(null);
        
        // 创建一个模拟的地址解析类型实现
        ICustomerAddressParseType parseTypeMock = mock(ICustomerAddressParseType.class);
        when(parseTypeMock.isSupported(any(CustomerParseAddressTypeEnum.class))).thenReturn(true);
        
        CustomerAddressParseInfoBo parseResult = new CustomerAddressParseInfoBo();
        parseResult.setParseType(CustomerParseAddressTypeEnum.ID_CARD_NO.getCode());
        parseResult.setParseValue("110101199003072117");
        parseResult.setProvinceCode("110000");
        parseResult.setProvinceName("北京市");
        when(parseTypeMock.parseByUid(anyString())).thenReturn(parseResult);
        
        List<ICustomerAddressParseType> parseTypes = new ArrayList<>();
        parseTypes.add(parseTypeMock);
        setField(customerAddressParseService, "customerAddressParseTypes", parseTypes);
        
        // 执行方法
        CustomerParseAddressInfoResp result = customerAddressParseService.queryCustomerAddressInfo(uid, addressType, false);

        // 验证结果
        assertNotNull(result);
        assertEquals("110101199003072117", result.getIdCardNo());
    }


    /**
     * 测试解析地址信息
     */
    @Test
    public void testParseAddressInfo_ValidRequest_ShouldReturnParsedResult() {
        // 准备数据
        CustomerParseAddressInfoReq req = new CustomerParseAddressInfoReq();
        req.setParseType(CustomerParseAddressTypeEnum.MOBILE.getCode());
        req.setParseValue("13800138000");
        
        ICustomerAddressParseType parseTypeMock = mock(ICustomerAddressParseType.class);
        when(parseTypeMock.isSupported(any(CustomerParseAddressTypeEnum.class))).thenReturn(true);
        
        CustomerAddressParseInfoBo parseResult = new CustomerAddressParseInfoBo();
        parseResult.setParseType(CustomerParseAddressTypeEnum.MOBILE.getCode());
        parseResult.setParseValue("13800138000");
        parseResult.setProvinceCode("110000");
        parseResult.setProvinceName("北京市");
        when(parseTypeMock.parse(anyString())).thenReturn(parseResult);
        
        List<ICustomerAddressParseType> parseTypes = new ArrayList<>();
        parseTypes.add(parseTypeMock);
        setField(customerAddressParseService, "customerAddressParseTypes", parseTypes);
        
        // 执行方法
        CustomerParseAddressInfoResp result = customerAddressParseService.parseAddressInfo(req);

        // 验证结果
        assertNotNull(result);
        assertEquals("13800138000", result.getMobile());
    }

    /**
     * 测试解析地址信息 - 无效类型
     */
    @Test(expected = CjjClientException.class)
    public void testParseAddressInfo_InvalidType_ShouldThrowException() {
        // 准备数据
        CustomerParseAddressInfoReq req = new CustomerParseAddressInfoReq();
        req.setParseType(999); // 无效类型
        req.setParseValue("test");
        
        // 执行方法，期望抛出异常
        customerAddressParseService.parseAddressInfo(req);
    }


    /**
     * 测试批量解析地址信息
     */
    @Test
    public void testBatchParseAddressInfo_MultipleRequests_ShouldReturnMultipleResults() {
        // 准备数据
        List<CustomerParseAddressInfoReq> reqs = new ArrayList<>();
        
        CustomerParseAddressInfoReq req1 = new CustomerParseAddressInfoReq();
        req1.setParseType(CustomerParseAddressTypeEnum.MOBILE.getCode());
        req1.setParseValue("13800138000");
        reqs.add(req1);
        
        CustomerParseAddressInfoReq req2 = new CustomerParseAddressInfoReq();
        req2.setParseType(CustomerParseAddressTypeEnum.ID_CARD_NO.getCode());
        req2.setParseValue("110101199003072117");
        reqs.add(req2);
        
        ICustomerAddressParseType parseTypeMock = mock(ICustomerAddressParseType.class);
        when(parseTypeMock.isSupported(any(CustomerParseAddressTypeEnum.class))).thenReturn(true);
        
        CustomerAddressParseInfoBo parseResult = new CustomerAddressParseInfoBo();
        parseResult.setParseType(CustomerParseAddressTypeEnum.MOBILE.getCode());
        parseResult.setParseValue("13800138000");
        parseResult.setProvinceCode("110000");
        parseResult.setProvinceName("北京市");
        when(parseTypeMock.parse(anyString())).thenReturn(parseResult);
        
        List<ICustomerAddressParseType> parseTypes = new ArrayList<>();
        parseTypes.add(parseTypeMock);
        setField(customerAddressParseService, "customerAddressParseTypes", parseTypes);
        
        // 执行方法
        List<CustomerParseAddressInfoResp> result = customerAddressParseService.batchParseAddressInfo(reqs);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void testSaveOrUpdateUserAddressParseInfo_NewRecord_ShouldSave() {
        // 准备数据
        CustomerAddressParseInfoBo bo = new CustomerAddressParseInfoBo();
        bo.setUid(uid);
        bo.setParseType(CustomerParseAddressTypeEnum.MOBILE.getCode());
        bo.setParseValue("13800138000");
        bo.setProvinceCode("110000");
        bo.setProvinceName("北京市");
        
        when(customerAddressParseInfoRepo.queryUserAddressInfo(anyString(), anyInt())).thenReturn(null);
        when(customerAddressParseInfoRepo.save(any(CustomerAddressParseInfo.class))).thenReturn(1);
        
        // 执行方法
        customerAddressParseService.saveOrUpdateUserAddressParseInfo(bo);

        // 验证结果
        verify(customerAddressParseInfoRepo, times(1)).deleteAddressParseInfo(anyString(), anyInt());
        verify(customerAddressParseInfoRepo, times(1)).save(any(CustomerAddressParseInfo.class));
    }

    @Test
    public void testSaveOrUpdateUserAddressParseInfo_ExistingRecord_SameContent_ShouldNotSave() {
        // 准备数据
        CustomerAddressParseInfoBo bo = new CustomerAddressParseInfoBo();
        bo.setUid(uid);
        bo.setParseType(CustomerParseAddressTypeEnum.MOBILE.getCode());
        bo.setParseValue("13800138000");
        bo.setProvinceCode("110000");
        bo.setProvinceName("北京市");
        
        CustomerAddressParseInfo existing = new CustomerAddressParseInfo();
        BeanUtils.copyProperties(bo, existing);
        existing.setId(1L);
        
        when(customerAddressParseInfoRepo.queryUserAddressInfo(anyString(), anyInt())).thenReturn(existing);
        
        // 执行方法
        customerAddressParseService.saveOrUpdateUserAddressParseInfo(bo);

        // 验证结果
        verify(customerAddressParseInfoRepo, never()).save(any(CustomerAddressParseInfo.class));
    }

    @Test
    public void testGetIdCardAddressCity_ValidCustomerWithAddress_ShouldReturnCity() {
        // 准备数据
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid(uid);
        customer.setIdentificationAddress("北京市朝阳区");
        
        DistrictCodeResp districtResp = new DistrictCodeResp();
        districtResp.setCity("北京市");
        
        when(customerMainService.findCustomerByUid(anyString())).thenReturn(customer);
        when(districtCodeService.getIdAddressDivisionCode(any())).thenReturn(districtResp);
        
        // 执行方法
        String result = customerAddressParseService.getIdCardAddressCity(uid);

        // 验证结果
        assertEquals("北京市", result);
    }

    @Test
    public void testGetIdCardAddressCity_NullCustomer_ShouldReturnNull() {
        // 准备数据
        when(customerMainService.findCustomerByUid(anyString())).thenReturn(null);
        
        // 执行方法
        String result = customerAddressParseService.getIdCardAddressCity(uid);

        // 验证结果
        assertNull(result);
    }

    @Test
    public void testGetIdCardAddressCity_EmptyAddress_ShouldReturnNull() {
        // 准备数据
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid(uid);
        customer.setIdentificationAddress("");
        
        when(customerMainService.findCustomerByUid(anyString())).thenReturn(customer);
        
        // 执行方法
        String result = customerAddressParseService.getIdCardAddressCity(uid);

        // 验证结果
        assertNull(result);
    }

    // 辅助方法：通过反射设置私有字段
    private void setField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field: " + fieldName, e);
        }
    }
}
