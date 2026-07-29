package cn.caijiajia.customercenter.customer.job;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.customer.bo.ImageQueryConfig;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.imagedata.common.req.GeneralQueryImgInfo;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * CustomerImageFixJob 单元测试类
 */
public class CustomerImageFixJobTest extends BaseMockTest {

    // 被测对象
    @InjectMocks
    private CustomerImageFixJob customerImageFixJob;

    // Mock 对象
    @Mock
    private CustomerConfigs customerConfigs;

    @Mock
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Mock
    private ImagedataFeignClient imagedataFeignClient;

    @Mock
    private RedisOperationHelper redisOperationHelper;

    // Spy 对象用于验证私有方法调用
    @Spy
    @InjectMocks
    private CustomerImageFixJob spyCustomerImageFixJob;

    private ImageQueryConfig imageQueryConfig;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        imageQueryConfig = new ImageQueryConfig();
        imageQueryConfig.setJobClose(false); // 默认关闭为 false
        when(customerConfigs.getCustomerImageConfig()).thenReturn(imageQueryConfig);
        when(redisOperationHelper.get(anyString())).thenReturn(null);
    }

    /**
     * 测试用例 TC001: jobClose 为 true，任务直接返回成功
     */
    @Test
    public void testExecute_jobCloseTrue() {
        imageQueryConfig.setJobClose(true);
        String externalData = "{\"maxCustomerId\":1000,\"minId\":1}";
        JobResult result = customerImageFixJob.execute(externalData);
        assertEquals((Integer) JobCodeMessages.SUCCESS_CODE, (Integer) result.getCode());
        verify(customerMainInfoRepo, never()).findCustomerByImageQueryConfig(any());
    }

    /**
     * 测试用例 TC002: jobClose 为 false，客户列表为空
     */
    @Test
    public void testExecute_jobCloseFalse_customerListEmpty() {
        String externalData = "{\"maxCustomerId\":1000,\"minId\":1}";
        when(customerMainInfoRepo.findCustomerByImageQueryConfig(any())).thenReturn(new ArrayList<>());
        JobResult result = customerImageFixJob.execute(externalData);
        assertEquals((Integer) JobCodeMessages.SUCCESS_CODE, (Integer) result.getCode());
        verify(customerMainInfoRepo, times(1)).findCustomerByImageQueryConfig(any());
    }

    /**
     * 测试用例 TC003: jobClose 为 false，客户列表不为空，处理客户数据
     */
    @Test
    public void testExecute_jobCloseFalse_customerListNotEmpty() {
        String externalData = "{\"maxCustomerId\":1000,\"minId\":1}";

        // 构造客户列表
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid("testUid");
        customer.setId(1L);
        customer.setCertificateFrontId(null);
        customer.setCertificateBackId(null);
        List<CustomerMainInfo> customerList = new ArrayList<>();
        customerList.add(customer);

        when(customerMainInfoRepo.findCustomerByImageQueryConfig(any())).thenReturn(customerList);

        // Mock 影像查询结果 - 注意使用imgId而不是fileId
        QueryImageInfoResp frontResp = new QueryImageInfoResp();
        frontResp.setImgType("IDCARD_FRONT");
        frontResp.setImgId("frontImgId");  // 使用imgId

        QueryImageInfoResp backResp = new QueryImageInfoResp();
        backResp.setImgType("IDCARD_BACK");
        backResp.setImgId("backImgId");  // 使用imgId

        List<QueryImageInfoResp> imageRespList = new ArrayList<>();
        imageRespList.add(frontResp);
        imageRespList.add(backResp);

        when(imagedataFeignClient.generalQueryImgInfo(any(GeneralQueryImgInfo.class))).thenReturn(imageRespList);
        when(customerMainInfoRepo.update(any(CustomerMainInfo.class), any())).thenReturn(1);

        // 执行测试
        JobResult result = customerImageFixJob.execute(externalData);

        // 验证结果
        assertEquals((Integer) JobCodeMessages.SUCCESS_CODE, (Integer) result.getCode());
        verify(customerMainInfoRepo, times(1)).findCustomerByImageQueryConfig(any());
        verify(imagedataFeignClient, times(1)).generalQueryImgInfo(any(GeneralQueryImgInfo.class));
        verify(customerMainInfoRepo, times(1)).update(any(CustomerMainInfo.class), any());
    }

    /**
     * 测试用例 TC004: handleMigrationCustomer - 参数为 null
     */
    @Test
    public void testHandleMigrationCustomer_nullParameters() {
        // 测试 customerMainInfo 为 null
        customerImageFixJob.handleMigrationCustomer(null, imageQueryConfig);
        verify(imagedataFeignClient, never()).generalQueryImgInfo(any());

        // 测试 customerImageConfig 为 null
        CustomerMainInfo customer = new CustomerMainInfo();
        customerImageFixJob.handleMigrationCustomer(customer, null);
        verify(imagedataFeignClient, never()).generalQueryImgInfo(any());
    }

    /**
     * 测试用例 TC005: handleMigrationCustomer - skipImgId 为 false，正常处理
     */
    @Test
    public void testHandleMigrationCustomer_skipImgIdFalse() {
        // 准备测试数据
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid("testUid");
        customer.setId(1L);
        customer.setCertificateFrontId("oldFrontId");

        imageQueryConfig.setSkipImgId(false);
        imageQueryConfig.setImageType("idcard");

        // Mock 影像查询结果
        QueryImageInfoResp frontResp = new QueryImageInfoResp();
        frontResp.setImgType("IDCARD_FRONT");
        frontResp.setImgId("newFrontId_123");

        QueryImageInfoResp backResp = new QueryImageInfoResp();
        backResp.setImgType("IDCARD_BACK");
        backResp.setImgId("newBackId_456");

        List<QueryImageInfoResp> imageRespList = new ArrayList<>();
        imageRespList.add(frontResp);
        imageRespList.add(backResp);

        when(imagedataFeignClient.generalQueryImgInfo(any(GeneralQueryImgInfo.class))).thenReturn(imageRespList);
        when(customerMainInfoRepo.update(any(CustomerMainInfo.class), any())).thenReturn(1);

        // 执行测试
        customerImageFixJob.handleMigrationCustomer(customer, imageQueryConfig);

        // 验证调用
        verify(imagedataFeignClient, times(1)).generalQueryImgInfo(any(GeneralQueryImgInfo.class));
        verify(customerMainInfoRepo, times(1)).update(any(CustomerMainInfo.class), any());
    }

    /**
     * 测试用例 TC006: handleMigrationCustomer - skipImgId 为 true，已有人脸影像，跳过处理
     */
    @Test
    public void testHandleMigrationCustomer_skipFaceImageExists() {
        // 准备测试数据
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid("testUid");
        customer.setId(1L);
        customer.setFaceIds("face_123_456"); // 已包含 "_"

        imageQueryConfig.setSkipImgId(true);
        imageQueryConfig.setImageType("face");

        // 执行测试
        customerImageFixJob.handleMigrationCustomer(customer, imageQueryConfig);

        // 验证不调用影像查询
        verify(imagedataFeignClient, never()).generalQueryImgInfo(any());
        verify(customerMainInfoRepo, never()).update(any(), any());
    }

    /**
     * 测试用例 TC007: handleMigrationCustomer - skipImgId 为 true，已有身份证影像，跳过处理
     */
    @Test
    public void testHandleMigrationCustomer_skipIdcardImageExists() {
        // 准备测试数据
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid("testUid");
        customer.setId(1L);
        customer.setCertificateFrontId("idcard_front_123"); // 已包含 "_"

        imageQueryConfig.setSkipImgId(true);
        imageQueryConfig.setImageType("idcard");

        // 执行测试
        customerImageFixJob.handleMigrationCustomer(customer, imageQueryConfig);

        // 验证不调用影像查询
        verify(imagedataFeignClient, never()).generalQueryImgInfo(any());
        verify(customerMainInfoRepo, never()).update(any(), any());
    }

    /**
     * 测试用例 TC008: handleMigrationCustomer - skipImgId 为 true，人脸影像不存在，继续处理
     */
    @Test
    public void testHandleMigrationCustomer_skipFaceImageNotExists() {
        // 准备测试数据
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid("testUid");
        customer.setId(1L);
        customer.setFaceIds(null); // 没有人脸影像

        imageQueryConfig.setSkipImgId(true);
        imageQueryConfig.setImageType("face");

        // Mock 影像查询结果
        QueryImageInfoResp faceResp = new QueryImageInfoResp();
        faceResp.setImgType("FACE01");
        faceResp.setFileId("faceFileId_123");

        List<QueryImageInfoResp> imageRespList = new ArrayList<>();
        imageRespList.add(faceResp);

        when(imagedataFeignClient.generalQueryImgInfo(any(GeneralQueryImgInfo.class))).thenReturn(imageRespList);
        when(customerMainInfoRepo.update(any(CustomerMainInfo.class), any())).thenReturn(1);

        // 执行测试
        customerImageFixJob.handleMigrationCustomer(customer, imageQueryConfig);

        // 验证调用了影像查询
        verify(imagedataFeignClient, times(1)).generalQueryImgInfo(any(GeneralQueryImgInfo.class));
        verify(customerMainInfoRepo, times(1)).update(any(CustomerMainInfo.class), any());
    }

    /**
     * 测试用例 TC009: handleMigrationCustomer - skipImgId 为 true，人脸影像不包含下划线，继续处理
     */
    @Test
    public void testHandleMigrationCustomer_skipFaceImageNoUnderscore() {
        // 准备测试数据
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid("testUid");
        customer.setId(1L);
        customer.setFaceIds("oldFaceId"); // 不包含 "_"

        imageQueryConfig.setSkipImgId(true);
        imageQueryConfig.setImageType("face");

        // Mock 影像查询结果
        QueryImageInfoResp faceResp = new QueryImageInfoResp();
        faceResp.setImgType("FACE01");
        faceResp.setFileId("faceFileId_123");

        List<QueryImageInfoResp> imageRespList = new ArrayList<>();
        imageRespList.add(faceResp);

        when(imagedataFeignClient.generalQueryImgInfo(any(GeneralQueryImgInfo.class))).thenReturn(imageRespList);
        when(customerMainInfoRepo.update(any(CustomerMainInfo.class), any())).thenReturn(1);

        // 执行测试
        customerImageFixJob.handleMigrationCustomer(customer, imageQueryConfig);

        // 验证调用了影像查询
        verify(imagedataFeignClient, times(1)).generalQueryImgInfo(any(GeneralQueryImgInfo.class));
        verify(customerMainInfoRepo, times(1)).update(any(CustomerMainInfo.class), any());
    }

    /**
     * 测试用例 TC010: handleMigrationCustomer - skipImgId 为 true，imageType 为 null，继续处理
     */
    @Test
    public void testHandleMigrationCustomer_skipImageTypeNull() {
        // 准备测试数据
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid("testUid");
        customer.setId(1L);

        imageQueryConfig.setSkipImgId(true);
        imageQueryConfig.setImageType(null); // imageType 为 null

        // Mock 影像查询结果
        when(imagedataFeignClient.generalQueryImgInfo(any(GeneralQueryImgInfo.class))).thenReturn(new ArrayList<>());

        // 执行测试
        customerImageFixJob.handleMigrationCustomer(customer, imageQueryConfig);

        // 验证调用了影像查询（因为 imageType 为 null，不会跳过）
        verify(imagedataFeignClient, times(1)).generalQueryImgInfo(any(GeneralQueryImgInfo.class));
    }

    /**
     * 测试用例 TC011: handleMigrationCustomer - 影像信息查询返回空，不更新
     */
    @Test
    public void testHandleMigrationCustomer_imageInfoEmpty() {
        // 准备测试数据
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid("testUid");
        customer.setId(1L);

        imageQueryConfig.setSkipImgId(false);
        imageQueryConfig.setImageType("idcard");

        // Mock 影像查询结果为空
        when(imagedataFeignClient.generalQueryImgInfo(any(GeneralQueryImgInfo.class))).thenReturn(new ArrayList<>());

        // 执行测试
        customerImageFixJob.handleMigrationCustomer(customer, imageQueryConfig);

        // 验证调用了影像查询，但不更新数据库
        verify(imagedataFeignClient, times(1)).generalQueryImgInfo(any(GeneralQueryImgInfo.class));
        verify(customerMainInfoRepo, never()).update(any(), any());
    }

    /**
     * 测试用例 TC012: handleMigrationCustomer - 更新时抛出异常
     */
    @Test
    public void testHandleMigrationCustomer_updateException() {
        // 准备测试数据
        CustomerMainInfo customer = new CustomerMainInfo();
        customer.setUid("testUid");
        customer.setId(1L);

        imageQueryConfig.setSkipImgId(false);
        imageQueryConfig.setImageType("idcard");

        // Mock 影像查询结果
        QueryImageInfoResp frontResp = new QueryImageInfoResp();
        frontResp.setImgType("IDCARD_FRONT");
        frontResp.setImgId("frontImgId");

        QueryImageInfoResp backResp = new QueryImageInfoResp();
        backResp.setImgType("IDCARD_BACK");
        backResp.setImgId("backImgId");

        List<QueryImageInfoResp> imageRespList = new ArrayList<>();
        imageRespList.add(frontResp);
        imageRespList.add(backResp);

        when(imagedataFeignClient.generalQueryImgInfo(any(GeneralQueryImgInfo.class))).thenReturn(imageRespList);
        when(customerMainInfoRepo.update(any(CustomerMainInfo.class), any())).thenThrow(new RuntimeException("Database error"));

        // 执行测试 - 不应该抛出异常（异常会被捕获和日志记录）
        try {
            customerImageFixJob.handleMigrationCustomer(customer, imageQueryConfig);
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }

        // 验证调用
        verify(imagedataFeignClient, times(1)).generalQueryImgInfo(any(GeneralQueryImgInfo.class));
        verify(customerMainInfoRepo, times(1)).update(any(CustomerMainInfo.class), any());
    }
}
