package cn.caijiajia.customercenter.template.sdk;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.customercenter.base.enums.IncomeEnum;
import cn.caijiajia.customercenter.template.sdk.bo.IncomeDescBo;
import cn.caijiajia.customercenter.template.sdk.bo.TemplateFiled;
import cn.caijiajia.customeroperation.common.vo.CustomerEnumConfigVO;
import cn.caijiajia.framework.global.AppInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * 功能: 模板枚举工具类
 * 描述: 规范化客户中心模板字段的使用，主要用于授信和补件场景
 *
 * <p>核心功能：</p>
 * <ul>
 *   <li>收入信息描述构建 - 支持多种方式解析收入数据（编码、上下限、中文描述）</li>
 *   <li>通用模板编码获取 - 支持 code 和 value 的双向转换</li>
 *   <li>枚举配置管理 - 统一管理客户中心各类枚举配置</li>
 * </ul>
 *
 * <p>使用场景：</p>
 * <ul>
 *   <li>授信申请时的收入信息标准化处理</li>
 *   <li>补件流程中的数据格式转换和校验</li>
 *   <li>客户信息展示时的枚举值映射</li>
 *   <li>跨系统数据交互时的枚举统一</li>
 * </ul>
 *
 * <p>配置依赖：</p>
 * <ul>
 *   <li>依赖配置中心的 customer_enum_config 配置</li>
 *   <li>依赖 IncomeEnum 枚举定义</li>
 * </ul>
 *
 * @author 刘豪
 * @date 2025/11/27
 */
@Component
@Slf4j
public class CustomerTemplateTool implements ApplicationContextAware {

    // ======================== 静态配置 ========================

    /**
     * 模板枚举配置对象
     * 存储从配置中心加载的所有枚举配置
     */
    private static TemplateEnumConfig templateEnumConfig;

    /**
     * 配置中心客户端
     * 用于关联应用配置
     */
    private static ConfClient confClient;

    /**
     * 应用信息对象
     * 用于获取当前应用名称
     */
    private static AppInfo appInfo;

    /**
     * 模板配置在配置中心的 key
     */
    private static final String TEMPLATE_CONFIG_KEY = "customer_enum_config";

    /**
     * 标准规则过滤配置；比如传入汉族，标准是汉，则返回汉；
     */
    private static final String TEMPLATE_FIELD_TRANS_CONFIG_KEY = "customer_filed_trans_config";

    // ======================== 公共方法 ========================

    /**
     * 获取收入描述对象
     * <p>
     * 功能说明：将收入信息（编码、上下限）转换为标准化的收入描述对象
     * 支持三种输入方式：
     * 1. 直接传入上下限数值（如 1000, 3000）
     * 2. 传入标准收入编码（从模板配置中查询）
     * 3. 传入中文描述编码（如 "1千-3千"，自动解析）
     * </p>
     *
     * <p>使用示例：</p>
     * <pre>
     * // 方式1: 传入上下限
     * IncomeDescBo bo1 = getIncomeDescBo(null, 1000, 3000);
     *
     * // 方式2: 传入标准编码
     * IncomeDescBo bo2 = getIncomeDescBo("1千-3千", null, null);
     *
     * // 方式3: 传入不标准编码 如7000，25001-30000元
     * IncomeDescBo bo3 = getIncomeDescBo("25001-30000元", null, null);
     * </pre>
     *
     * @param incomeCode       收入编码（可为空）
     * @param incomeLowerLimit 收入下限（单位：元，可为空）
     * @param incomeUpperLimit 收入上限（单位：元，可为空）
     * @return 收入描述对象，包含标准化的编码和上下限信息
     */
    public static IncomeDescBo getIncomeDescBo(String incomeCode, Integer incomeLowerLimit, Integer incomeUpperLimit) {
        ensureConfigBound();
        List<CustomerEnumConfigVO> templateList = getTemplateListSafe(TemplateFiled.INCOME.getCode());
        return buildIncomeDescBo(incomeCode, incomeLowerLimit, incomeUpperLimit, templateList);
    }

    /**
     * 根据字段值获取对应的模板编码
     * <p>
     * 功能说明：通过字段的显示值（name）查找对应的编码（code）
     * 如果找不到匹配的编码，则返回原值
     * </p>
     *
     * <p>使用示例：</p>
     * <pre>
     * // 查找婚姻状态
     * String code = getCommonTemplateCodeByValue("marriage", "已婚");
     * // 返回: "MARRIED"
     * </pre>
     *
     * @param filedCode 字段编码（如 "marriage", "gender" 等）
     * @param value     字段显示值（如 "已婚", "男" 等）
     * @return 对应的模板编码，如果找不到则返回原值
     */
    public static String getCommonTemplateCodeByValue(String filedCode, String value) {

        return findTemplateValue(filedCode, value, CustomerEnumConfigVO::getName, CustomerEnumConfigVO::getCode);
    }

    /**
     * 根据模板编码获取对应的字段值
     * <p>
     * 功能说明：通过字段的编码（code）查找对应的显示值（name）
     * 如果找不到匹配的显示值，则返回原编码
     * </p>
     *
     * <p>使用示例：</p>
     * <pre>
     * // 查找婚姻状态
     * String value = getCommonTemplateValueByCode("marriage", "MARRIED");
     * // 返回: "已婚"
     * </pre>
     *
     * @param filedCode 字段编码（如 "marriage", "gender" 等）
     * @param code      模板编码（如 "MARRIED", "MALE" 等）
     * @return 对应的显示值，如果找不到则返回原编码
     */
    public static String getCommonTemplateValueByCode(String filedCode, String code) {
        return findTemplateValue(filedCode, code, CustomerEnumConfigVO::getCode, CustomerEnumConfigVO::getName);
    }




    // ======================== 私有方法 - 收入描述构建 ========================

    /**
     * 构建收入描述对象（核心方法）
     * <p>
     * 处理逻辑分为三个步骤：
     * <ol>
     *   <li><b>步骤1</b>：如果传入了上下限，直接匹配 IncomeEnum</li>
     *   <li><b>步骤2</b>：如果传入了 incomeCode，先从模板配置匹配</li>
     *   <li><b>步骤3</b>：解析 incomeCode 字符串（如 "1千-3千"）</li>
     * </ol>
     * </p>
     *
     * @param incomeCode       收入编码
     * @param incomeLowerLimit 收入下限（单位：元）
     * @param incomeUpperLimit 收入上限（单位：元）
     * @param templateList     模板配置列表
     * @return 收入描述对象，如果无法构建则返回 null
     */
    private static IncomeDescBo buildIncomeDescBo(String incomeCode, Integer incomeLowerLimit,
                                                   Integer incomeUpperLimit, List<CustomerEnumConfigVO> templateList) {
        // 前置校验：模板列表不能为空
        if (CollectionUtils.isEmpty(templateList)) {
            return null;
        }

        // 步骤1: 如果传入了上下限，直接匹配 IncomeEnum
        if (hasLimit(incomeLowerLimit, incomeUpperLimit)) {
            return matchIncomeEnumByLimit(incomeLowerLimit, incomeUpperLimit);
        }

        // 步骤2&3: 如果传入了 incomeCode，先从 templateList 匹配，失败则解析字符串
        if (StringUtils.hasText(incomeCode)) {
            return findTemplateConfig(incomeCode, templateList)
                    .map(CustomerTemplateTool::buildFromTemplateConfig)
                    .orElseGet(() -> parseIncomeCodeAndMatch(incomeCode));
        }

        // 所有参数都为空
        return null;
    }

    /**
     * 根据收入上下限区间匹配 IncomeEnum
     * <p>
     * 匹配规则bufen
     * <ol>
     *   <li><b>精确匹配</b>：上下限完全相等（优先级最高）</li>
     *   <li><b>开放区间匹配</b>：upperLimit 为 null 时匹配"以上"类型枚举</li>
     *   <li><b>中点匹配</b>：计算区间中点并找到中点所在的枚举区间</li>
     * </ol>
     * </p>
     *
     * @param lowerLimit 收入下限（单位：元）
     * @param upperLimit 收入上限（单位：元，可为 null）
     * @return 收入描述对象，如果没有匹配的枚举则返回 null
     */
    private static IncomeDescBo matchIncomeEnumByLimit(Integer lowerLimit, Integer upperLimit) {
        // 参数校验：至少要有一个不为空
        if (!hasLimit(lowerLimit, upperLimit)) {
            return null;
        }

        IncomeEnum matched = null;

        // 遍历所有收入枚举，按优先级匹配
        for (IncomeEnum incomeEnum : IncomeEnum.values()) {
            Integer enumLower = incomeEnum.getIncomeLowerLimit();
            Integer enumUpper = incomeEnum.getIncomeUpperLimit();

            // 1. 精确匹配：上下限完全相等（包括 null 值相等）
            if (isExactMatch(lowerLimit, upperLimit, enumLower, enumUpper)) {
                return buildIncomeDescBo(incomeEnum);
            }

            // 2. 开放区间匹配：upperLimit 为 null 时匹配"以上"类型枚举
            if (matched == null && isOpenRangeMatch(lowerLimit, upperLimit, enumLower, enumUpper)) {
                matched = incomeEnum;
                continue;
            }


            // 3. 中点匹配：计算区间中点，找到中点所在的枚举区间
            if (isMidpointMatch(lowerLimit, upperLimit, enumLower, enumUpper)) {
                matched = incomeEnum;
            }


        }

        return matched != null ? buildIncomeDescBo(matched) : null;
    }

    /**
     * 从模板配置构建 IncomeDescBo
     *
     * @param config 模板配置对象
     * @return 收入描述对象
     */
    private static IncomeDescBo buildFromTemplateConfig(CustomerEnumConfigVO config) {
        IncomeEnum incomeEnum = IncomeEnum.getByDesc(config.getName());
        return incomeEnum != null
                ? buildIncomeDescBo(config.getCode(), incomeEnum)
                : null;
    }

    /**
     * 解析 incomeCode 字符串并匹配枚举
     * <p>
     * 解析规则：使用 "-" 分割，解析每部分的数值，然后重新匹配枚举
     * </p>
     *
     * @param incomeCode 收入编码字符串（如 "1千-3千"、"25001-30000元"）
     * @return 收入描述对象
     */
    private static IncomeDescBo parseIncomeCodeAndMatch(String incomeCode) {
        String[] parts = incomeCode.split("-");
        Integer lowerLimit = parseIncomeValue(parts[0].trim());
        Integer upperLimit = parts.length > 1 ? parseIncomeValue(parts[1].trim()) : null;

        return matchIncomeEnumByLimit(lowerLimit, upperLimit);
    }

    /**
     * 解析收入值字符串为数字
     *
     * @param valueStr 收入值字符串
     * @return 数字值，单位：元；如果包含"以上"或解析失败则返回 null
     */
    private static Integer parseIncomeValue(String valueStr) {
        if (valueStr == null || valueStr.isEmpty()) {
            return null;
        }

        // 清理并转换字符串
        String cleaned = valueStr
                .replace("元", "")
                .replace("以下", "")
                .replace("0000以上", "0001")
                .replace("万以上", "0001")
                .replace("万及以上", "0001")
                .replace("千", "000")
                .replace("万", "0000")
                .trim();

        try {
            return Integer.parseInt(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ======================== 私有方法 - 匹配逻辑 ========================

    /**
     * 精确匹配：上下限完全相等
     */
    private static boolean isExactMatch(Integer lowerLimit, Integer upperLimit, Integer enumLower, Integer enumUpper) {
        return Objects.equals(enumLower, lowerLimit) && Objects.equals(enumUpper, upperLimit);
    }

    /**
     * 开放区间匹配：upperLimit 为 null 时匹配"以上"类型枚举
     * 场景：输入 (25000, null) 匹配 MORE_THAN_TWENTY_THOUSAND (20000, null)
     */
    private static boolean isOpenRangeMatch(Integer lowerLimit, Integer upperLimit, Integer enumLower, Integer enumUpper) {
        return upperLimit == null && lowerLimit != null && enumUpper == null &&
                (enumLower == null || lowerLimit >= enumLower);
    }


    /**
     * 中点匹配：计算区间中点，找到中点所在的枚举区间
     */
    private static boolean isMidpointMatch(Integer lowerLimit, Integer upperLimit, Integer enumLower, Integer enumUpper) {
        if (lowerLimit == null || upperLimit == null) {
            return false;
        }
        long midpoint = ((long) lowerLimit + (long) upperLimit) / 2;
        return (enumLower == null || midpoint >= enumLower) &&
                (enumUpper == null || midpoint < enumUpper);
    }


    // ======================== 私有方法 - 辅助工具 ========================

    /**
     * 检查是否至少有一个限制条件
     */
    private static boolean hasLimit(Integer lowerLimit, Integer upperLimit) {
        return lowerLimit != null || upperLimit != null;
    }

    /**
     * 从枚举构建 IncomeDescBo
     */
    private static IncomeDescBo buildIncomeDescBo(IncomeEnum incomeEnum) {
        return buildIncomeDescBo(incomeEnum.name(), incomeEnum.getIncomeLowerLimit(), incomeEnum.getIncomeUpperLimit());
    }

    /**
     * 从 code 和枚举构建 IncomeDescBo
     */
    private static IncomeDescBo buildIncomeDescBo(String code, IncomeEnum incomeEnum) {
        return buildIncomeDescBo(code,
                incomeEnum != null ? incomeEnum.getIncomeLowerLimit() : null,
                incomeEnum != null ? incomeEnum.getIncomeUpperLimit() : null);
    }

    /**
     * 构建 IncomeDescBo 对象
     */
    private static IncomeDescBo buildIncomeDescBo(String code, Integer lowerLimit, Integer upperLimit) {
        return IncomeDescBo.builder()
                .incomeCode(code)
                .incomeLowerLimit(lowerLimit)
                .incomeUpperLimit(upperLimit)
                .build();
    }

    /**
     * 查找模板配置
     */
    private static Optional<CustomerEnumConfigVO> findTemplateConfig(String incomeCode, List<CustomerEnumConfigVO> templateList) {
        return templateList.stream()
                .filter(config -> incomeCode.equals(config.getCode()))
                .findFirst();
    }

    /**
     * 通用的模板值查找方法（消除代码重复）
     *
     * @param filedCode      字段编码
     * @param searchValue    要查找的值
     * @param matchExtractor 用于匹配的字段提取器
     * @param resultExtractor 用于返回的字段提取器
     * @param <T>            CustomerEnumConfigVO 类型
     * @return 查找到的值，未找到则返回原值
     */
    private static <T> String findTemplateValue(String filedCode, String searchValue,
                                                  java.util.function.Function<CustomerEnumConfigVO, String> matchExtractor,
                                                  java.util.function.Function<CustomerEnumConfigVO, String> resultExtractor) {
        ensureConfigBound();
        List<CustomerEnumConfigVO> templateList = getTemplateListSafe(filedCode);
        return templateList.stream()
                .filter(template -> searchValue.equals(matchExtractor.apply(template)))
                .findFirst()
                .map(resultExtractor)
                .orElse(transFiledInfo(filedCode, searchValue));
    }



    // ======================== 私有方法 - 配置管理 ========================

    /**
     * 转换字段信息
     *
     * @param filedCode  字段编码
     * @param searchValue 要转换的值
     * @return 转换后的值，未找到则返回原值
     */
    private static String transFiledInfo(String filedCode, String searchValue) {
        ensureConfigBound();
        Map<String, Map<String, List<String>>> templateFieldTransConfig = templateEnumConfig.getTemplateFieldTransConfig();
        if (templateFieldTransConfig == null || templateFieldTransConfig.get(filedCode) == null) {
            return searchValue;
        }
        Map<String, List<String>> transMap = templateFieldTransConfig.get(filedCode);
        for (Map.Entry<String, List<String>> entry : transMap.entrySet()) {
            if (entry.getValue().contains(searchValue)) {
                log.info("转换字段信息，filedCode: {}, searchValue: {}, transValue: {}", filedCode, searchValue, entry.getKey());
                return entry.getKey();
            }
        }
        return searchValue;
    }

    /**
     * 确保配置已绑定
     */
    private static void ensureConfigBound() {
        if (confClient != null && appInfo != null) {
            confClient.relateAppConfig(appInfo.getAppName(), TEMPLATE_CONFIG_KEY);
            confClient.relateAppConfig(appInfo.getAppName(), TEMPLATE_FIELD_TRANS_CONFIG_KEY);
        }
    }

    /**
     * 安全地获取模板列表（避免 NPE）
     *
     * @param templateFiled 字段编码
     * @return 模板配置列表，如果不存在返回空列表
     */
    private static List<CustomerEnumConfigVO> getTemplateListSafe(String templateFiled) {
        if (templateEnumConfig == null || templateEnumConfig.getTemplateEnumConfig() == null) {
            return Collections.emptyList();
        }
        List<CustomerEnumConfigVO> list = templateEnumConfig.getTemplateEnumConfig().get(templateFiled);
        return list != null ? list : Collections.emptyList();
    }

    // ======================== Spring 生命周期回调 ========================

    /**
     * Spring 容器初始化时的回调方法
     * <p>
     * 用于注入静态依赖：
     * <ul>
     *   <li>templateEnmuConfig - 模板枚举配置</li>
     *   <li>confClient - 配置中心客户端</li>
     *   <li>appInfo - 应用信息</li>
     * </ul>
     * </p>
     *
     * @param applicationContext Spring 应用上下文
     * @throws BeansException Bean 获取失败异常
     */
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        templateEnumConfig = applicationContext.getBean(TemplateEnumConfig.class);
        confClient = applicationContext.getBean(ConfClient.class);
        appInfo = applicationContext.getBean(AppInfo.class);
    }
}
