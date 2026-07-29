package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.confplus.starter.global.ConfVersionType;
import cn.caijiajia.customercenter.base.constants.BaseRedisKeyConstants;
import cn.caijiajia.customercenter.base.po.SystemConfig;
import cn.caijiajia.customercenter.base.repository.SystemConfigRepository;
import cn.caijiajia.customercenter.base.service.ConfPlusService;
import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.base.util.ObjectCheckUtils;
import cn.caijiajia.customercenter.operation.enums.*;
import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.customeroperation.common.enums.TemplateTypeEnum;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateReq;
import cn.caijiajia.customeroperation.common.req.SystemConfigReq;
import cn.caijiajia.customeroperation.common.vo.CustomerEnumConfigVO;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 功能描述：系统配置信息
 *
 * @author 刘豪
 * @date 2024/5/1 15:01
 */

@Service
@Slf4j
public class SystemConfigService {

    @Resource
    private RedisOperationHelper redisOperationHelper;
    @Resource
    private SystemConfigRepository systemConfigRepository;

    @Resource
    private ConfPlusService confPlusService;


    /**
     * 获取目前生效的枚举配置
     *
     * @param templateType 模板类型，用于筛选系统配置。
     * @param templateCode 模板代码，用于进一步筛选系统配置。
     * @return 返回一个包含所有符合条件的系统配置需求的列表。这些配置需求是基于输入的模板类型和代码，且处于启用状态。
     */
    public List<SystemConfigReq> getSystemConfigReq(String templateType, String templateCode) {
        List<SystemConfig> systemConfigs = systemConfigRepository.getSystemConfig(templateType, templateCode);
        if (systemConfigs == null) {
            systemConfigs = new ArrayList<>();
        }
        return systemConfigs.stream().filter(SystemConfig::getEnable).map(systemConfig -> {
            SystemConfigReq systemConfigReq = new SystemConfigReq();
            systemConfigReq.setKey(systemConfig.getKey());
            systemConfigReq.setName(systemConfig.getName());
            return systemConfigReq;
        }).sorted(Comparator.comparing(SystemConfigReq::getKey)).collect(Collectors.toList());
    }


    /**
     * 保存系统配置信息。禁用，启用和新增
     * <p>
     * 1. 准备条件：获取当前存在的系统配置项和提交的keys列表。
     * 2.处理禁用的和启动的
     * 3.处理新增的
     *
     * @param customerTemplateReq 模板请求类型
     * @param operator            操作人标识，如果未提供，则从线程局部变量中获取用户标识
     */
    public void saveSystemConfig(CustomerTemplateReq customerTemplateReq, String operator) {

        // 初始化空的请求列表和操作人标识
        String templateType = customerTemplateReq.getTemplateType();
        String templateCode = customerTemplateReq.getCode();
        List<SystemConfigReq> reqs = customerTemplateReq.getEnumDatas();
        reqs = Optional.ofNullable(reqs).orElse(new ArrayList<>());
        operator = Optional.ofNullable(operator).orElseGet(ParameterThreadLocal::getUid);

        // 1. 准备条件：获取当前存在的系统配置项和提交的keys列表
        List<SystemConfig> existSystemConfig = systemConfigRepository.getSystemConfig(templateType, templateCode);
        Set<String> reqKeysSet =
                Optional.of(reqs)
                        .map(List::stream)
                        .orElseGet(Stream::empty)
                        .map(SystemConfigReq::getKey)
                        .collect(Collectors.toSet());

        //2. 需要更新的：区分出需要禁用的、启用的配置项
        List<SystemConfig> disableList =
                existSystemConfig.stream().filter(e -> !reqKeysSet.contains(e.getKey())).collect(Collectors.toList());
        List<SystemConfigReq> finalReqs = reqs;
        List<SystemConfig> enableList =
                existSystemConfig.stream().filter(e -> shouldEnumUpdate(e, finalReqs)).collect(Collectors.toList());
        // 构建最终需要保存的系统配置列表
        List<SystemConfig> updateSystemConfigList = buildUpdateSystemConfigPo(disableList, enableList, operator);
        // 通过优化的保存策略，批量保存系统配置
        if (!updateSystemConfigList.isEmpty()) {
            redisOperationHelper.delete(BaseRedisKeyConstants.CUSTOMER_TEMPLATE);
            systemConfigRepository.updateBatchByPrimaryKeyHints(updateSystemConfigList, new Hints<SystemConfig>());
        }

        //3. 需要新增的
        List<SystemConfigReq> addList =
                reqs.stream().filter(e ->
                        existSystemConfig.stream()
                        .noneMatch(exist -> exist.getKey().equals(e.getKey()))
                ).collect(Collectors.toList());
        List<SystemConfig> addSystemConfigList = buildAddSystemConfig(addList, operator, templateType, templateCode);
        if (!addSystemConfigList.isEmpty()) {
            redisOperationHelper.delete(BaseRedisKeyConstants.CUSTOMER_TEMPLATE);
            systemConfigRepository.saveAllByHints(addSystemConfigList, new Hints<>());
        }
        pushSystemConfig();
    }

    /**
     * 推送系统枚举配置
     */
    public void pushSystemConfig() {
        try {
            // 1. 查询枚举配置
            List<SystemConfig> systemConfigs = systemConfigRepository.getAllEnableSystemConfig();
            if (systemConfigs == null || systemConfigs.isEmpty()) {
                return;
            }
            // 2. 按照字段分类
            Map<String, List<CustomerEnumConfigVO>> systemConfigMap = systemConfigs.stream()
                    .map(systemConfig -> CustomerEnumConfigVO.of(systemConfig.getId(), systemConfig.getTemplateCode(), systemConfig.getKey(), systemConfig.getName()))
                    .collect(Collectors.groupingBy(CustomerEnumConfigVO::getType));
            // 3. 按照id排序
            systemConfigMap.forEach((key, list) -> {
                list.sort(Comparator.comparing(CustomerEnumConfigVO::getId));
                list.forEach(x -> {
                    x.setId(null);
                    x.setType(null);
                });
            });
            // 4. 发送配置
            confPlusService.sendConfig("customer_enum_config", systemConfigMap, ConfVersionType.MAP);
        } catch (Exception ex) {
            LogUtil.warn("推送系统枚举配置异常", "pushSystemConfig", ex);
        }
    }

    /**
     * 判断枚举是否更新
     * 不能重复
     * 如存在历史，博旭和历史的value相容
     *
     * @param systemConfig 要处理的系统配置
     * @param reqs         请求更改的系统配置
     * @return true 需要更新
     */
    protected boolean shouldEnumUpdate(SystemConfig systemConfig, List<SystemConfigReq> reqs) {
        // 参数非空检查
        if (systemConfig == null || reqs == null) {
            return false;
        }

        Map<String, SystemConfigReq> reqMap = reqs.stream().collect(Collectors.toMap(SystemConfigReq::getKey,
                req -> req));
        // 检查SystemConfigReq是否存在
        SystemConfigReq req = reqMap.get(systemConfig.getKey());
        if (req == null) {
            return false;
        }
        //  如果存在历史禁用的，则需要更新，更新方法是变更可用的
        return systemConfig.getKey().equals(req.getKey()) && Boolean.FALSE.equals(systemConfig.getEnable());
    }


    /**
     * 构建系统配置列表。
     * 该方法用于根据提供的禁用列表、添加列表和更新列表来构建最终的系统配置列表。
     *
     * @param disableList 需要禁用的系统配置列表。这些配置将被设置为不可用，并记录更新操作者。
     * @param enableList  需要更新的系统配置列表。这些配置将被更新，并记录更新操作者。
     * @param operator    执行操作的用户标识。
     * @return 返回构建完成的系统配置列表，包含更新、新增和禁用的配置项。
     */
    protected List<SystemConfig> buildUpdateSystemConfigPo(List<SystemConfig> disableList, List<SystemConfig> enableList,
                                                         String operator) {
        List<SystemConfig> systemConfigList = new ArrayList<>();
        Date nowTime = new Date();
        // 禁用列表中的配置项
        disableList.forEach(e -> {
            e.setEnable(false);
            e.setUpdatedAt(nowTime);
            e.setUpdatedBy(operator);
        });

        // 启用列表中的配置项
        enableList.forEach(e -> {
            e.setEnable(true);
            e.setUpdatedAt(nowTime);
            e.setUpdatedBy(operator);
        });

        // 将禁用和启用的配置项添加到最终列表中
        systemConfigList.addAll(disableList);
        systemConfigList.addAll(enableList);

        return systemConfigList;
    }

    /**
     * 构建系统配置列表。
     * 该方法用于根据提供的禁用列表、添加列表和更新列表来构建最终的系统配置列表。
     *
     * @param addList  需要新增的系统配置请求列表。每个请求将被转换为一个新的系统配置项，并设置为启用状态。
     * @param operator 执行操作的用户标识。
     * @return 返回构建完成的系统配置列表，包含更新、新增和禁用的配置项。
     */
    protected List<SystemConfig> buildAddSystemConfig(List<SystemConfigReq> addList, String operator,
                                                    String templateType, String templateCode) {
        List<SystemConfig> systemConfigList = new ArrayList<>();

        // 处理新增的配置项
        addList.forEach(e -> {
            SystemConfig systemConfig = SystemConfig.builder().build();
            systemConfig.setKey(e.getKey());
            systemConfig.setTenantId(ParameterThreadLocal.getTenantCode());
            systemConfig.setName(e.getName());
            systemConfig.setTemplateType(templateType);
            systemConfig.setTemplateCode(templateCode);
            systemConfig.setEnable(true);
            systemConfig.setCreatedAt(new Date());
            systemConfig.setUpdatedAt(new Date());
            systemConfig.setCreatedBy(operator);
            systemConfig.setUpdatedBy(operator);
            systemConfigList.add(systemConfig);
        });

        return systemConfigList;
    }

    /**
     * 获取系统配置的枚举信息。
     * 该方法不接受任何参数，返回一个包含系统敏感数据级别、数据级别和模板类型的配置信息的映射。
     *
     * @return Map<String, List < SystemConfig>> 包含不同枚举类型配置的映射，
     * 其中键表示枚举类型的名称（如"sensitiveDataLevel"、"dataLevel"、"templateType"），值为对应枚举类型的系统配置列表。
     */
    public Map<String, List<SystemConfig>> getSystemEnum() {
        // 初始化用于存储配置信息的映射
        Map<String, List<SystemConfig>> configs = new HashMap<>();

        // 为敏感数据级别生成系统配置列表并添加到映射中
        configs.put("sensitiveDataLevel", Arrays.stream(SensitiveDataLevelEnum.values()).map(e ->
                buildSystemEnums(e.getCode(), e.getDesc())).collect(Collectors.toList()));
        // 为数据级别生成系统配置列表并添加到映射中
        configs.put("dataLevel", Arrays.stream(DataLevelEnum.values()).map(e ->
                buildSystemEnums(e.getCode(), e.getDesc())).collect(Collectors.toList()));
        // 为模板类型生成系统配置列表并添加到映射中
        configs.put("templateType", Arrays.stream(TemplateTypeEnum.values()).map(e ->
                buildSystemEnums(e.getCode(), e.getDesc())).collect(Collectors.toList()));
        // 为模板类型生成系统配置列表并添加到映射中
        configs.put("approvalStatus", Arrays.stream(ApprovalStatusEnum.values()).map(e ->
                buildSystemEnums(e.name(), e.getDesc())).collect(Collectors.toList()));
        //为变更类型生成系统配置列表并添加到映射中
        configs.put("changeType", Arrays.stream(ChangeTypeEnum.values()).map(e ->
                buildSystemEnums(e.name(), e.getDesc())).collect(Collectors.toList()));
        configs.put("reportType", Arrays.stream(ReportTypeEnum.values()).map(e ->
                buildSystemEnums(e.getCode(), e.getDesc())).collect(Collectors.toList()));

        return configs;
    }

    /**
     * 构建系统配置枚举。
     *
     * @param key  枚举的键值。
     * @param name 枚举的名称。
     * @return 构建完成的系统配置对象。
     */
    private SystemConfig buildSystemEnums(String key, String name) {
        // 使用Builder模式构建SystemConfig对象
        return SystemConfig.builder().key(key).name(name).build();
    }


    /**
     * 获取系统配置
     *
     * @param templateType 模板参数类型
     * @return 返回对应的配置项列表
     */
    public List<SystemConfig> getSystemConfig(String templateType, String templateCode) {
        return systemConfigRepository.getSystemConfig(templateType, templateCode);
    }

    /**
     * 禁用所有符合查询条件的系统配置项。
     *
     * @param customerTemplateReq 模板请求对象
     * @param createdUid          创建者UID，用于标识更新系统配置项的用户。
     *                            该方法通过给定的模板类型、配置代码、租户代码和创建者UID，查找并禁用所有匹配的系统配置项。
     *                            不返回任何值，但会更新数据库中的相关配置项状态。
     */
    public void disableAllSystemConfig(CustomerTemplateReq customerTemplateReq, String createdUid) {
        redisOperationHelper.delete(BaseRedisKeyConstants.CUSTOMER_TEMPLATE);
        systemConfigRepository.disableAllSystemConfig(customerTemplateReq, createdUid);
    }


    /**
     * 检查枚举值是否重复
     *
     * @param code         业务代码
     * @param templateType 模板类型
     * @param enumDats     枚举数据列表
     *                     该方法主要用于检查传入的枚举数据是否存在重复的键或名称，并且确保更新的枚举数据与历史数据的一致性。
     *                     首先，它会根据键和名称对枚举数据进行分组，然后检查每组的数量，如果发现有重复的键或名称，则抛出异常。
     *                     其次，它会比较当前枚举数据与历史记录中的键名对应关系，如果不一致，同样会抛出异常。
     */
    public void checkEnumData(String code, String templateType, List<SystemConfigReq> enumDats) {
        if (CollectionUtils.isEmpty(enumDats)) {
            return; // 如果枚举数据列表为空，则直接返回，不进行任何检查
        }

        // 根据键对枚举数据进行分组，并检查是否有重复的键
        Map<String, List<SystemConfigReq>> keyMap =
                enumDats.stream().collect(Collectors.groupingBy(SystemConfigReq::getKey));
        keyMap.keySet().forEach(e -> ObjectCheckUtils.requireFalse(keyMap.get(e).size() > 1,
                CodeEnum.CUSTOMER_TEMPLATE_ENUM_DATA_KEY_DUP, e));

        // 根据名称对枚举数据进行分组，并检查是否有重复的名称
        Map<String, List<SystemConfigReq>> nameMap =
                enumDats.stream().collect(Collectors.groupingBy(SystemConfigReq::getName));
        nameMap.keySet().forEach(e -> ObjectCheckUtils.requireFalse(nameMap.get(e).size() > 1,
                CodeEnum.CUSTOMER_TEMPLATE_ENUM_DATA_NAME_DUP, nameMap.get(e).get(0).getKey(), e));

        // 检查更新的枚举数据与历史记录是否一致
        List<SystemConfigReq> systemConfigs = getSystemConfigReq(templateType, code); // 获取历史枚举数据
        for (SystemConfigReq e : systemConfigs) {
            if (keyMap.get(e.getKey()) != null) {
                // 如果键存在重复，则比较其名称是否一致，不一致则抛出异常
                ObjectCheckUtils.requireFalse(!Objects.equals(keyMap.get(e.getKey()).get(0).getName(), e.getName()),
                        CodeEnum.CUSTOMER_TEMPLATE_ENUM_DATA_ERROR, e.getKey(), e.getName());
            }
        }
    }
}
