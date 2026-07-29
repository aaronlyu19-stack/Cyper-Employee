package cn.caijiajia.customercenter.base.repository;

import cn.caijiajia.customercenter.base.mapper.SystemConfigMapper;
import cn.caijiajia.customercenter.base.po.SystemConfig;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateReq;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * 功能描述：系统配置（多为枚举）配置数据操作
 *
 * @author 刘豪
 * @date 2024/5/1 15:08
 */
@Slf4j
@Repository
public class SystemConfigRepository extends BaseRepository<SystemConfig, SystemConfigMapper> {


    /**
     * 获取系统配置
     *
     * @param templateType 模板参数类型
     * @return 返回对应的配置项列表
     */
    public List<SystemConfig> getSystemConfig(String templateType, String templateCode) {
        Condition<SystemConfig> systemConfigCondition = buildSystemConfigCondition(templateType, templateCode);
        // 设置查询提示，如排序条件
        Hints<SystemConfig> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);

        return this.findAllByConditionHints(systemConfigCondition, hints);
    }

    /**
     * 获取所有可用的系统配置
     *
     * @return 返回对应的配置项列表
     */
    public List<SystemConfig> getAllEnableSystemConfig() {
        // 设置查询提示，如排序条件
        Condition<SystemConfig> systemConfigCondition = new Condition<>(SystemConfig.class);
        systemConfigCondition.and().andEqual(SystemConfig::getEnable, true);
        return this.findAllByCondition(systemConfigCondition);
    }

    /**
     * 禁用所有符合查询条件的系统配置项。
     *
     * @param customerTemplateReq 模板请求
     * @param createdUid          创建者UID，用于标识更新系统配置项的用户。
     *                            该方法通过给定的模板类型、配置代码、租户代码和创建者UID，查找并禁用所有匹配的系统配置项。
     *                            不返回任何值，但会更新数据库中的相关配置项状态。
     */
    public void disableAllSystemConfig(CustomerTemplateReq customerTemplateReq, String createdUid) {
        // 构建系统配置对象，设置为禁用状态，并记录更新者信息及更新时间
        SystemConfig systemConfig =
                SystemConfig.builder().enable(false).updatedBy(createdUid).updatedAt(new Date()).build();

        // 创建系统配置查询条件
        Condition<SystemConfig> systemConfigCondition = buildSystemConfigCondition(customerTemplateReq);
        systemConfigCondition.and().andEqual(SystemConfig::getEnable, true);

        // 根据条件更新所有匹配的系统配置项为禁用状态
        this.updateByHints(systemConfig, systemConfigCondition, new Hints<>());
    }


    /**
     * 构建系统配置的查询条件
     *
     * @param templateType 模板类型，用于查询特定类型的系统配置
     * @param code         配置代码，用于查询特定代码的系统配置
     * @return 返回构建好的系统配置查询条件对象
     */
    private Condition<SystemConfig> buildSystemConfigCondition(String templateType, String code) {
        // 创建系统配置的查询条件对象
        Condition<SystemConfig> systemConfigCondition = new Condition<>(SystemConfig.class);

        // 设置查询条件，包括模板类型、租户代码、配置代码
        // 这里使用了链式调用来增加了查询条件的可读性和简洁性
        systemConfigCondition.and().andEqual(SystemConfig::getTemplateType, templateType);
        systemConfigCondition.and().andEqual(SystemConfig::getTenantId, ParameterThreadLocal.getTenantCode());
        systemConfigCondition.and().andEqual(SystemConfig::getTemplateCode, code);
        return systemConfigCondition;
    }

    /**
     * 构建系统配置的查询条件
     *
     * @param customerTemplateReq 模板请求
     * @return 返回构建好的系统配置查询条件对象
     */
    private Condition<SystemConfig> buildSystemConfigCondition(CustomerTemplateReq customerTemplateReq) {
        // 创建系统配置的查询条件对象
        Condition<SystemConfig> systemConfigCondition = new Condition<>(SystemConfig.class);

        // 设置查询条件，包括模板类型、租户代码、配置代码
        // 这里使用了链式调用来增加了查询条件的可读性和简洁性
        if (StringUtils.isNotBlank(customerTemplateReq.getTemplateType())) {
            systemConfigCondition.and().andEqual(SystemConfig::getTemplateType, customerTemplateReq.getTemplateType());
        }
        if (StringUtils.isNotBlank(customerTemplateReq.getCode())) {
            systemConfigCondition.and().andEqual(SystemConfig::getTemplateCode, customerTemplateReq.getCode());
        }
        systemConfigCondition.and().andEqual(SystemConfig::getTenantId, ParameterThreadLocal.getTenantCode());
        return systemConfigCondition;
    }


}
