package cn.caijiajia.loancore.component.util;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.common.LoanTagBo;
import cn.caijiajia.loancore.component.bo.common.TagChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermTagBo;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTagDO;
import cn.caijiajia.loancore.dal.dao.domain.TermTagDO;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 泛型标签字段缓存工具类
 * 适用于任何包含@TagDefinition注解的类
 *
 * @param <T> 目标类类型
 * @description: AssetTagReflection
 * @author: zfl
 * @create: 2025-08-20 17:39
 **/
@Slf4j
public class AssetTagReflection {

    private static final Map<Class<?>, Map<TagKind, Map<TagFiledName, Field>>> CLASS_FIELD_MAP = new HashMap<>();

    static {
        initializeFieldMap(LoanTagDO.class);
        initializeFieldMap(LoanTagBo.class);
        initializeFieldMap(TermTagDO.class);
        initializeFieldMap(TermTagBo.class);
        initializeFieldMap(LoanCodeDO.class);
    }

    /**
     * 初始化字段映射
     *
     * @param clazz 目标类
     */
    private static void initializeFieldMap(Class<?> clazz) {
        if (CLASS_FIELD_MAP.containsKey(clazz)) {
            return; // 已初始化过，直接返回
        }

        Map<TagKind, Map<TagFiledName, Field>> fieldMap = new HashMap<>();

        // 遍历所有字段，查找带有@TagDefinition注解的字段
        for (Field field : clazz.getDeclaredFields()) {
            TagDefinition annotation = field.getAnnotation(TagDefinition.class);
            if (annotation != null) {
                field.setAccessible(true); // 提升后续反射性能
                TagKind kind = annotation.tagKind();
                TagFiledName name = annotation.tagFiledName();

                // 构建两层映射：TagKind → TagFiledName → Field
                fieldMap.computeIfAbsent(kind, k -> new HashMap<>())
                        .put(name, field);
            }
        }
        CLASS_FIELD_MAP.put(clazz, fieldMap);
    }

    /**
     * 获取标签值
     *
     * @param obj       目标对象
     * @param kind      标签类型
     * @param fieldName 标签字段
     * @param <T>       目标对象类型
     * @return Object
     */
    private static <T> Object getTagValue(T obj, TagKind kind, TagFiledName fieldName) {
        try {
            Field field = getField(obj, kind, fieldName);
            return field.get(obj);
        } catch (IllegalAccessException e) {
            log.error("获取标签值异常 ", e);
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, String.format("获取标签值异常,definitionData:%s,%s", kind, fieldName));
        }
    }

    /**
     * 设置标签值
     *
     * @param obj       目标对象
     * @param kind      标签类型
     * @param fieldName 标签字段
     * @param value     标签值
     * @param <T>       目标对象类型
     */
    private static <T> void setTagValue(T obj, TagKind kind, TagFiledName fieldName, Object value) {
        try {
            Field field = getField(obj, kind, fieldName);
            if (field == null) {
                throw new LoanBizException(ErrorResponseEnum.SYS_ERR, String.format("获取标签filed异常,definitionData:%s,%s", kind, fieldName));
            }
            field.set(obj, value);
        } catch (Exception e) {
            log.error("设置标签值异常 ", e);
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, String.format("设置标签值异常,definitionData:%s,%s", kind, fieldName));
        }
    }

    /**
     * 获取标签值异常
     *
     * @param obj       目标对象
     * @param kind      标签类型
     * @param fieldName 标签字段
     * @param <T>       目标对象类型
     * @return Field
     */
    private static <T> Field getField(T obj, TagKind kind, TagFiledName fieldName) {
        if(Objects.isNull( obj)){
            return null;
        }
        Map<TagKind, Map<TagFiledName, Field>> classMap = CLASS_FIELD_MAP.get(obj.getClass());
        if (classMap == null) {
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, String.format("获取标签值异常,definitionData:%s,%s", kind, fieldName));
        }
        Map<TagFiledName, Field> kindMap = classMap.get(kind);
        if (kindMap == null || kindMap.isEmpty()) {
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, String.format("获取标签值异常,definitionData:%s,%s", kind, fieldName));
        }
        return kindMap.get(fieldName);
    }

    /**
     * 获取标签类型
     *
     * @param obj  目标对象
     * @param kind 标签类型
     * @param <T>  目标对象类型
     * @return TagType
     */
    public static <T> TagType getTagType(T obj, TagKind kind) {
        if(Objects.isNull( obj)){
            return null;
        }
        Object tagValue = getTagValue(obj, kind, TagFiledName.TAG_TYPE);
        if (Objects.isNull(tagValue)) {
            return null;
        }
        return (TagType) tagValue;
    }

    /**
     * 获取打标时间
     *
     * @param obj  目标对象
     * @param kind 标签类型
     * @param <T>  目标对象类型
     * @return TagType
     */
    public static <T> Date getTagTime(T obj, TagKind kind) {
        Object tagValue = getTagValue(obj, kind, TagFiledName.TAG_TIME);
        if (Objects.isNull(tagValue)) {
            return null;
        }
        return (Date) tagValue;
    }

    /**
     * 获取标签内容
     *
     * @param obj  目标对象
     * @param kind 标签类型
     * @param <T>  目标对象类型
     * @return TagType
     */
    public static <T> String getTagConTent(T obj, TagKind kind) {
        Object tagValue = getTagValue(obj, kind, TagFiledName.TAG_CONTENT);
        if (Objects.isNull(tagValue)) {
            return null;
        }
        return (String) tagValue;
    }

    /**
     * 设置标签类型
     *
     * @param obj     目标对象
     * @param kind    标签类型
     * @param tagType 标签类型
     * @param <T>     目标对象类型
     */
    public static <T> void setTagType(T obj, TagKind kind, TagType tagType) {
        setTagValue(obj, kind, TagFiledName.TAG_TYPE, tagType);
    }

    /**
     * 设置打标时间
     *
     * @param obj     目标对象
     * @param kind    标签类型
     * @param tagTime 打标时间
     * @param <T>     目标对象类型
     */
    public static <T> void setTagTime(T obj, TagKind kind, Date tagTime) {
        setTagValue(obj, kind, TagFiledName.TAG_TIME, tagTime);
    }

    /**
     * 设置标签内容
     *
     * @param obj        目标对象
     * @param kind       标签类型
     * @param tagContent 标签内容
     * @param <T>        目标对象类型
     */
    public static <T> void setTagConTent(T obj, TagKind kind, String tagContent) {
        setTagValue(obj, kind, TagFiledName.TAG_CONTENT, tagContent);
    }

    /**
     * 构建term变更信息
     * @param preTag  preTermTag
     * @param postTag postTermTag
     * @return  List<TagChangeBO>
     */
    public static List<TagChangeBO> buildTagChangeBO(Object preTag, Object postTag) {
        return Arrays.stream(TagKind.values())
                .map(tagKind -> TagChangeBO.builder()
                        .tagKind(tagKind)
                        .preTagType(getTagType(preTag, tagKind))
                        .postTagType(getTagType(postTag, tagKind))
                        .build())
                .collect(Collectors.toList());
    }
}