package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.customercenter.base.constants.BaseRedisKeyConstants;
import cn.caijiajia.customercenter.base.constants.GlobalConstants;
import cn.caijiajia.customercenter.base.po.CustomerTemplate;
import cn.caijiajia.customercenter.base.po.SystemConfig;
import cn.caijiajia.customercenter.base.repository.CustomerTemplateRepository;
import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.base.util.*;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.customercenter.operation.convert.CustomerTemplateConvert;
import cn.caijiajia.customercenter.operation.convert.SystemConfigConvert;
import cn.caijiajia.customercenter.operation.enums.ApprovalStatusEnum;
import cn.caijiajia.customercenter.operation.enums.ApprovalTypeEnum;
import cn.caijiajia.customercenter.operation.enums.OperationTypeEnum;
import cn.caijiajia.customercenter.operation.enums.ReportTypeEnum;
import cn.caijiajia.customercenter.operation.po.ApprovalLog;
import cn.caijiajia.customercenter.operation.po.UserOperationLog;
import cn.caijiajia.customercenter.operation.repository.UserOperationLogRepository;
import cn.caijiajia.customercenter.operation.service.maskRule.DataMaskUtils;
import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.customeroperation.common.enums.TemplateTypeEnum;
import cn.caijiajia.customeroperation.common.req.*;
import cn.caijiajia.customeroperation.common.resp.CardPhotosResp;
import cn.caijiajia.customeroperation.common.resp.base.CardPhotoPageInfo;
import cn.caijiajia.customeroperation.common.resp.base.CustomerPageInfo;
import cn.caijiajia.customeroperation.common.vo.ApprovalLogVo;
import cn.caijiajia.customeroperation.common.vo.CustomerCenterTemplateVo;
import cn.caijiajia.customeroperation.common.vo.CustomerTemplateVo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.imagedata.common.resp.IdcardImageResp;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * 功能描述：客户信息模版服务
 *
 * @author 刘豪
 * @date 2024/4/30 17:23
 */

@Service
@Slf4j
public class CustomerTemplateService {

    @Resource
    private CustomerTemplateRepository customerTemplateRepository;
    @Resource
    private CustomerTemplateConvert customerTemplateConvert;
    @Resource
    private SystemConfigConvert systemConfigConvert;
    @Resource
    private ApprovalLogService approvalLogService;
    @Resource
    private SystemConfigService systemConfigService;
    @Resource
    private CustomerCenterOperationConfigs configs;
    @Resource
    private RedisOperationHelper redisOperationHelper;
    @Resource
    private UserOperationLogRepository userOperationLogRepository;
    @Resource
    private ImagedataFeignClient imagedataFeignClient;
    @Resource
    private CustomerMainInfoRepo customerMainInfoRepo;
    @Resource
    private OssService aliOssService;
    @Value("${customercenter.imagedata.bucketName}")
    private String imagedataBucketName;
    @Resource
    private UserOperationLogService userOperationLogService;

    private static final String IDCARD_FRONT_PATH = "idcard/IDCARD_FRONT";
    private static final String IDCARD_BACK_PATH = "idcard/IDCARD_BACK";
    private static final ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(50, 102400);


    private static CustomerTemplateReq getCustomerTemplateReq(ApprovalLog approvalLog) {
        CustomerTemplateReq customerTemplateReq;
        try {
            customerTemplateReq = JSON.parseObject(approvalLog.getRequestConfig(), CustomerTemplateReq.class);
        } catch (Exception e) {
            log.error("更新客户信息模板请求出错，{}", approvalLog.getRequestConfig());
            return null;
        }
        return customerTemplateReq;
    }


    /**
     * 创建客户信息母版
     *
     * @param customerTemplateReq 客户信息模版创建请求
     */
    public void createCustomerTemplate(CustomerTemplateReq customerTemplateReq) {
        if (StringUtils.isNotBlank(customerTemplateReq.getReportType())) {
            ObjectCheckUtils.checkEnumType(ReportTypeEnum.class, customerTemplateReq.getReportType(), "上报类型");
        }
        Boolean existCode =
                customerTemplateRepository.existCustomerTemplateByCodeAndType(customerTemplateReq.getCode(),
                        customerTemplateReq.getTemplateType());
        if (existCode) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_TEMPLATE_CODE_EXIST);
        }

        customerTemplateRepository.createCustomerTemplate(customerTemplateReq);
    }

    /**
     * 查询客户信息模板
     *
     * @param customerTemplateQueryReq 包含查询条件、分页信息等的请求对象
     * @return 返回客户信息模板的分页响应信息，包含分页数据和总条数等
     */
    public CustomerPageInfo<CustomerTemplateVo> queryTemplates(CustomerTemplateQueryReq customerTemplateQueryReq) {

        // 构建查询条件
        Condition<CustomerTemplate> customerTemplateCondition = buildTemplateCondition(customerTemplateQueryReq);

        // 分页查询
        PageHelper.startPage(customerTemplateQueryReq.getCurrentPage(), customerTemplateQueryReq.getPageSize());
        List<CustomerTemplate> customerTemplateList =
                customerTemplateRepository.queryTemplateByCondition(customerTemplateCondition);

        // 分页信息处理
        PageInfo<CustomerTemplate> customerTemplatePageInfo = new PageInfo<>(customerTemplateList);

        return buildTemplateList(customerTemplateQueryReq, customerTemplatePageInfo, customerTemplateList);

    }

    /**
     * 构建模板列表分页页面信息。
     * 该方法将数据库查询结果转换为前端需要的视图对象，并填充一些额外的信息，如枚举数据和审批状态。
     *
     * @param customerTemplateQueryReq 包含模板查询条件的请求对象。
     * @param customerTemplatePageInfo 包含分页信息的数据库查询结果。
     * @param customerTemplateList     查询到的模板实体列表。
     * @return customerTemplateVoPageInfo 包含转换后的视图对象和分页信息的响应对象。
     */
    private CustomerPageInfo<CustomerTemplateVo> buildTemplateList(CustomerTemplateQueryReq customerTemplateQueryReq,
                                                                   PageInfo<CustomerTemplate> customerTemplatePageInfo, List<CustomerTemplate> customerTemplateList) {
        // 将查询结果转换为需要的视图对象
        CustomerPageInfo<CustomerTemplateVo> customerTemplateVoPageInfo = new CustomerPageInfo<>();
        customerTemplateVoPageInfo.setTotal(customerTemplatePageInfo.getTotal());
        List<CustomerTemplateVo> customerTemplateVoList =
                customerTemplateConvert.convertCustomerTemplateVosList(customerTemplateList);
        //查询extend
        long totalTemplateType = customerTemplateRepository.countTemplateTypeByCondition(customerTemplateQueryReq);
        customerTemplateVoPageInfo.setExtend(CustomerPageInfo.Extend.builder().totalTemplateType(totalTemplateType).build());
        //填充枚举数据
        fillEnumData(customerTemplateVoList);
        // 获取审批中字段列表
        fillApprovalStatus(customerTemplateVoList, customerTemplateQueryReq);

        customerTemplateVoPageInfo.setDataList(customerTemplateVoList);
        return customerTemplateVoPageInfo;
    }

    /**
     * 填充客户模板的审批状态。
     *
     * @param customerTemplateVoList   包含客户模板信息的对象
     * @param customerTemplateQueryReq 客户信息模版查询req
     *                                 该方法根据给定的模板类型和代码查询审批日志，如果存在待审批的记录，则将对应模板的审批状态设置为"待审批"，否则设置为"已审批"。
     */
    private void fillApprovalStatus(List<CustomerTemplateVo> customerTemplateVoList,
                                    CustomerTemplateQueryReq customerTemplateQueryReq) {
        CustomerTemplate customerTemplate =
                customerTemplateConvert.convertCustomerTemplateFromQuery(customerTemplateQueryReq);
        // 根据模板类型、代码和审批状态查询审批日志
        List<ApprovalLog> approvalLogs = approvalLogService.getApprovalLogs(customerTemplate,
                ApprovalTypeEnum.CUSTOMER_TEMPLATE.name(), ApprovalStatusEnum.PENDING.name());

        // 遍历客户模板列表，为每个模板设置审批状态
        for (CustomerTemplateVo customerTemplateVo : customerTemplateVoList) {
            // 如果存在与当前模板代码匹配的待审批记录，则设置审批状态为"待审批"，否则设置为"已审批"
            customerTemplateVo.setApprovalStatus(filterApprovalStatusByCode(approvalLogs,
                    customerTemplateVo.getCode()));
        }

    }

    /**
     * By code从待处理列表中筛选状态
     *
     * @param approvalLogs 待处理列表
     * @param code         信息字段
     * @return 如果在待处理列表中 返回pending, 其余返回 approved
     */
    private String filterApprovalStatusByCode(List<ApprovalLog> approvalLogs, String code) {
        if (CollectionUtils.isEmpty(approvalLogs)) {
            return ApprovalStatusEnum.APPROVED.name();
        }
        if (approvalLogs.stream().anyMatch(e -> e.getCode().equals(code))) {
            return ApprovalStatusEnum.PENDING.name();
        }
        return ApprovalStatusEnum.APPROVED.name();
    }

    /**
     * 填充enumData字段
     *
     * @param customerTemplateVoList 客户信息模板列表
     */
    private void fillEnumData(List<CustomerTemplateVo> customerTemplateVoList) {
        for (CustomerTemplateVo customerTemplateVo : customerTemplateVoList) {
            if (Boolean.FALSE.equals(customerTemplateVo.getEnumDataRequired())) {
                return;
            }
            List<SystemConfig> systemConfigList =
                    systemConfigService.getSystemConfig(customerTemplateVo.getTemplateType(),
                            customerTemplateVo.getCode());
            customerTemplateVo.setEnumDatas(systemConfigConvert.convertSystemConfigVoList(systemConfigList));
        }

    }

    /**
     * 根据客户模板查询请求构建查询条件。
     *
     * @param customerTemplateQueryReq 客户模板查询请求对象，包含了查询所使用的条件。
     * @return Condition<CustomerTemplate> 客户模板的查询条件，用于后续的数据库查询操作。
     */
    public Condition<CustomerTemplate> buildTemplateCondition(CustomerTemplateQueryReq customerTemplateQueryReq) {

        Condition<CustomerTemplate> customerTemplateCondition = new Condition<>(CustomerTemplate.class);
        customerTemplateCondition.and().andEqual(CustomerTemplate::getTenantId, ParameterThreadLocal.getTenantCode());
        if (StringUtils.isNotBlank(customerTemplateQueryReq.getTemplateType())) {
            customerTemplateCondition.and().andEqual(CustomerTemplate::getTemplateType,
                    customerTemplateQueryReq.getTemplateType());
        }
        if (customerTemplateQueryReq.getId() != null) {
            customerTemplateCondition.and().andEqual(CustomerTemplate::getId, customerTemplateQueryReq.getId());
        }
        if (StringUtils.isNotBlank(customerTemplateQueryReq.getCode())) {
            customerTemplateCondition.and().andEqual(CustomerTemplate::getCode,
                    GlobalConstants.PERCENT + customerTemplateQueryReq.getCode() + GlobalConstants.PERCENT);
        }
        if (StringUtils.isNotBlank(customerTemplateQueryReq.getName())) {
            customerTemplateCondition.and().andLike(CustomerTemplate::getName,
                    GlobalConstants.PERCENT + customerTemplateQueryReq.getName() + GlobalConstants.PERCENT);
        }
        if (customerTemplateQueryReq.getStartTime() != null) {
            customerTemplateCondition.and().andGreaterThanEqual(CustomerTemplate::getUpdatedAt,
                    customerTemplateQueryReq.getStartTime());
        }
        if (customerTemplateQueryReq.getEndTime() != null) {
            customerTemplateCondition.and().andLessThanEqual(CustomerTemplate::getUpdatedAt,
                    customerTemplateQueryReq.getEndTime());
        }
        if (StringUtils.isNotBlank(customerTemplateQueryReq.getMaintenanceDepartment())) {
            customerTemplateCondition.and().andEqual(CustomerTemplate::getMaintenanceDepartment,
                    customerTemplateQueryReq.getMaintenanceDepartment());
        }
        if (customerTemplateQueryReq.getChannelDiff() != null) {
            customerTemplateCondition.and().andEqual(CustomerTemplate::getChannelDiff,
                    customerTemplateQueryReq.getChannelDiff());
        }
        if (customerTemplateQueryReq.getCustomerNoUnique() != null) {
            customerTemplateCondition.and().andEqual(CustomerTemplate::getCustomerNoUnique,
                    customerTemplateQueryReq.getCustomerNoUnique());
        }
        if (customerTemplateQueryReq.getEnumDataRequired() != null) {
            customerTemplateCondition.and().andEqual(CustomerTemplate::getEnumDataRequired,
                    customerTemplateQueryReq.getEnumDataRequired());
        }
        return customerTemplateCondition;
    }

    /**
     * 客户信息模板提交，会触发工单发起
     * 1. 检查提交是否合法
     * 2. 检查数据是否合法
     * 3.提交工单
     * 4.测试情况直接生效
     *
     * @param customerTemplateReq 客户模板信息更新请求
     * @return 审批日志展示，主要展示审批工单和工单链接
     */
    public ApprovalLogVo updateCustomerTemplate(CustomerTemplateReq customerTemplateReq) {
        // 检查请求是否合法
        checkTemplateReq(customerTemplateReq);
        // 获取要处理的客户信息模板
        CustomerTemplate customerTemplate = fetchCustomerTemplate(customerTemplateReq);

        ApprovalLog approvalLog = submitCustomerTemplateTpBpm(customerTemplateReq, customerTemplate);
        //方便测试，生产上不会走
        if (configs.getApprovalPassConfig() == 1) {
            // 模拟接收工单
            approvalLogService.handleApprovalInfo(approvalLog.getApprovalNo(), ApprovalStatusEnum.APPROVED.name());
        }
        return buildApprovalInfo(approvalLog);
    }

    /**
     * 获取模板，并对客户模板进行数据校验。
     *
     * @param customerTemplateReq 包含模板代码和模板类型的请求对象
     * @return 如果模板存在且未处于审批中，则返回该模板对象；否则抛出异常。
     */
    private CustomerTemplate fetchCustomerTemplate(CustomerTemplateReq customerTemplateReq) {
        // 检查模板是否存在
        CustomerTemplate customerTemplate =
                customerTemplateRepository.getCustomerTemplate(customerTemplateReq);
        if (customerTemplate == null) {
            // 如果模板不存在，则抛出异常
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_TEMPLATE_CODE_NOT_EXIST);
        }

        //检查是否在编辑在审批中的模板
        List<ApprovalLog> approvalLogs = approvalLogService.getApprovalLogs(customerTemplate,
                ApprovalTypeEnum.CUSTOMER_TEMPLATE.name(), null);
        // 如果模板存在且有未处理的审批，则抛出异常
        if (approvalLogs.stream().anyMatch(e -> e.getApprovalStatus().equals(ApprovalStatusEnum.PENDING.name()))) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_TEMPLATE_CODE_HAVE_UPDATE);
        }
        return customerTemplate;
    }

    /**
     * 校验客户模板请求参数的合法性。
     *
     * @param customerTemplateReq 客户模板请求对象，包含模板类型、代码和可选的枚举数据需求标志。
     *                            - templateType 模板类型，不能为空。
     *                            - code 模板代码，不能为空。
     *                            - enumDataRequired 是否要求枚举数据，如果为true，则enumDatas不能为空。
     *                            - enumDatas 枚举数据集合，当enumDataRequired为true时，不能为空。
     *                            该方法主要进行以下校验：
     *                            1. 要求templateType和code不能为空。
     *                            2. 如果enumDataRequired为true，则enumDatas不能为空。
     *                            3. 调用systemConfigService检查枚举数据配置是否合法。
     */
    private void checkTemplateReq(CustomerTemplateReq customerTemplateReq) {
        if (StringUtils.isNotBlank(customerTemplateReq.getReportType())) {
            String[] creditTypes = customerTemplateReq.getReportType().split(GlobalConstants.COMMA);
            Arrays.stream(creditTypes).forEach(e -> ObjectCheckUtils.checkEnumType(ReportTypeEnum.class, e, "上报类型"));
        }
        // 如果要求枚举数据必须，校验枚举数据集合不能为空
        if (Boolean.TRUE.equals(customerTemplateReq.getEnumDataRequired())) {
            ObjectCheckUtils.requireNotEmpty(customerTemplateReq.getEnumDatas(), CodeEnum.REQUEST_PARAM_EMPTY,
                    "enumDatas");
        }

        // 检查枚举配置是否合法
        systemConfigService.checkEnumData(customerTemplateReq.getCode(), customerTemplateReq.getTemplateType(),
                customerTemplateReq.getEnumDatas());
    }

    /**
     * 提交客户模板到BPM审批流程
     *
     * @param customerTemplateReq 客户模板请求对象，包含提交的模板信息
     * @param customerTemplate    客户模板实体对象，代表数据库中的现有模板
     * @return ApprovalLog 审批日志对象，包含提交后的审批流程信息
     */
    private ApprovalLog submitCustomerTemplateTpBpm(CustomerTemplateReq customerTemplateReq,
                                                    CustomerTemplate customerTemplate) {
        // 将客户模板实体对象转换为请求对象，用于比对审批前后的差异
        CustomerTemplateReq before = customerTemplateConvert.convertCustomerTemplateReq(customerTemplate);
        // 构建审批日志上下文，包括审批前后的信息及客户模板信息
        buildApprovalLogContext(before, customerTemplateReq, customerTemplate);

        // 创建模板审批日志，并返回审批日志对象
        return approvalLogService.createTemplateApprovalLog(JSON.toJSONString(before), customerTemplateReq);

    }

    /**
     * 构建审批日志前值和后值，会处理约束值，约束值按照key排序
     *
     * @param before              审批前
     * @param customerTemplateReq 审批后
     * @param customerTemplate    当天模板信息
     */
    private void buildApprovalLogContext(CustomerTemplateReq before, CustomerTemplateReq customerTemplateReq,
                                         CustomerTemplate customerTemplate) {
        before.setEnumDatas(systemConfigService.getSystemConfigReq(customerTemplate.getTemplateType(),
                customerTemplate.getCode()));
        if (CollectionUtils.isNotEmpty(customerTemplateReq.getEnumDatas())) {
            customerTemplateReq.setEnumDatas(customerTemplateReq.getEnumDatas().stream().sorted(Comparator.comparing(SystemConfigReq::getKey)).collect(Collectors.toList()));
        }
        // 如果不需要枚举约束，这里会置空enumDatas
        if (Boolean.FALSE.equals(customerTemplateReq.getEnumDataRequired())) {
            customerTemplateReq.setEnumDatas(new ArrayList<>());
        }
    }

    /**
     * 构建审批信息对象。
     * 该方法通过将审批日志（ApprovalLog）转换为审批信息视图对象（ApprovalLogVo）来实现。
     * 在转换过程中，会根据当前租户的配置信息来调整审批信息的展示方式。
     *
     * @param approvalLog 审批日志对象，包含了审批的相关信息。
     * @return ApprovalLogVo 审批信息视图对象，用于前端展示审批详情。
     */
    private ApprovalLogVo buildApprovalInfo(ApprovalLog approvalLog) {
        // 使用客户模板转换器将审批日志转换为审批信息视图对象，同时传入当前租户的系统配置信息进行审批链接的组装
        return customerTemplateConvert.convertApprovalLogVo(approvalLog,
                configs.getSystemHostConfigs().get(ParameterThreadLocal.getTenantCode()));
    }

    /**
     * 更新审批更新客户模板信息
     *
     * @param approvalLog 客户模板审批对象
     */
    public void updateCustomerTemplateByApprovalLog(ApprovalLog approvalLog) {
        CustomerTemplateReq customerTemplateReq = getCustomerTemplateReq(approvalLog);
        if (customerTemplateReq == null) return;

        CustomerTemplate curTemplate = buildUpdateCustomerTemplate(approvalLog, customerTemplateReq);

        // 更新枚举
        updateEnumConfig(approvalLog, customerTemplateReq);
        // 根据条件更新客户模板信息
        customerTemplateRepository.updateCustomerTemplate(curTemplate, customerTemplateReq);

    }

    /**
     * 构建用于更新的客户模板。
     * 该方法通过接收审批日志和客户模板请求对象，来获取当前的客户模板并根据请求对象更新其属性。
     *
     * @param approvalLog         审批日志对象，用于获取更新的用户信息。
     * @param customerTemplateReq 客户模板请求对象，包含需要更新的模板信息。
     * @return 返回更新后的客户模板实体对象。
     */
    private CustomerTemplate buildUpdateCustomerTemplate(ApprovalLog approvalLog,
                                                         CustomerTemplateReq customerTemplateReq) {
        // 根据请求对象中的代码和类型获取当前的客户模板
        CustomerTemplate curTemplate = customerTemplateRepository.getCustomerTemplate(customerTemplateReq);

        CopyOptions copyOptions = new CopyOptions();
        copyOptions.setIgnoreNullValue(false);
        // 将请求对象的属性值复制到当前模板实体中，不忽略空值
        BeanUtil.copyProperties(BeanUtil.beanToMap(customerTemplateReq), curTemplate, copyOptions);
        // 设置更新人和更新人UID
        curTemplate.setUpdatedBy(approvalLog.getCreatedBy());
        curTemplate.setUpdatedUid(approvalLog.getCreatedUid());

        curTemplate.setUpdatedAt(new Date());

        return curTemplate;
    }

    /**
     * 保存枚举配置信息。
     * 此方法根据客户模板请求中的指示，决定是保存枚举数据还是禁用所有枚举数据。
     *
     * @param approvalLog         审批日志对象，用于记录操作信息。
     * @param customerTemplateReq 客户模板请求对象，包含枚举数据是否必需以及相关的枚举数据信息。
     */
    private void updateEnumConfig(ApprovalLog approvalLog, CustomerTemplateReq customerTemplateReq) {
        if (Boolean.TRUE.equals(customerTemplateReq.getEnumDataRequired())) {
            systemConfigService.saveSystemConfig(customerTemplateReq, approvalLog.getCreatedUid());
        }
        if (Boolean.FALSE.equals(customerTemplateReq.getEnumDataRequired())) {
            systemConfigService.disableAllSystemConfig(customerTemplateReq, approvalLog.getCreatedUid());
        }
    }

    /**
     * 查询模板信息
     *
     * @param customerTemplateQueryReq 包含查询条件的请求对象，如模板类型、模板代码等
     * @return 返回模板信息的列表，每个模板信息包含基本信息和可能的枚举数据
     */
    public List<CustomerCenterTemplateVo> queryTemplate(CustomerCenterTemplateReq customerTemplateQueryReq) {

        //check templateType
        checkTemplateType(customerTemplateQueryReq);

        // 获取所有templates(先从缓存中获取)
        List<CustomerTemplate> customerTemplates = getAllCustomerTemplates();

        // filter
        customerTemplates = filterCustomerTemplatesForOpenApi(customerTemplateQueryReq, customerTemplates);

        return buildCustomerCenterTemplateVo(customerTemplates);
    }

    /**
     * 根据客户中心模板请求过滤客户模板列表。
     *
     * @param customerCenterTemplateReq 客户中心模板请求对象，包含过滤条件。
     * @param customerTemplates         客户模板列表，待过滤。
     * @return 过滤后的客户模板列表。
     */
    private static List<CustomerTemplate> filterCustomerTemplatesForOpenApi(CustomerCenterTemplateReq customerCenterTemplateReq,
                                                                            List<CustomerTemplate> customerTemplates) {
        // 如果请求对象为空，直接返回原客户模板列表
        if (customerCenterTemplateReq == null) {
            return customerTemplates;
        }

        // 根据模板类型过滤客户模板列表
        customerTemplates = customerTemplates.stream()
                .filter(customerTemplate -> customerCenterTemplateReq.getTemplateType().contains(customerTemplate.getTemplateType()))
                .collect(Collectors.toList());

        // 如果请求中的模板代码列表为空，直接返回已过滤的客户模板列表
        if (CollectionUtils.isEmpty(customerCenterTemplateReq.getCode())) {
            return customerTemplates;
        }

        // 根据模板代码过滤客户模板列表
        customerTemplates = customerTemplates.stream()
                .filter(customerTemplate -> customerCenterTemplateReq.getCode().contains(customerTemplate.getCode()))
                .collect(Collectors.toList());

        return customerTemplates;
    }


    /**
     * 获取所有templates
     *
     * @return List<CustomerTemplate>
     */
    private List<CustomerTemplate> getAllCustomerTemplates() {
        //TemplateTypeEnum枚举 所有name
        List<String> templateTypes = Arrays.stream(TemplateTypeEnum.values())
                .map(TemplateTypeEnum::getCode)
                .collect(Collectors.toList());
        CustomerCenterTemplateReq customerCenterTemplateReq = CustomerCenterTemplateReq.builder()
                .templateType(templateTypes)
                .build();

        String key = BaseRedisKeyConstants.CUSTOMER_TEMPLATE;
        return redisOperationHelper.fetchAndCacheUseTypeReference(key,
                () -> customerTemplateRepository.queryTemplateByQueryReq(customerCenterTemplateReq),
                new TypeReference<List<CustomerTemplate>>() {
                },
                null);
    }

    /**
     * 过滤合法的类型
     *
     * @param customerTemplateQueryReq 模版类型请求
     */
    private void checkTemplateType(CustomerCenterTemplateReq customerTemplateQueryReq) {
        if (CollectionUtils.isEmpty(customerTemplateQueryReq.getTemplateType())) {
            return;
        }

        List<String> types = customerTemplateQueryReq.getTemplateType()
                .stream()
                .filter(TemplateTypeEnum::codeExist)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(types)) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_TEMPLATE_CODE_NOT_EXIST);
        }
        customerTemplateQueryReq.setTemplateType(types);
    }


    /**
     * 构建客户中心模板视图[openAPI] 使用的对象列表。
     * 该方法将客户模板实体列表转换为使用的视图对象列表，并根据模板需求加载并设置枚举数据。
     *
     * @param customerTemplates 客户模板实体列表，包含所有需要转换的模板信息。
     * @return 返回一个包含转换后视图对象的列表，每个视图对象可能包含对应的枚举数据。
     */
    private List<CustomerCenterTemplateVo> buildCustomerCenterTemplateVo(List<CustomerTemplate> customerTemplates) {
        List<CustomerCenterTemplateVo> customerCenterTemplateVoList = new ArrayList<>();

        // 遍历客户模板列表，转换每个模板为视图对象，并处理枚举数据
        for (CustomerTemplate customerTemplate : customerTemplates) {
            // 转换客户模板实体为前端使用的视图对象
            CustomerCenterTemplateVo customerCenterTemplateVo =
                    customerTemplateConvert.convertCustomerCenterTemplateVo(customerTemplate);

            // 检查模板是否需要枚举数据，需要则加载并设置到视图对象中
            if (Boolean.TRUE.equals(customerTemplate.getEnumDataRequired())) {
                List<SystemConfig> enumData = systemConfigService.getSystemConfig(customerTemplate.getTemplateType(),
                        customerTemplate.getCode());
                // 根据模板类型和代码获取系统配置，转换为请求参数列表，并设置到视图对象中
                List<SystemConfigReq> systemConfigReqs = systemConfigConvert.convertSystemConfigReqList(enumData);
                customerCenterTemplateVo.setEnumDatas(systemConfigReqs);
            }
            customerCenterTemplateVoList.add(customerCenterTemplateVo);
        }
        return customerCenterTemplateVoList;
    }

    /**
     * 获取用户身份证正反面照片base64
     *
     * @param cardPhotosReq 请求参数
     * @return 返回信息
     */
    public CardPhotoPageInfo<CardPhotosResp> getIdCardPhotos(@Valid GetCardPhotosReq cardPhotosReq) {
        // 校验操作用户是否存在 或 请求参数都为空的情况
        if (StringUtils.isEmpty(ParameterThreadLocal.getUid())
                || cardPhotosReq.checkParams()) {
            ObjectCheckUtils.throwCjjException(true,CodeEnum.REQUEST_PARAM_ERROR);
        }

        // 校验客户主信息是否存在
        CustomerMainInfo customerMainInfos = customerMainInfoRepo.findCustomerMainInfo(CustomerMainInfo.builder()
                .customerNo(cardPhotosReq.getCustomerNo())
                .uid(cardPhotosReq.getUid())
                .certificateNo(cardPhotosReq.getIdCardNo()).build());
        if (customerMainInfos == null) {
            ObjectCheckUtils.throwCjjException(true,CodeEnum.REQUEST_PARAM_MISMATCH);
        }


        // 查询当天查询记录
        List<UserOperationLog> queryLogs = getUserOperationLogsForToday();
        if (queryLogs != null && isQueryLimitExceeded(queryLogs)) {
            //查询是否是当天历史已经查询过的用户
            List<UserOperationLog> historyLogs = queryLogs.stream().filter(log -> customerMainInfos.getUid().equals(log.getUid())
                    && ParameterThreadLocal.getUid().equals(log.getOperationBy())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(historyLogs)) {
                ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_CARD_PHOTO_QUERY_LIMIT);
            }
        }



        // 获取身份证照片分页信息
        cn.caijiajia.imagedata.common.resp.PageInfo<IdcardImageResp> pageInfo = imagedataFeignClient.getIdCardPhotosPage(customerMainInfos.getUid(), cardPhotosReq.getCurrentPage(), cardPhotosReq.getPageSize());
        if (pageInfo == null || CollectionUtils.isEmpty(pageInfo.getList())) {
            ObjectCheckUtils.throwCjjException(true,CodeEnum.REQUEST_PARAM_MISMATCH);
        }

        // 构造响应数据
        List<CardPhotosResp> cardPhotosResps = buildCardPhotosResp(pageInfo);

        // 记录用户操作日志
        createUserOperationLog(customerMainInfos, cardPhotosResps, cardPhotosReq);

        // 构造并返回最终结果
        return buildCardPhotoPageInfo(cardPhotosResps, pageInfo);
    }


    // 查询当天查询记录
    public List<UserOperationLog> getUserOperationLogsForToday() {
        try {
            return userOperationLogRepository.queryUserOperationLogDistinctUid(UserOperationLog.builder()
                    .operationBy(ParameterThreadLocal.getUid())
                    .createdAt(DateUtil.parseDate(DateUtil.dateFormat(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS), DateStyle.YYYY_MM_DD_HH_MM_SS))
                    .operationType(OperationTypeEnum.QUERY.name())
                    .dataType(TemplateTypeEnum.ID_CARD.name())
                    .build());
        } catch (Exception e) {
            log.error("Failed to query user operation logs", e);
            return Collections.emptyList();
        }
    }


    // 判断是否超过查询限制
    public boolean isQueryLimitExceeded(List<UserOperationLog> queryLogs) {
        Integer queryLimit = configs.getIdCardQueryList().getOrDefault(CodeEnum.CUSTOMER_CARD_PHOTO_QUERY_LIMIT.name(), 40);
        if (queryLimit <= 0) {
            log.warn("Query limit is invalid or not configured");
            return true;
        }
        return queryLogs.size() >= queryLimit;
    }


    // 构造响应数据
    public List<CardPhotosResp> buildCardPhotosResp(cn.caijiajia.imagedata.common.resp.PageInfo<IdcardImageResp> pageInfo) {
        String watermarkText = ParameterThreadLocal.getName() + DateUtil.dateFormat(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS);
        // 创建一个 CompletableFuture
        List<CompletableFuture<CardPhotosResp>> futures = new ArrayList<>();
        for (IdcardImageResp idcardImageResp : pageInfo.getList()) {
            CompletableFuture<CardPhotosResp> future = CompletableFuture.supplyAsync(() -> {
                try {
                    return CardPhotosResp.builder()
                            .id(idcardImageResp.getId())
                            .uid(idcardImageResp.getUid())
                            .event(idcardImageResp.getEvent())
                            .uploadTime(idcardImageResp.getUploadTime())
                            .frontImageBase64(loadImageByOss(idcardImageResp.getIdcardFront(), IDCARD_FRONT_PATH,watermarkText)) //对base64做加密
                            .backImageBase64(loadImageByOss(idcardImageResp.getIdcardBack(), IDCARD_BACK_PATH,watermarkText))
                            .build();
                } catch (Exception e) {
                    // 处理异常
                    System.err.println("Failed to load image: " + e.getMessage());
                    return null;
                }
            }, executorService);
            futures.add(future);
        }
        return futures.stream()
                .map(CompletableFuture::join)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // 记录用户操作日志
    public void createUserOperationLog(CustomerMainInfo customerMainInfos, List<CardPhotosResp> cardPhotosResps, GetCardPhotosReq cardPhotosReq) {
        //身份证掩码存储
        if (StringUtils.isNotBlank(cardPhotosReq.getIdCardNo())) {
            cardPhotosReq.setIdCardNo(DataMaskUtils.maskCertificateNo(cardPhotosReq.getIdCardNo()));
        }
        List<CardPhotosResp> cardPhotosRespsMask = new ArrayList<>();
        for (CardPhotosResp cardPhotosResp : cardPhotosResps) {
            cardPhotosRespsMask.add(CardPhotosResp.builder()
                    .id(cardPhotosResp.getId())
                    .uid(cardPhotosResp.getUid())
                    .uploadTime(cardPhotosResp.getUploadTime())
                    .event(cardPhotosResp.getEvent())
                    .build());
        }
        userOperationLogService.createUserOperationLog(
                customerMainInfos.getUid(),
                customerMainInfos.getCustomerNo(),
                OperationTypeEnum.QUERY.name(),
                TemplateTypeEnum.ID_CARD.name(),
                JSON.toJSONString(cardPhotosRespsMask),
                JSON.toJSONString(cardPhotosReq)
        );
    }

    // 构造最终结果
    public CardPhotoPageInfo<CardPhotosResp> buildCardPhotoPageInfo(List<CardPhotosResp> cardPhotosResps ,
                                                                     cn.caijiajia.imagedata.common.resp.PageInfo<IdcardImageResp> pageInfo) {
        CardPhotoPageInfo<CardPhotosResp> cardPhotoPageInfo = new CardPhotoPageInfo<>();
        cardPhotoPageInfo.setDataList(cardPhotosResps);
        cardPhotoPageInfo.setTotal(pageInfo.getTotal());
        cardPhotoPageInfo.setQueryAlertCount(configs.getIdCardQueryList().getOrDefault("CARD_PHOTO_QUERY_ALERT_LIMIT", 30));
        cardPhotoPageInfo.setQueryCount(getUserOperationLogsForToday().size());
        return cardPhotoPageInfo;
    }



    public String loadImageByOss(String idCardFront, String idCardFrontFolderName,String watermarkText) {
        // 参数校验
        if (StringUtils.isEmpty(idCardFront) || StringUtils.isEmpty(idCardFrontFolderName)) {
            return null;
        }
        try (InputStream inputStream = aliOssService.downloadFile(imagedataBucketName, idCardFrontFolderName, idCardFront)) {
            // 检查 InputStream 是否为 null
            if (inputStream == null) {
                log.info("用户身份证图片信息加载失败，文件未找到。idCardFront: {}, idCardFrontFolderName: {}",
                        idCardFront, idCardFrontFolderName);
                return null;
            }

            byte[] imageBytes = readInputStreamToByteArray(inputStream);
            String base64Image = Base64.encodeBase64String(imageBytes);

            // 添加水印
            return ImageBase64Utils.addWatermarkToBase64Image(base64Image, watermarkText);// 压缩质量，范围从 0.0f（最低质量）到 1.0f（最高质量）

        } catch (FileNotFoundException e) {
            log.info("FileNotFoundException 用户身份证图片信息加载失败，文件未找到。idCardFront: {}, idCardFrontFolderName: {}",
                    idCardFront, idCardFrontFolderName, e);
            return null;
        } catch (Exception e) {
            log.info("Exception 用户身份证图片信息加载异常。idCardFront: {}, idCardFrontFolderName: {}",
                    idCardFront, idCardFrontFolderName, e);
            return null;
        }
    }

    // 辅助方法：将 InputStream 转换为 byte 数组
    public byte[] readInputStreamToByteArray(InputStream inputStream) throws IOException {
        @Cleanup ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int count;
        while ((count = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, count);
        }
        return outputStream.toByteArray();
    }

}
