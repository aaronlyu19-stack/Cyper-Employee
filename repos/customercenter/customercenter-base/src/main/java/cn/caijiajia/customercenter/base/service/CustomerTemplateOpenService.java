package cn.caijiajia.customercenter.base.service;

import cn.caijiajia.customercenter.base.constants.BaseRedisKeyConstants;
import cn.caijiajia.customercenter.base.constants.GlobalConstants;
import cn.caijiajia.customercenter.base.po.CustomerTemplate;
import cn.caijiajia.customercenter.base.po.SystemConfig;
import cn.caijiajia.customercenter.base.repository.CustomerTemplateRepository;
import cn.caijiajia.customercenter.base.repository.SystemConfigRepository;
import cn.caijiajia.customercenter.base.util.ObjectCheckUtils;
import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.customeroperation.common.enums.TemplateTypeEnum;
import cn.caijiajia.customeroperation.common.req.CustomerCenterTemplateReq;
import cn.caijiajia.customeroperation.common.req.SystemConfigReq;
import cn.caijiajia.customeroperation.common.vo.CustomerCenterTemplateVo;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.TypeReference;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 功能描述：客户信息模板openapi服务
 *
 * @author 刘豪
 * @date 2024/7/4 19:05
 */
@Service
public class CustomerTemplateOpenService {

    @Resource
    private CustomerTemplateRepository customerTemplateRepository;

    @Resource
    private RedisOperationHelper redisOperationHelper;

    @Resource
    private SystemConfigRepository systemConfigRepository;


    /**
     * 查询模板信息
     *
     * @param customerTemplateQueryReq 包含查询条件的请求对象，如模板类型、模板代码等
     * @return 返回模板信息的列表，每个模板信息包含基本信息和可能的枚举数据
     */
    public List<CustomerCenterTemplateVo> queryTemplate(CustomerCenterTemplateReq customerTemplateQueryReq) {

        //check templateType
        checkTemplateType(customerTemplateQueryReq);

        // 获取传入的所有templates(先从缓存中获取)
        List<CustomerTemplate> customerTemplates = getAllCustomerTemplates(customerTemplateQueryReq.getTemplateType());

        // filter
        customerTemplates = filterCustomerTemplatesForOpenApi(customerTemplateQueryReq, customerTemplates);

        return buildCustomerCenterTemplateVo(customerTemplates);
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
     * 获取所有templates
     *
     * @param types 模版类型
     * @return List<CustomerTemplate> 模版的结果返回
     */
    private List<CustomerTemplate> getAllCustomerTemplates(List<String> types) {
        CustomerCenterTemplateReq customerCenterTemplateReq = CustomerCenterTemplateReq.builder()
                .templateType(types)
                .build();

        List<CustomerTemplate> templates = Lists.newArrayList();
        //分类获取模板
        for (String value : types) {
            String key = BaseRedisKeyConstants.CUSTOMER_TEMPLATE.concat(GlobalConstants.COLON).concat(value);
            List<CustomerTemplate> templatesByType = redisOperationHelper.fetchAndCacheUseTypeReference(key,
                    () -> customerTemplateRepository.queryTemplateByQueryReq(customerCenterTemplateReq),
                    new TypeReference<List<CustomerTemplate>>() {
                    },
                    null);
            if (CollectionUtils.isNotEmpty(templatesByType)) {
                templates.addAll(templatesByType);
            }
        }
        return templates;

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
                    BeanUtil.copyProperties(customerTemplate, CustomerCenterTemplateVo.class);

            // 检查模板是否需要枚举数据，需要则加载并设置到视图对象中
            if (Boolean.TRUE.equals(customerTemplate.getEnumDataRequired())) {
                List<SystemConfig> enumData = systemConfigRepository.getSystemConfig(customerTemplate.getTemplateType(),
                        customerTemplate.getCode());
                List<SystemConfigReq> systemConfigReqs = Lists.newArrayList();
                for (SystemConfig enumDatum : enumData) {
                    systemConfigReqs.add(BeanUtil.copyProperties(enumDatum, SystemConfigReq.class));
                }
                customerCenterTemplateVo.setEnumDatas(systemConfigReqs);
            }
            customerCenterTemplateVoList.add(customerCenterTemplateVo);
        }
        return customerCenterTemplateVoList;
    }

}
