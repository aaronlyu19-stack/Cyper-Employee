package cn.caijiajia.customercenter.base.repository;

import cn.caijiajia.customercenter.base.mapper.CustomerTemplateMapper;
import cn.caijiajia.customercenter.base.po.CustomerTemplate;
import cn.caijiajia.customeroperation.common.req.CustomerCenterTemplateReq;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateQueryReq;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateReq;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.hutool.core.bean.BeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * 功能描述：客户信息模版数据操作服务
 *
 * @author 刘豪
 * @date 2024/4/30 17:26
 */
@Slf4j
@Repository
public class CustomerTemplateRepository extends BaseRepository<CustomerTemplate, CustomerTemplateMapper> {


    /**
     * 根据code和模版类型查询客户信息模版是否存在
     *
     * @param code         客户信息字段编码
     * @param templateType 客户信息模版类型
     * @return true  存在
     */
    public Boolean existCustomerTemplateByCodeAndType(String code, String templateType) {
        Condition<CustomerTemplate> queryCondition = new Condition<>(CustomerTemplate.class);
        queryCondition.and()
                .andEqual(CustomerTemplate::getCode, code)
                .andEqual(CustomerTemplate::getTenantId, ParameterThreadLocal.getTenantCode())
                .andEqual(CustomerTemplate::getTemplateType, templateType);
        return this.baseMapper.countByCondition(queryCondition) > 0;

    }

    /**
     * 根据条件查询客户模板信息总数。
     *
     * @param customerTemplateQueryReq 用于指定查询条件的CustomerTemplate类型的Condition对象。
     * @return 返回满足查询条件的总数。
     */
    public long countTemplateTypeByCondition(CustomerTemplateQueryReq customerTemplateQueryReq) {

        customerTemplateQueryReq.setTenantId(ParameterThreadLocal.getTenantCode());
        // 利用条件和提示信息进行查询，并返回查询结果
        return this.baseMapper.countTemplateTypeByCondition(customerTemplateQueryReq);
    }


    /**
     * 根据条件查询客户模板信息。
     *
     * @param customerTemplateCondition 用于指定查询条件的CustomerTemplate类型的Condition对象。
     * @return 返回一个CustomerTemplate类型的List，包含了所有满足查询条件的模板信息。
     */
    public List<CustomerTemplate> queryTemplateByCondition(Condition<CustomerTemplate> customerTemplateCondition) {

        // 设置查询的额外提示信息，例如这里设置了按照更新时间降序排序
        Hints<CustomerTemplate> customerTemplateHints = new Hints<>();
        customerTemplateHints.addSort("updated_at", Direction.DESC);
        // 利用条件和提示信息进行查询，并返回查询结果
        return this.findAllByConditionHints(customerTemplateCondition, customerTemplateHints);
    }

    public List<CustomerTemplate> queryTemplateByQueryReq(CustomerCenterTemplateReq customerCenterTemplateReq) {
        // 构建查询条件，包括模板类型和可选的模板代码
        Condition<CustomerTemplate> customerTemplateCondition =
                buildConditionByCustomerTemplateReq(customerCenterTemplateReq);

        // 根据条件和提示进行查询，并转换为业务对象列表
        return this.queryTemplateByCondition(customerTemplateCondition);
    }

    /**
     * 根据客户模板请求构建查询条件
     *
     * @param customerTemplateQueryReq 客户中心模板请求对象，包含模板查询的条件
     * @return 返回构建好的客户模板查询条件
     */
    private static Condition<CustomerTemplate> buildConditionByCustomerTemplateReq(CustomerCenterTemplateReq customerTemplateQueryReq) {
        // 初始化客户模板条件对象
        Condition<CustomerTemplate> customerTemplateCondition = new Condition<>(CustomerTemplate.class);
        // 设置模板类型为查询条件，并且限定租户ID
        customerTemplateCondition.and().andIn(CustomerTemplate::getTemplateType,
                customerTemplateQueryReq.getTemplateType()).andEqual(CustomerTemplate::getTenantId,
                ParameterThreadLocal.getTenantCode());
        // 如果代码集合不为空，将模板代码添加为查询条件
        if (CollectionUtils.isNotEmpty(customerTemplateQueryReq.getCode())) {
            customerTemplateCondition.and().andIn(CustomerTemplate::getCode, customerTemplateQueryReq.getCode());
        }
        return customerTemplateCondition;
    }

    /**
     * 创建客户模板
     *
     * @param customerTemplateReq 客户模板请求对象，包含将要创建的客户模板的信息。
     */
    public void createCustomerTemplate(CustomerTemplateReq customerTemplateReq) {
        // 创建一个新的客户模板实例
        CustomerTemplate customerTemplate = new CustomerTemplate();
        // 将请求对象的属性值复制到客户模板对象中
        BeanUtil.copyProperties(customerTemplateReq, customerTemplate);
        // 设置创建相关的用户和时间信息
        customerTemplate.setCreatedUid(ParameterThreadLocal.getUid());
        customerTemplate.setCreatedBy(ParameterThreadLocal.getName());
        customerTemplate.setUpdatedBy(ParameterThreadLocal.getName());
        customerTemplate.setUpdatedUid(ParameterThreadLocal.getUid());
        // 设置租户ID，确保操作在正确的租户范围内
        customerTemplate.setTenantId(ParameterThreadLocal.getTenantCode());

        // 通过配置的提示信息保存客户模板，并返回结果
        this.save(customerTemplate);
    }


    /**
     * 根据code和模版类型查询客户信息模版
     *
     * @param customerTemplateReq 客户信息对象
     * @return 获取客户信息模版
     */
    public CustomerTemplate getCustomerTemplate(CustomerTemplateReq customerTemplateReq) {
        Condition<CustomerTemplate> queryCondition = new Condition<>(CustomerTemplate.class);
        queryCondition.and()
                .andEqual(CustomerTemplate::getCode, customerTemplateReq.getCode())
                .andEqual(CustomerTemplate::getTenantId, ParameterThreadLocal.getTenantCode())
                .andEqual(CustomerTemplate::getTemplateType, customerTemplateReq.getTemplateType());
        List<CustomerTemplate> customerTemplates = this.baseMapper.findAllByCondition(queryCondition);
        if (customerTemplates.isEmpty()) {
            return null;
        }
        return customerTemplates.get(0);

    }


    /**
     * 更新客户模板信息。
     *
     * @param updateCustomerTemplate 要更新的客户模板对象，包含更新后的模板信息。
     * @param customerTemplateReq    包含用于查询特定模板的条件以及要更新的模板信息。
     *                               通过该请求对象指定要更新的模板的代码、类型和租户ID。
     */
    public void updateCustomerTemplate(CustomerTemplate updateCustomerTemplate,
                                       CustomerTemplateReq customerTemplateReq) {
        // 构建更新条件，基于模板代码、类型和租户ID
        Condition<CustomerTemplate> customerTemplateCondition = new Condition<>(CustomerTemplate.class);
        customerTemplateCondition
                .and()
                .andEqual(CustomerTemplate::getTenantId, ParameterThreadLocal.getTenantCode())
                .andEqual(CustomerTemplate::getCode, customerTemplateReq.getCode())
                .andEqual(CustomerTemplate::getTemplateType, customerTemplateReq.getTemplateType());
        // 根据构建的条件更新指定的客户模板信息
        this.updateByHints(updateCustomerTemplate, customerTemplateCondition,
                new Hints<CustomerTemplate>().ignoreNullValue(false));
    }

}

