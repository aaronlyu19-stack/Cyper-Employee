package cn.caijiajia.customercenter.customer.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.resp.customer.CustomerImageDto;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.imagedata.common.req.GeneralQueryImgInfo;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import com.google.common.collect.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;


import java.util.List;

/**
 * 功能: ImagedataService.queryCustomerImageInfo 方法的单元测试
 *
 * @author 刘豪
 * @date 2025/10/16
 */
class ImagedataServiceTest extends BaseMockTest {

    @InjectMocks
    private ImagedataService imagedataService;

    @Mock
    private ImagedataFeignClient imagedataFeignClient;

    @Mock
    private ThreadPoolTaskExecutor taskExecutorForQueryImage;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * TC1: 客户对象为 null，期望返回空列表
     */
    @Test
    public void testQueryCustomerImageInfo_CustomerIsNull_ReturnEmptyList() {
        List<CustomerImageDto> result = imagedataService.queryCustomerImageInfo(null, true, true);
        assertTrue(result.isEmpty());
    }

    /**
     * TC2: 客户正面照 ID 为 null，期望返回空列表
     */
    @Test
    public void testQueryCustomerImageInfo_CertificateFrontIdIsNull_ReturnEmptyList() {
        CustomerMainInfo customer = CustomerMainInfo.builder()
                .certificateBackId("back_id")
                .uid("test_uid")
                .build();
        List<CustomerImageDto> result = imagedataService.queryCustomerImageInfo(customer, true, true);
        assertTrue(result.isEmpty());
    }

    /**
     * TC3: 客户背面照 ID 为 null，期望返回空列表
     */
    @Test
    public void testQueryCustomerImageInfo_CertificateBackIdIsNull_ReturnEmptyList() {
        CustomerMainInfo customer = CustomerMainInfo.builder()
                .certificateFrontId("front_id")
                .uid("test_uid")
                .build();
        List<CustomerImageDto> result = imagedataService.queryCustomerImageInfo(customer, true, true);
        assertTrue(result.isEmpty());
    }

    /**
     * TC4: feign 返回 null，期望返回空列表
     */
    @Test
    public void testQueryCustomerImageInfo_FeignReturnsNull_ReturnEmptyList() {
        CustomerMainInfo customer = CustomerMainInfo.builder()
                .certificateFrontId("front_id")
                .certificateBackId("back_id")
                .uid("test_uid")
                .build();

        when(imagedataFeignClient.generalQueryImgInfo(any(GeneralQueryImgInfo.class))).thenReturn(null);

        List<CustomerImageDto> result = imagedataService.queryCustomerImageInfo(customer, true, true);
        assertTrue(result.isEmpty());

        verify(imagedataFeignClient).generalQueryImgInfo(any(GeneralQueryImgInfo.class));
    }

    /**
     * TC5: 正常流程，返回两个 Resp 对象，验证属性复制
     */
    @Test
    public void testQueryCustomerImageInfo_NormalCase_ReturnMappedDtos() {
        CustomerMainInfo customer = CustomerMainInfo.builder()
                .certificateFrontId("front_id")
                .certificateBackId("back_id")
                .uid("test_uid")
                .build();

        QueryImageInfoResp resp1 = new QueryImageInfoResp();
        resp1.setImgId("img_1");
        resp1.setFileId("file_1");

        QueryImageInfoResp resp2 = new QueryImageInfoResp();
        resp2.setImgId("img_2");
        resp2.setFileId("file_2");

        List<QueryImageInfoResp> responses = Lists.newArrayList(resp1, resp2);

        when(imagedataFeignClient.generalQueryImgInfo(any(GeneralQueryImgInfo.class))).thenReturn(responses);

        List<CustomerImageDto> result = imagedataService.queryCustomerImageInfo(customer, false, false);

        assertEquals(2, result.size());
        assertEquals("img_1", result.get(0).getImgId());
        assertEquals("file_1", result.get(0).getFileId());
        assertEquals("img_2", result.get(1).getImgId());
        assertEquals("file_2", result.get(1).getFileId());

        verify(imagedataFeignClient).generalQueryImgInfo(any(GeneralQueryImgInfo.class));
    }

    /**
     * TC6: queryScore=true, queryBase64=false，验证参数传递
     */
    @Test
    public void testQueryCustomerImageInfo_QueryScoreTrue_QueryBase64False_ParametersPassedCorrectly() {
        CustomerMainInfo customer = CustomerMainInfo.builder()
                .certificateFrontId("front_id")
                .certificateBackId("back_id")
                .uid("test_uid")
                .build();

        QueryImageInfoResp resp = new QueryImageInfoResp();
        resp.setFrontBrokenScore("0.9");
        resp.setBackOcrScore("0.8");

        when(imagedataFeignClient.generalQueryImgInfo(any(GeneralQueryImgInfo.class)))
                .thenAnswer(invocation -> {
                    GeneralQueryImgInfo arg = invocation.getArgument(0);
                    assertTrue(arg.isQueryScore());
                    assertFalse(arg.isQueryBase64());
                    return Lists.newArrayList(resp);
                });

        List<CustomerImageDto> result = imagedataService.queryCustomerImageInfo(customer, true, false);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("0.9", result.get(0).getFrontBrokenScore());
        assertEquals("0.8", result.get(0).getBackOcrScore());
    }

    /**
     * TC7: queryScore=false, queryBase64=true，验证参数传递
     */
    @Test
    public void testQueryCustomerImageInfo_QueryScoreFalse_QueryBase64True_ParametersPassedCorrectly() {
        CustomerMainInfo customer = CustomerMainInfo.builder()
                .certificateFrontId("front_id")
                .certificateBackId("back_id")
                .uid("test_uid")
                .build();

        QueryImageInfoResp resp = new QueryImageInfoResp();
        resp.setImgBase64("base64_data_here");

        when(imagedataFeignClient.generalQueryImgInfo(any(GeneralQueryImgInfo.class)))
                .thenAnswer(invocation -> {
                    GeneralQueryImgInfo arg = invocation.getArgument(0);
                    assertFalse(arg.isQueryScore());
                    assertTrue(arg.isQueryBase64());
                    return Lists.newArrayList(resp);
                });

        List<CustomerImageDto> result = imagedataService.queryCustomerImageInfo(customer, false, true);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("base64_data_here", result.get(0).getImgBase64());
    }
}
