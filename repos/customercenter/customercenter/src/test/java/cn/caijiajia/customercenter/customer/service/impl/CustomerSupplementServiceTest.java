package cn.caijiajia.customercenter.customer.service.impl;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.configuration.ChannelProperties;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.req.CustomerSupplementDto;
import cn.caijiajia.customercenter.base.req.CustomerSupplementQueryReq;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerSupplementInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerSupplementInfoRepo;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.customercenter.customer.verify.CustomerSupplementVerify;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.*;

public class CustomerSupplementServiceTest extends BaseMockTest {

    @InjectMocks
    private CustomerSupplementService customerSupplementService;

    @Mock
    private ICustomerMainService customerMainService;

    @Mock
    private CustomerSupplementInfoRepo supplementInfoRepo;

    @Mock
    private CustomerSupplementVerify createSupplementVerify;

    @Mock
    private CommonConfigs commonConfigs;

    private CustomerSupplementDto supplementDto;
    private CustomerMainInfo customerMainInfo;
    private CustomerSupplementInfo supplementInfo;

    @Before
    public void setUp() {
        supplementDto = new CustomerSupplementDto();
        supplementDto.setUid("testUid");
        supplementDto.setBizSerial("testBizSerial");
        supplementDto.setType("testType");
        supplementDto.setChannel("testChannel");
        supplementDto.setSupplementInfo("testInfo");
        supplementDto.setTag("testTag");

        customerMainInfo = new CustomerMainInfo();
        customerMainInfo.setUid("testUid");
        customerMainInfo.setCustomerNo("testCustomerNo");

        supplementInfo = new CustomerSupplementInfo();
        supplementInfo.setId(1L);
        supplementInfo.setUid("testUid");
        supplementInfo.setBizSerial("testBizSerial");
        supplementInfo.setType("testType");
        supplementInfo.setChannel("testChannel");
        supplementInfo.setSupplementInfo("testInfo");
        supplementInfo.setTag("testTag");
    }

    @Test
    public void testSaveSupplementData_ValidData_ShouldSave() {
        // 准备数据
        when(customerMainService.findCustomerByUid(anyString())).thenReturn(customerMainInfo);
        doNothing().when(createSupplementVerify).createSupplementVerify(any(CustomerSupplementDto.class), any(CustomerMainInfo.class));
        when(commonConfigs.getChannelConvertMapper()).thenReturn(new HashMap<>());
        when(supplementInfoRepo.save(any(CustomerSupplementInfo.class))).thenReturn(1);

        // 执行方法
        customerSupplementService.saveSupplementData(supplementDto);

        // 验证结果
        verify(customerMainService, times(1)).findCustomerByUid(anyString());
        verify(createSupplementVerify, times(1)).createSupplementVerify(any(CustomerSupplementDto.class), any(CustomerMainInfo.class));
        verify(supplementInfoRepo, times(1)).save(any(CustomerSupplementInfo.class));
    }

    @Test
    public void testSaveSupplementData_NullChannel_ShouldNotIsolate() {
        // 准备数据
        supplementDto.setChannel(null);
        when(customerMainService.findCustomerByUid(anyString())).thenReturn(customerMainInfo);
        doNothing().when(createSupplementVerify).createSupplementVerify(any(CustomerSupplementDto.class), any(CustomerMainInfo.class));
        when(supplementInfoRepo.save(any(CustomerSupplementInfo.class))).thenReturn(1);

        // 执行方法
        customerSupplementService.saveSupplementData(supplementDto);

        // 验证结果
        verify(customerMainService, times(1)).findCustomerByUid(anyString());
        verify(createSupplementVerify, times(1)).createSupplementVerify(any(CustomerSupplementDto.class), any(CustomerMainInfo.class));
        verify(supplementInfoRepo, times(1)).save(any(CustomerSupplementInfo.class));
    }

    @Test
    public void testSaveSupplementData_ConfiguredChannel_ShouldCheckIsolation() {
        // 准备数据
        supplementDto.setChannel("HB");
        ChannelProperties channelProperties = new ChannelProperties();
        channelProperties.setNeedIsolation(true);
        
        Map<String, ChannelProperties> channelMapper = new HashMap<>();
        channelMapper.put("HB", channelProperties);
        
        when(customerMainService.findCustomerByUid(anyString())).thenReturn(customerMainInfo);
        doNothing().when(createSupplementVerify).createSupplementVerify(any(CustomerSupplementDto.class), any(CustomerMainInfo.class));
        when(commonConfigs.getChannelConvertMapper()).thenReturn(channelMapper);
        when(supplementInfoRepo.save(any(CustomerSupplementInfo.class))).thenReturn(1);

        // 执行方法
        customerSupplementService.saveSupplementData(supplementDto);

        // 验证结果
        verify(customerMainService, times(1)).findCustomerByUid(anyString());
        verify(createSupplementVerify, times(1)).createSupplementVerify(any(CustomerSupplementDto.class), any(CustomerMainInfo.class));
        verify(supplementInfoRepo, times(1)).save(any(CustomerSupplementInfo.class));
    }

    @Test
    public void testUpdateSupplementData_ExistingRecord_ShouldUpdate() {
        // 准备数据
        List<CustomerSupplementInfo> existingRecords = Arrays.asList(supplementInfo);
        when(supplementInfoRepo.findAllByCondition(any(Condition.class))).thenReturn(existingRecords);
        when(supplementInfoRepo.updateByPrimaryKeyHints(any(CustomerSupplementInfo.class), any(Hints.class))).thenReturn(1);

        // 执行方法
        customerSupplementService.updateSupplementData(supplementDto);

        // 验证结果
        verify(supplementInfoRepo, times(1)).findAllByCondition(any(Condition.class));
        verify(supplementInfoRepo, times(1)).updateByPrimaryKeyHints(any(CustomerSupplementInfo.class), any(Hints.class));
    }

    @Test(expected = CjjClientException.class)
    public void testUpdateSupplementData_NonExistingRecord_ShouldThrowException() {
        // 准备数据
        when(supplementInfoRepo.findAllByCondition(any(Condition.class))).thenReturn(new ArrayList<>());

        // 执行方法，期望抛出异常
        customerSupplementService.updateSupplementData(supplementDto);
    }

    @Test
    public void testQuerySupplementInfo_ByUidAndType_ShouldReturnResults() {
        // 准备数据
        String uid = "testUid";
        String type = "testType";
        List<CustomerSupplementInfo> results = Arrays.asList(supplementInfo);
        when(supplementInfoRepo.findAllByConditionHints(any(Condition.class), any(Hints.class))).thenReturn(results);

        // 执行方法
        List<CustomerSupplementInfo> result = customerSupplementService.querySupplementInfo(uid, type, null, null);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(supplementInfoRepo, times(1)).findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    @Test(expected = CjjClientException.class)
    public void testQuerySupplementInfo_EmptyUid_ShouldThrowException() {
        // 执行方法，期望抛出异常
        customerSupplementService.querySupplementInfo("", null, null, null);
    }

    @Test
    public void testQuerySupplementInfo_WithAllParameters_ShouldReturnResults() {
        // 准备数据
        String uid = "testUid";
        String type = "testType";
        String scene = "testScene";
        String secScene = "testSecScene";
        List<CustomerSupplementInfo> results = Arrays.asList(supplementInfo);
        when(supplementInfoRepo.findAllByConditionHints(any(Condition.class), any(Hints.class))).thenReturn(results);

        // 执行方法
        List<CustomerSupplementInfo> result = customerSupplementService.querySupplementInfo(uid, type, scene, secScene);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(supplementInfoRepo, times(1)).findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    @Test
    public void testQuerySupplementInfo_WithQueryReq_ShouldReturnResults() {
        // 准备数据
        CustomerSupplementQueryReq queryReq = new CustomerSupplementQueryReq();
        queryReq.setUid("testUid");
        queryReq.setBizSerial("testBizSerial");
        queryReq.setType("testType");
        queryReq.setScene("testScene");
        queryReq.setSecScene("testSecScene");
        
        List<CustomerSupplementInfo> results = Arrays.asList(supplementInfo);
        when(supplementInfoRepo.findAllByConditionHints(any(Condition.class), any(Hints.class))).thenReturn(results);

        // 执行方法
        List<CustomerSupplementInfo> result = customerSupplementService.querySupplementInfo(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(supplementInfoRepo, times(1)).findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    @Test(expected = CjjClientException.class)
    public void testQuerySupplementInfo_QueryReqWithEmptyUidAndBizSerial_ShouldThrowException() {
        // 准备数据
        CustomerSupplementQueryReq queryReq = new CustomerSupplementQueryReq();
        
        // 执行方法，期望抛出异常
        customerSupplementService.querySupplementInfo(queryReq);
    }

    @Test
    public void testQuerySupplementInfo_QueryReqWithOnlyBizSerial_ShouldReturnResults() {
        // 准备数据
        CustomerSupplementQueryReq queryReq = new CustomerSupplementQueryReq();
        queryReq.setBizSerial("testBizSerial");
        
        List<CustomerSupplementInfo> results = Arrays.asList(supplementInfo);
        when(supplementInfoRepo.findAllByConditionHints(any(Condition.class), any(Hints.class))).thenReturn(results);

        // 执行方法
        List<CustomerSupplementInfo> result = customerSupplementService.querySupplementInfo(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(supplementInfoRepo, times(1)).findAllByConditionHints(any(Condition.class), any(Hints.class));
    }
}
