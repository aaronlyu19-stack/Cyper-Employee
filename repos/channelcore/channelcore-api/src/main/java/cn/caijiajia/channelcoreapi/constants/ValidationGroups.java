package cn.caijiajia.channelcoreapi.constants;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import javax.validation.groups.Default;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Bean Validation 校验组
 *
 * 提供统一的参数校验分组管理，支持不同渠道使用不同的校验规则。
 *
 * @author YR
 * @date 2025-11-17
 */
@Getter
@Slf4j
public enum ValidationGroups {

    /**
     * 默认校验组，包含所有必填字段和基础格式校验
     */
    DEFAULT(Default.class),

    /**
     * 邮箱校验组
     */
    EMAIL(Email.class),

    /**
     * 联系人电话校验组
     */
    CONTACT_MOBILE(ContactMobile.class);

    private final Class<?> groupClass;

    ValidationGroups(Class<?> groupClass) {
        this.groupClass = groupClass;
    }

    /**
     * 获取所有分组类
     *
     * @return 包含所有校验组的 Class 数组
     */
    public static Class<?>[] getAllGroupClasses() {
        return Arrays.stream(values())
                .map(ValidationGroups::getGroupClass)
                .toArray(Class<?>[]::new);
    }

    /**
     * 根据校验组名称列表获取对应的 Class 数组
     *
     * 用于将配置中心的字符串配置转换为 Bean Validation 所需的 Class 数组。
     * 如果传入空列表或 null，返回包含所有校验组。
     *
     * @param names 校验组名称列表，如 ["EMAIL", "CONTACT_MOBILE"]
     * @return 校验组 Class 数组
     */
    public static Class<?>[] getGroupClassByName(List<String> names) {
        if (names == null) {
            return getAllGroupClasses();
        }
        try {
            Class<?>[] groups = names.stream()
                    .map(name -> {
                        try {
                            return ValidationGroups.valueOf(name);
                        } catch (IllegalArgumentException e) {
                            log.warn("未知的校验组名称: {}, 将被忽略", name);
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .map(ValidationGroups::getGroupClass)
                    .toArray(Class<?>[]::new);
            if (groups.length == 0) {
                return getAllGroupClasses();
            }
            return groups;
        } catch (Exception e) {
            return getAllGroupClasses();
        }
    }

    // 分组接口定义

    /**
     * 邮箱校验组接口
     */
    public interface Email {}

    /**
     * 联系人电话校验组接口
     */
    public interface ContactMobile {}
}