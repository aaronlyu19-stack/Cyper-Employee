package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.customercenter.base.po.CustomerTemplate;
import cn.caijiajia.customercenter.base.po.SystemConfig;
import cn.caijiajia.customercenter.base.repository.CustomerTemplateRepository;
import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.operation.bo.SysConfBo;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.customercenter.operation.convert.CustomerTemplateConvert;
import cn.caijiajia.customercenter.operation.convert.SystemConfigConvert;
import cn.caijiajia.customercenter.operation.enums.ApprovalStatusEnum;
import cn.caijiajia.customercenter.operation.enums.ApprovalTypeEnum;
import cn.caijiajia.customercenter.operation.enums.OperationTypeEnum;
import cn.caijiajia.customercenter.operation.po.ApprovalLog;
import cn.caijiajia.customercenter.operation.po.UserOperationLog;
import cn.caijiajia.customercenter.operation.repository.UserOperationLogRepository;
import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.customeroperation.common.req.CustomerCenterTemplateReq;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateQueryReq;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateReq;
import cn.caijiajia.customeroperation.common.req.GetCardPhotosReq;
import cn.caijiajia.customeroperation.common.req.SystemConfigReq;
import cn.caijiajia.customeroperation.common.resp.CardPhotosResp;
import cn.caijiajia.customeroperation.common.resp.base.CardPhotoPageInfo;
import cn.caijiajia.customeroperation.common.resp.base.CustomerPageInfo;
import cn.caijiajia.customeroperation.common.vo.ApprovalLogVo;
import cn.caijiajia.customeroperation.common.vo.CustomerCenterTemplateVo;
import cn.caijiajia.customeroperation.common.vo.CustomerTemplateVo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.imagedata.common.resp.IdcardImageResp;
import cn.caijiajia.imagedata.common.resp.PageInfo;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * 单测
 *
 * @author 张能华
 * @date 2025/3/31 11:48
 */
public class CustomerTemplateServiceTest {

    private MockMvc mockMvc;

    @Mock
    private UserOperationLogRepository userOperationLogRepository;

    @Mock
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Mock
    private ImagedataFeignClient imagedataFeignClient;

    @Mock
    private UserOperationLogService userOperationLogService;

    @Mock
    private OssService aliOssService;

    @Mock
    private CustomerCenterOperationConfigs configs;

    @Mock
    private CustomerTemplateRepository customerTemplateRepository;

    @Mock
    private CustomerTemplateConvert customerTemplateConvert;

    @Mock
    private SystemConfigConvert systemConfigConvert;

    @Mock
    private ApprovalLogService approvalLogService;

    @Mock
    private SystemConfigService systemConfigService;

    @Mock
    private RedisOperationHelper redisOperationHelper;

    @InjectMocks
    private CustomerTemplateService customerTemplateService;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(customerTemplateService).build();
        ParameterThreadLocal.setUid("testUid");
        ParameterThreadLocal.setName("testName");
    }

    @Test(expected = CjjClientException.class)
    public void getIdCardPhotos_InvalidUserOrParams_ThrowsException() {
        GetCardPhotosReq req = new GetCardPhotosReq();
        ParameterThreadLocal.setUid(null);
        customerTemplateService.getIdCardPhotos(req);
    }

    @Test(expected = CjjClientException.class)
    public void getIdCardPhotos_QueryLimitExceeded_ThrowsException() {
        GetCardPhotosReq req = new GetCardPhotosReq();
        when(userOperationLogRepository.queryUserOperationLogDistinctUid(any())).thenReturn(Arrays.asList(new UserOperationLog()));
        when(configs.getIdCardQueryList()).thenReturn(Collections.singletonMap(CodeEnum.CUSTOMER_CARD_PHOTO_QUERY_LIMIT.name(), 1));

        customerTemplateService.getIdCardPhotos(req);
    }

    @Test(expected = CjjClientException.class)
    public void getIdCardPhotos_CustomerMainInfoNotFound_ThrowsException() {
        GetCardPhotosReq req = new GetCardPhotosReq();
        when(userOperationLogRepository.queryUserOperationLogDistinctUid(any())).thenReturn(Collections.emptyList());
        when(customerMainInfoRepo.findCustomerMainInfo(any())).thenReturn(null);

        customerTemplateService.getIdCardPhotos(req);
    }

    @Test(expected = CjjClientException.class)
    public void getIdCardPhotos_IdCardPhotosNotFound_ThrowsException() {
        GetCardPhotosReq req = new GetCardPhotosReq();
        when(userOperationLogRepository.queryUserOperationLogDistinctUid(any())).thenReturn(Collections.emptyList());
        CustomerMainInfo customerMainInfo = new CustomerMainInfo();
        when(customerMainInfoRepo.findCustomerMainInfo(any())).thenReturn(customerMainInfo);
        when(imagedataFeignClient.getIdCardPhotosPage(anyString(), anyInt(), anyInt())).thenReturn(new PageInfo<>(Collections.emptyList()));

        customerTemplateService.getIdCardPhotos(req);
    }

    @Test
    public void getIdCardPhotos_Success() throws IOException {
        GetCardPhotosReq req = new GetCardPhotosReq();
        req.setCustomerNo("12345");
        req.setUid("testUid");
        req.setIdCardNo("1234567890");
        req.setCurrentPage(1);
        req.setPageSize(10);

        when(userOperationLogRepository.queryUserOperationLogDistinctUid(any())).thenReturn(Collections.emptyList());
        when(configs.getIdCardQueryList()).thenReturn(Collections.singletonMap(CodeEnum.CUSTOMER_CARD_PHOTO_QUERY_LIMIT.name(), 10));
        CustomerMainInfo customerMainInfo = new CustomerMainInfo();
        when(customerMainInfoRepo.findCustomerMainInfo(any())).thenReturn(customerMainInfo);

        List<IdcardImageResp> idcardImageResps = new ArrayList<>();
        IdcardImageResp idcardImageResp = new IdcardImageResp();
        idcardImageResp.setId(1L);
        idcardImageResp.setUid("testUid");
        idcardImageResp.setEvent("testEvent");
        idcardImageResp.setUploadTime(new Date());
        idcardImageResp.setIdcardFront("front.jpg");
        idcardImageResp.setIdcardBack("back.jpg");
        idcardImageResp.setIdcardFrontFolderName("frontFolder");
        idcardImageResp.setIdcardBackFolderName("backFolder");
        idcardImageResps.add(idcardImageResp);

        PageInfo<IdcardImageResp> pageInfo = new PageInfo<>();
        pageInfo.setList(idcardImageResps);
        when(imagedataFeignClient.getIdCardPhotosPage(any(), any(), any())).thenReturn(pageInfo);

        byte[] imageBytes = "testImage".getBytes();
        InputStream inputStream = new ByteArrayInputStream(imageBytes);
        when(aliOssService.downloadFile(any(),any(),any())).thenReturn(inputStream);

        CardPhotoPageInfo<CardPhotosResp> result = customerTemplateService.getIdCardPhotos(req);
        assertNotNull(result);
        assertEquals(1, result.getDataList().size());
        CardPhotosResp cardPhotosResp = result.getDataList().get(0);
    }

    @Test
    public void getUserOperationLogsForToday_Success() {
        when(userOperationLogRepository.queryUserOperationLogDistinctUid(any())).thenReturn(Collections.singletonList(new UserOperationLog()));

        List<UserOperationLog> result = customerTemplateService.getUserOperationLogsForToday();
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void isQueryLimitExceeded_LimitExceeded_ReturnsTrue() {
        List<UserOperationLog> queryLogs = new ArrayList<>();
        for (int i = 0; i < 11; i++) {
            queryLogs.add(new UserOperationLog());
        }
        when(configs.getIdCardQueryList()).thenReturn(Collections.singletonMap(CodeEnum.CUSTOMER_CARD_PHOTO_QUERY_LIMIT.name(), 10));

        boolean result = customerTemplateService.isQueryLimitExceeded(queryLogs);
        assertTrue(result);
    }

    @Test
    public void isQueryLimitExceeded_LimitNotExceeded_ReturnsFalse() {
        List<UserOperationLog> queryLogs = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            queryLogs.add(new UserOperationLog());
        }
        when(configs.getIdCardQueryList()).thenReturn(Collections.singletonMap(CodeEnum.CUSTOMER_CARD_PHOTO_QUERY_LIMIT.name(), 10));

        boolean result = customerTemplateService.isQueryLimitExceeded(queryLogs);
        assertFalse(result);
    }

    @Test
    public void buildCardPhotosResps_Success() {
        List<IdcardImageResp> idcardImageResps = new ArrayList<>();
        IdcardImageResp idcardImageResp = new IdcardImageResp();
        idcardImageResp.setId(1L);
        idcardImageResp.setUid("testUid");
        idcardImageResp.setEvent("testEvent");
        idcardImageResp.setUploadTime(new Date());
        idcardImageResp.setIdcardFront("front.jpg");
        idcardImageResp.setIdcardBack("back.jpg");
        idcardImageResp.setIdcardFrontFolderName("frontFolder");
        idcardImageResp.setIdcardBackFolderName("backFolder");
        idcardImageResps.add(idcardImageResp);

        PageInfo<IdcardImageResp> pageInfo = new PageInfo<>(idcardImageResps);
        byte[] imageBytes = "testImage".getBytes();
        InputStream inputStream = new ByteArrayInputStream(imageBytes);
        when(aliOssService.downloadFile(anyString(), anyString(), anyString())).thenReturn(inputStream);

        List<CardPhotosResp> result = customerTemplateService.buildCardPhotosResp(pageInfo);
        assertNotNull(result);
        assertEquals(1, result.size());
        CardPhotosResp cardPhotosResp = result.get(0);
    }

    @Test
    public void createUserOperationLog_Success() {
        CustomerMainInfo customerMainInfos = new CustomerMainInfo();
        customerMainInfos.setUid("testUid");
        customerMainInfos.setCustomerNo("12345");

        List<CardPhotosResp> cardPhotosResps = new ArrayList<>();
        CardPhotosResp cardPhotosResp = new CardPhotosResp();
        cardPhotosResp.setId(1l);
        cardPhotosResp.setUid("testUid");
        cardPhotosResp.setEvent("testEvent");
        cardPhotosResp.setUploadTime(new Date());
        cardPhotosResp.setFrontImageBase64("frontBase64");
        cardPhotosResp.setBackImageBase64("backBase64");
        cardPhotosResps.add(cardPhotosResp);

        GetCardPhotosReq cardPhotosReq = new GetCardPhotosReq();
        cardPhotosReq.setCustomerNo("12345");
        cardPhotosReq.setUid("testUid");
        cardPhotosReq.setIdCardNo("1234567890");
        cardPhotosReq.setCurrentPage(1);
        cardPhotosReq.setPageSize(10);

        doNothing().when(userOperationLogService).createUserOperationLog(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());

        customerTemplateService.createUserOperationLog(customerMainInfos, cardPhotosResps, cardPhotosReq);

        // 业务代码会创建只包含 id, uid, uploadTime, event 的 mask 对象
        List<CardPhotosResp> expectedMaskList = new ArrayList<>();
        CardPhotosResp expectedMask = CardPhotosResp.builder()
                .id(1L)
                .uid("testUid")
                .uploadTime(cardPhotosResp.getUploadTime())
                .event("testEvent")
                .build();
        expectedMaskList.add(expectedMask);

        verify(userOperationLogService, times(1)).createUserOperationLog(
                eq("testUid"),
                eq("12345"),
                eq(OperationTypeEnum.QUERY.name()),
                eq("ID_CARD"),
                eq(JSON.toJSONString(expectedMaskList)),
                anyString() // cardPhotosReq 会被修改 idCardNo，使用 anyString()
        );
    }

    @Test
    public void buildCardPhotoPageInfo_Success() {
        List<CardPhotosResp> cardPhotosResps = new ArrayList<>();
        CardPhotosResp cardPhotosResp = new CardPhotosResp();
        cardPhotosResp.setId(1l);
        cardPhotosResp.setUid("testUid");
        cardPhotosResp.setEvent("testEvent");
        cardPhotosResp.setUploadTime(new Date());
        cardPhotosResp.setFrontImageBase64("frontBase64");
        cardPhotosResp.setBackImageBase64("backBase64");
        cardPhotosResps.add(cardPhotosResp);

        List<IdcardImageResp> idcardImageResps = new ArrayList<>();
        IdcardImageResp idcardImageResp = new IdcardImageResp();
        idcardImageResp.setId(1L);
        idcardImageResp.setUid("testUid");
        idcardImageResp.setEvent("testEvent");
        idcardImageResp.setUploadTime(new Date());
        idcardImageResp.setIdcardFront("front.jpg");
        idcardImageResp.setIdcardBack("back.jpg");
        idcardImageResp.setIdcardFrontFolderName("frontFolder");
        idcardImageResp.setIdcardBackFolderName("backFolder");
        idcardImageResps.add(idcardImageResp);

        PageInfo<IdcardImageResp> pageInfo = new PageInfo<>(idcardImageResps);
        pageInfo.setTotal(1);

        List<UserOperationLog> queryLogs = new ArrayList<>();
        queryLogs.add(UserOperationLog.builder().uid("testUid").build());

        // Mock userOperationLogRepository to return queryLogs
        when(userOperationLogRepository.queryUserOperationLogDistinctUid(any(UserOperationLog.class)))
            .thenReturn(queryLogs);

        CardPhotoPageInfo<CardPhotosResp> result = customerTemplateService.buildCardPhotoPageInfo(cardPhotosResps, pageInfo);
        assertNotNull(result);
        assertEquals(1, result.getDataList().size());
        assertEquals(Integer.valueOf(1), result.getQueryCount());
    }

    @Test
    public void loadImageByOss_Success() throws IOException {
        String idCardFront = "front.jpg";
        String idCardFrontFolderName = "frontFolder";
        byte[] imageBytes = "testImage".getBytes();
        InputStream inputStream = new ByteArrayInputStream(imageBytes);
        when(aliOssService.downloadFile(anyString(), anyString(), anyString())).thenReturn(inputStream);

        String result = customerTemplateService.loadImageByOss(idCardFront, idCardFrontFolderName,"123");
    }

    @Test
    public void readInputStreamToByteArray_Success() throws IOException {
        byte[] expectedBytes = "testImage".getBytes();
        InputStream inputStream = new ByteArrayInputStream(expectedBytes);

        byte[] result = customerTemplateService.readInputStreamToByteArray(inputStream);
        assertNotNull(result);
        assertArrayEquals(expectedBytes, result);
    }

    // ======================== 补充的测试方法 ========================

    /**
     * 测试创建客户信息模板 - 成功情况
     */
    @Test
    public void createCustomerTemplate_Success() {
        CustomerTemplateReq req = new CustomerTemplateReq();
        req.setCode("TEST_CODE");
        req.setTemplateType("TEST_TYPE");
        req.setName("测试模板");
        req.setReportType("CREDIT"); // 使用合法的 reportType
        req.setEnumDataRequired(false);

        when(customerTemplateRepository.existCustomerTemplateByCodeAndType(anyString(), anyString()))
                .thenReturn(false);
        doNothing().when(customerTemplateRepository).createCustomerTemplate(any(CustomerTemplateReq.class));

        customerTemplateService.createCustomerTemplate(req);

        verify(customerTemplateRepository, times(1)).createCustomerTemplate(req);
    }

    /**
     * 测试创建客户信息模板 - 模板代码已存在
     */
    @Test(expected = CjjClientException.class)
    public void createCustomerTemplate_CodeExists_ThrowsException() {
        CustomerTemplateReq req = new CustomerTemplateReq();
        req.setCode("EXISTING_CODE");
        req.setTemplateType("TEST_TYPE");

        when(customerTemplateRepository.existCustomerTemplateByCodeAndType(anyString(), anyString()))
                .thenReturn(true);

        customerTemplateService.createCustomerTemplate(req);
    }

    /**
     * 测试创建客户信息模板 - 包含枚举数据
     */
    @Test
    public void createCustomerTemplate_WithEnumData_Success() {
        CustomerTemplateReq req = new CustomerTemplateReq();
        req.setCode("TEST_CODE");
        req.setTemplateType("TEST_TYPE");
        req.setEnumDataRequired(true);
        req.setEnumDatas(Collections.singletonList(new SystemConfigReq()));

        when(customerTemplateRepository.existCustomerTemplateByCodeAndType(anyString(), anyString()))
                .thenReturn(false);
        doNothing().when(customerTemplateRepository).createCustomerTemplate(any(CustomerTemplateReq.class));

        customerTemplateService.createCustomerTemplate(req);

        verify(customerTemplateRepository, times(1)).createCustomerTemplate(req);
    }

    /**
     * 测试查询客户信息模板 - 成功情况
     */
    @Test
    public void queryTemplates_Success() {
        CustomerTemplateQueryReq req = new CustomerTemplateQueryReq();
        req.setTemplateType("TEST_TYPE");
        req.setCurrentPage(1);
        req.setPageSize(10);

        List<CustomerTemplate> templateList = new ArrayList<>();
        CustomerTemplate template = new CustomerTemplate();
        template.setId(1L);
        template.setCode("TEST_CODE");
        template.setTemplateType("TEST_TYPE");
        template.setName("测试模板");
        template.setEnumDataRequired(false);
        templateList.add(template);

        when(customerTemplateRepository.queryTemplateByCondition(any(Condition.class)))
                .thenReturn(templateList);
        when(customerTemplateRepository.countTemplateTypeByCondition(any(CustomerTemplateQueryReq.class)))
                .thenReturn(1L);

        List<CustomerTemplateVo> templateVoList = new ArrayList<>();
        CustomerTemplateVo templateVo = new CustomerTemplateVo();
        templateVo.setCode("TEST_CODE");
        templateVoList.add(templateVo);
        when(customerTemplateConvert.convertCustomerTemplateVosList(anyList()))
                .thenReturn(templateVoList);

        CustomerTemplate convertedTemplate = new CustomerTemplate();
        when(customerTemplateConvert.convertCustomerTemplateFromQuery(any(CustomerTemplateQueryReq.class)))
                .thenReturn(convertedTemplate);
        when(approvalLogService.getApprovalLogs(any(CustomerTemplate.class), anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        CustomerPageInfo<CustomerTemplateVo> result = customerTemplateService.queryTemplates(req);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getDataList().size());
        verify(customerTemplateRepository, times(1)).queryTemplateByCondition(any(Condition.class));
    }

    /**
     * 测试查询客户信息模板 - 空结果
     */
    @Test
    public void queryTemplates_EmptyResult() {
        CustomerTemplateQueryReq req = new CustomerTemplateQueryReq();
        req.setCurrentPage(1);
        req.setPageSize(10);

        when(customerTemplateRepository.queryTemplateByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());
        when(customerTemplateRepository.countTemplateTypeByCondition(any(CustomerTemplateQueryReq.class)))
                .thenReturn(0L);
        when(customerTemplateConvert.convertCustomerTemplateVosList(anyList()))
                .thenReturn(Collections.emptyList());
        when(customerTemplateConvert.convertCustomerTemplateFromQuery(any(CustomerTemplateQueryReq.class)))
                .thenReturn(new CustomerTemplate());
        when(approvalLogService.getApprovalLogs(any(CustomerTemplate.class), anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        CustomerPageInfo<CustomerTemplateVo> result = customerTemplateService.queryTemplates(req);

        assertNotNull(result);
        assertEquals(0, result.getTotal());
        assertEquals(0, result.getDataList().size());
    }

    /**
     * 测试构建模板查询条件 - 所有条件都设置
     */
    @Test
    public void buildTemplateCondition_AllConditions_Success() {
        CustomerTemplateQueryReq req = new CustomerTemplateQueryReq();
        req.setId(1L);
        req.setTemplateType("TEST_TYPE");
        req.setCode("TEST_CODE");
        req.setName("测试名称");
        req.setStartTime(new Date());
        req.setEndTime(new Date());
        req.setMaintenanceDepartment("IT");
        req.setChannelDiff(true);
        req.setCustomerNoUnique(true);
        req.setEnumDataRequired(true);

        Condition<CustomerTemplate> result = customerTemplateService.buildTemplateCondition(req);

        assertNotNull(result);
    }

    /**
     * 测试构建模板查询条件 - 部分条件
     */
    @Test
    public void buildTemplateCondition_PartialConditions_Success() {
        CustomerTemplateQueryReq req = new CustomerTemplateQueryReq();
        req.setTemplateType("TEST_TYPE");
        req.setCode("TEST_CODE");

        Condition<CustomerTemplate> result = customerTemplateService.buildTemplateCondition(req);

        assertNotNull(result);
    }

    /**
     * 测试构建模板查询条件 - 无条件
     */
    @Test
    public void buildTemplateCondition_NoConditions_Success() {
        CustomerTemplateQueryReq req = new CustomerTemplateQueryReq();

        Condition<CustomerTemplate> result = customerTemplateService.buildTemplateCondition(req);

        assertNotNull(result);
    }

    /**
     * 测试更新客户信息模板 - 成功情况
     */
    @Test
    public void updateCustomerTemplate_Success() {
        CustomerTemplateReq req = new CustomerTemplateReq();
        req.setCode("TEST_CODE");
        req.setTemplateType("TEST_TYPE");
        req.setName("更新后的模板");
        req.setEnumDataRequired(false);

        CustomerTemplate existingTemplate = new CustomerTemplate();
        existingTemplate.setCode("TEST_CODE");
        existingTemplate.setTemplateType("TEST_TYPE");

        when(customerTemplateRepository.getCustomerTemplate(any(CustomerTemplateReq.class)))
                .thenReturn(existingTemplate);
        when(approvalLogService.getApprovalLogs(any(CustomerTemplate.class), anyString(), isNull()))
                .thenReturn(Collections.emptyList());

        CustomerTemplateReq beforeReq = new CustomerTemplateReq();
        when(customerTemplateConvert.convertCustomerTemplateReq(any(CustomerTemplate.class)))
                .thenReturn(beforeReq);
        when(systemConfigService.getSystemConfigReq(anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        ApprovalLog approvalLog = new ApprovalLog();
        approvalLog.setApprovalNo("APPROVAL_001");
        approvalLog.setCreatedBy("testUser");
        when(approvalLogService.createTemplateApprovalLog(anyString(), any(CustomerTemplateReq.class)))
                .thenReturn(approvalLog);

        ApprovalLogVo approvalLogVo = new ApprovalLogVo();
        SysConfBo sysConfBo = SysConfBo.builder()
                .host("http://test.com")
                .bpmUrl("http://test.com/bpm")
                .localVpc(true)
                .build();
        when(customerTemplateConvert.convertApprovalLogVo(any(ApprovalLog.class), any(SysConfBo.class)))
                .thenReturn(approvalLogVo);

        Map<String, SysConfBo> systemHostConfigs = new HashMap<>();
        systemHostConfigs.put(ParameterThreadLocal.getTenantCode(), sysConfBo);
        when(configs.getSystemHostConfigs()).thenReturn(systemHostConfigs);
        when(configs.getApprovalPassConfig()).thenReturn(0);

        ApprovalLogVo result = customerTemplateService.updateCustomerTemplate(req);

        assertNotNull(result);
        verify(approvalLogService, times(1)).createTemplateApprovalLog(anyString(), any(CustomerTemplateReq.class));
    }

    /**
     * 测试更新客户信息模板 - 模板不存在
     */
    @Test(expected = CjjClientException.class)
    public void updateCustomerTemplate_TemplateNotFound_ThrowsException() {
        CustomerTemplateReq req = new CustomerTemplateReq();
        req.setCode("NON_EXISTENT_CODE");
        req.setTemplateType("TEST_TYPE");

        when(customerTemplateRepository.getCustomerTemplate(any(CustomerTemplateReq.class)))
                .thenReturn(null);

        customerTemplateService.updateCustomerTemplate(req);
    }

    /**
     * 测试更新客户信息模板 - 模板正在审批中
     */
    @Test(expected = CjjClientException.class)
    public void updateCustomerTemplate_TemplateInApproval_ThrowsException() {
        CustomerTemplateReq req = new CustomerTemplateReq();
        req.setCode("TEST_CODE");
        req.setTemplateType("TEST_TYPE");

        CustomerTemplate existingTemplate = new CustomerTemplate();
        existingTemplate.setCode("TEST_CODE");

        ApprovalLog pendingApproval = new ApprovalLog();
        pendingApproval.setApprovalStatus(ApprovalStatusEnum.PENDING.name());

        when(customerTemplateRepository.getCustomerTemplate(any(CustomerTemplateReq.class)))
                .thenReturn(existingTemplate);
        when(approvalLogService.getApprovalLogs(any(CustomerTemplate.class), anyString(), isNull()))
                .thenReturn(Collections.singletonList(pendingApproval));

        customerTemplateService.updateCustomerTemplate(req);
    }

    /**
     * 测试查询模板信息 (OpenAPI) - 成功情况
     */
    @Test
    public void queryTemplate_Success() {
        CustomerCenterTemplateReq req = new CustomerCenterTemplateReq();
        req.setTemplateType(Arrays.asList("BASIC", "CARD")); // 使用合法的枚举值
        req.setCode(Arrays.asList("NAME", "MOBILE"));

        List<CustomerTemplate> allTemplates = new ArrayList<>();
        CustomerTemplate template1 = new CustomerTemplate();
        template1.setCode("NAME");
        template1.setTemplateType("BASIC"); // 使用合法的枚举值
        template1.setEnumDataRequired(false);
        allTemplates.add(template1);

        CustomerTemplate template2 = new CustomerTemplate();
        template2.setCode("MOBILE");
        template2.setTemplateType("BASIC"); // 使用合法的枚举值
        template2.setEnumDataRequired(true);
        allTemplates.add(template2);

        when(redisOperationHelper.fetchAndCacheUseTypeReference(anyString(), any(), any(TypeReference.class), isNull()))
                .thenReturn(allTemplates);

        CustomerCenterTemplateVo vo1 = new CustomerCenterTemplateVo();
        vo1.setCode("NAME");
        CustomerCenterTemplateVo vo2 = new CustomerCenterTemplateVo();
        vo2.setCode("MOBILE");

        when(customerTemplateConvert.convertCustomerCenterTemplateVo(any(CustomerTemplate.class)))
                .thenReturn(vo1, vo2);

        List<SystemConfig> systemConfigs = new ArrayList<>();
        SystemConfig config = SystemConfig.builder()
                .id(1L)
                .tenantId("test-tenant")
                .templateCode("MOBILE")
                .key("key1")
                .name("测试配置")
                .templateType("USER")
                .enable(true)
                .description("测试描述")
                .createdBy("testUser")
                .updatedBy("testUser")
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();
        systemConfigs.add(config);
        when(systemConfigService.getSystemConfig(anyString(), anyString()))
                .thenReturn(systemConfigs);

        List<SystemConfigReq> systemConfigReqs = new ArrayList<>();
        when(systemConfigConvert.convertSystemConfigReqList(anyList()))
                .thenReturn(systemConfigReqs);

        List<CustomerCenterTemplateVo> result = customerTemplateService.queryTemplate(req);

        assertNotNull(result);
        assertTrue(result.size() > 0);
    }

    /**
     * 测试查询模板信息 (OpenAPI) - 空的模板类型
     */
    @Test(expected = CjjClientException.class)
    public void queryTemplate_EmptyTemplateType_ThrowsException() {
        CustomerCenterTemplateReq req = new CustomerCenterTemplateReq();
        req.setTemplateType(Arrays.asList("INVALID_TYPE"));

        customerTemplateService.queryTemplate(req);
    }

    /**
     * 测试查询模板信息 (OpenAPI) - 无code过滤
     */
    @Test
    public void queryTemplate_NoCodeFilter_Success() {
        CustomerCenterTemplateReq req = new CustomerCenterTemplateReq();
        req.setTemplateType(Arrays.asList("BASIC")); // 使用合法的枚举值

        List<CustomerTemplate> allTemplates = new ArrayList<>();
        CustomerTemplate template = new CustomerTemplate();
        template.setCode("NAME");
        template.setTemplateType("BASIC"); // 使用合法的枚举值
        template.setEnumDataRequired(false);
        allTemplates.add(template);

        when(redisOperationHelper.fetchAndCacheUseTypeReference(anyString(), any(), any(TypeReference.class), isNull()))
                .thenReturn(allTemplates);

        CustomerCenterTemplateVo vo = new CustomerCenterTemplateVo();
        when(customerTemplateConvert.convertCustomerCenterTemplateVo(any(CustomerTemplate.class)))
                .thenReturn(vo);

        List<CustomerCenterTemplateVo> result = customerTemplateService.queryTemplate(req);

        assertNotNull(result);
    }

    /**
     * 测试通过审批日志更新客户模板 - 成功情况
     */
    @Test
    public void updateCustomerTemplateByApprovalLog_Success() {
        ApprovalLog approvalLog = new ApprovalLog();
        approvalLog.setCreatedBy("testUser");
        approvalLog.setCreatedUid("testUid");

        CustomerTemplateReq req = new CustomerTemplateReq();
        req.setCode("TEST_CODE");
        req.setTemplateType("TEST_TYPE");
        req.setName("更新后的模板");
        req.setEnumDataRequired(true);
        req.setEnumDatas(Collections.singletonList(new SystemConfigReq()));

        approvalLog.setRequestConfig(JSON.toJSONString(req));

        CustomerTemplate existingTemplate = new CustomerTemplate();
        existingTemplate.setCode("TEST_CODE");
        when(customerTemplateRepository.getCustomerTemplate(any(CustomerTemplateReq.class)))
                .thenReturn(existingTemplate);

        doNothing().when(systemConfigService).saveSystemConfig(any(CustomerTemplateReq.class), anyString());
        doNothing().when(customerTemplateRepository).updateCustomerTemplate(any(CustomerTemplate.class), any(CustomerTemplateReq.class));

        customerTemplateService.updateCustomerTemplateByApprovalLog(approvalLog);

        verify(customerTemplateRepository, times(1)).updateCustomerTemplate(any(CustomerTemplate.class), any(CustomerTemplateReq.class));
        verify(systemConfigService, times(1)).saveSystemConfig(any(CustomerTemplateReq.class), anyString());
    }

    /**
     * 测试通过审批日志更新客户模板 - 禁用枚举数据
     */
    @Test
    public void updateCustomerTemplateByApprovalLog_DisableEnumData_Success() {
        ApprovalLog approvalLog = new ApprovalLog();
        approvalLog.setCreatedBy("testUser");
        approvalLog.setCreatedUid("testUid");

        CustomerTemplateReq req = new CustomerTemplateReq();
        req.setCode("TEST_CODE");
        req.setTemplateType("TEST_TYPE");
        req.setEnumDataRequired(false);

        approvalLog.setRequestConfig(JSON.toJSONString(req));

        CustomerTemplate existingTemplate = new CustomerTemplate();
        when(customerTemplateRepository.getCustomerTemplate(any(CustomerTemplateReq.class)))
                .thenReturn(existingTemplate);

        doNothing().when(systemConfigService).disableAllSystemConfig(any(CustomerTemplateReq.class), anyString());
        doNothing().when(customerTemplateRepository).updateCustomerTemplate(any(CustomerTemplate.class), any(CustomerTemplateReq.class));

        customerTemplateService.updateCustomerTemplateByApprovalLog(approvalLog);

        verify(systemConfigService, times(1)).disableAllSystemConfig(any(CustomerTemplateReq.class), anyString());
    }

    /**
     * 测试通过审批日志更新客户模板 - 无效的请求配置
     */
    @Test
    public void updateCustomerTemplateByApprovalLog_InvalidRequestConfig() {
        ApprovalLog approvalLog = new ApprovalLog();
        approvalLog.setRequestConfig("invalid json");

        customerTemplateService.updateCustomerTemplateByApprovalLog(approvalLog);

        verify(customerTemplateRepository, never()).updateCustomerTemplate(any(CustomerTemplate.class), any(CustomerTemplateReq.class));
    }

    /**
     * 测试更新客户模板 - 测试环境自动审批通过
     */
    @Test
    public void updateCustomerTemplate_TestEnvAutoApprove_Success() {
        CustomerTemplateReq req = new CustomerTemplateReq();
        req.setCode("TEST_CODE");
        req.setTemplateType("TEST_TYPE");
        req.setEnumDataRequired(false);

        CustomerTemplate existingTemplate = new CustomerTemplate();
        when(customerTemplateRepository.getCustomerTemplate(any(CustomerTemplateReq.class)))
                .thenReturn(existingTemplate);
        when(approvalLogService.getApprovalLogs(any(CustomerTemplate.class), anyString(), isNull()))
                .thenReturn(Collections.emptyList());

        CustomerTemplateReq beforeReq = new CustomerTemplateReq();
        when(customerTemplateConvert.convertCustomerTemplateReq(any(CustomerTemplate.class)))
                .thenReturn(beforeReq);
        when(systemConfigService.getSystemConfigReq(anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        ApprovalLog approvalLog = new ApprovalLog();
        approvalLog.setApprovalNo("APPROVAL_001");
        when(approvalLogService.createTemplateApprovalLog(anyString(), any(CustomerTemplateReq.class)))
                .thenReturn(approvalLog);

        ApprovalLogVo approvalLogVo = new ApprovalLogVo();
        SysConfBo sysConfBo = SysConfBo.builder()
                .host("http://test.com")
                .bpmUrl("http://test.com/bpm")
                .localVpc(true)
                .build();
        when(customerTemplateConvert.convertApprovalLogVo(any(ApprovalLog.class), any(SysConfBo.class)))
                .thenReturn(approvalLogVo);

        Map<String, SysConfBo> systemHostConfigs = new HashMap<>();
        systemHostConfigs.put(ParameterThreadLocal.getTenantCode(), sysConfBo);
        when(configs.getSystemHostConfigs()).thenReturn(systemHostConfigs);
        when(configs.getApprovalPassConfig()).thenReturn(1);

        doNothing().when(approvalLogService).handleApprovalInfo(anyString(), anyString());

        ApprovalLogVo result = customerTemplateService.updateCustomerTemplate(req);

        assertNotNull(result);
        verify(approvalLogService, times(1)).handleApprovalInfo(eq("APPROVAL_001"), eq(ApprovalStatusEnum.APPROVED.name()));
    }
}
