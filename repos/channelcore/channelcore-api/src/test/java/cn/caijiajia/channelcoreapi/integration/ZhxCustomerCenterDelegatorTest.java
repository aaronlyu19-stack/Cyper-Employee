package cn.caijiajia.channelcoreapi.integration;

import cn.caijiajia.channelcoreapi.constants.customer.HashType;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerHashBO;
import cn.caijiajia.channelcoreapi.integration.customercenter.impl.ZhxCustomerCenterDelegator;
import cn.caijiajia.customercenter.base.resp.CustomerHashDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 单元测试类：ZhxCustomerCenterDelegator
 *
 * @author liuchenglong
 * @date 2025-09-18 15:34
 */
@ExtendWith(MockitoExtension.class)
class ZhxCustomerCenterDelegatorTest {
    @InjectMocks
    private ZhxCustomerCenterDelegator delegator;

    @Mock
    private CustomerFeignClient customerFeignClient;

    /**
     * TC001: md5 为 null，应返回 null
     */
    @Test
    void testGetUserHashByMd5_md5IsNull() {
        assertNull(delegator.getUserHashByMd5(null, HashType.MOBILE_MD5));
    }

    /**
     * TC002: md5 为空字符串，应返回 null
     */
    @Test
    void testGetUserHashByMd5_md5IsEmpty() {
        assertNull(delegator.getUserHashByMd5("", HashType.MOBILE_MD5));
    }

    /**
     * TC003: Feign 返回 null，应返回 null
     */
    @Test
    void testGetUserHashByMd5_feignReturnsNull() {
        when(customerFeignClient.getUserHashByMd5(anyString(), anyString())).thenReturn(null);

        assertNull(delegator.getUserHashByMd5("abc", HashType.MOBILE_MD5));
    }

    /**
     * TC004: Feign 返回失败，应返回 null
     */
    @Test
    void testGetUserHashByMd5_feignReturnsFailure() {
        ResponseData<List<CustomerHashDto>> responseData = new ResponseData<>();
        responseData.setCode(500);
        responseData.setMessage("error");
        when(customerFeignClient.getUserHashByMd5(anyString(), anyString())).thenReturn(responseData);

        assertNull(delegator.getUserHashByMd5("abc", HashType.MOBILE_MD5));
    }

    /**
     * TC005: Feign 返回空数据，应返回 null
     */
    @Test
    void testGetUserHashByMd5_feignReturnsEmptyData() {
        ResponseData<List<CustomerHashDto>> responseData = new ResponseData<>();
        responseData.setCode(200);
        responseData.setMessage("success");
        responseData.setData(Collections.emptyList());
        when(customerFeignClient.getUserHashByMd5(anyString(), anyString())).thenReturn(responseData);

        assertNull(delegator.getUserHashByMd5("abc", HashType.MOBILE_MD5));
    }

    /**
     * TC006: 所有数据无效，应返回 null
     */
    @Test
    void testGetUserHashByMd5_allDataInvalid() {
        CustomerHashDto dto1 = new CustomerHashDto();
        // 无效 UID
        dto1.setUid("jxd123");
        dto1.setUpdatedAt(new Date());

        CustomerHashDto dto2 = new CustomerHashDto();
        // 有效 UID
        dto2.setUid("abc");
        // 无效时间
        dto2.setUpdatedAt(null);

        List<CustomerHashDto> dataList = Arrays.asList(dto1, dto2);

        ResponseData<List<CustomerHashDto>> responseData = new ResponseData<>();
        responseData.setCode(200);
        responseData.setMessage("success");
        responseData.setData(dataList);

        when(customerFeignClient.getUserHashByMd5(anyString(), anyString())).thenReturn(responseData);

        assertNull(delegator.getUserHashByMd5("abc", HashType.MOBILE_MD5));
    }

    /**
     * TC007: 有一个有效数据，应返回该数据转换后的 BO
     */
    @Test
    void testGetUserHashByMd5_oneValidData() {
        CustomerHashDto validDto = new CustomerHashDto();
        validDto.setUid("validUid");
        validDto.setUpdatedAt(new Date());

        List<CustomerHashDto> dataList = Collections.singletonList(validDto);

        ResponseData<List<CustomerHashDto>> responseData = new ResponseData<>();
        responseData.setCode(200);
        responseData.setMessage("success");
        responseData.setData(dataList);

        when(customerFeignClient.getUserHashByMd5(anyString(), anyString())).thenReturn(responseData);


        CustomerHashBO result = delegator.getUserHashByMd5("abc", HashType.MOBILE_MD5);

        assertNotNull(result);
        assertEquals("validUid", result.getUid());
    }
}
