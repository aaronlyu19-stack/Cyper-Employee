package cn.caijiajia.customercenter.customer.datafix.check;

import lombok.Data;
import lombok.ToString;
import org.apache.commons.collections4.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 客户数据校验策略结果
 *
 * @author 付晓飞
 * @date 2025/4/23 16:52
 */
@ToString
@Data
public class CustomerDataCheckHengineResult {

    /**
     * 客户异常数据标签
     */
    private List<String> customer_error_tags;
    
    /**
     * 客户异常数据
     */
    private List<FieldItem> customer_error_fields;

    /**
     * 修复的客户异常数据标签
     */
    private List<String> customer_error_tags_fixed;

    /**
     * 修复的客户异常数据
     */
    private List<FieldItem> customer_error_fields_fixed;

    
    @Data
    public static class FieldItem {
        
        /**
         * 标签
         */
        private String tag;

        /**
         * 字段
         */
        private String field;

        /**
         * 值
         */
        private String value;
        
    }

    /**
     * 获取异常字段
     *
     * @param errorTag 异常标签
     * @return 异常字段
     */
    public Map<String, Object> getErrorFields(String errorTag) {
        Map<String, Object> errorFields = new HashMap<>();
        if (CollectionUtils.isEmpty(customer_error_fields)) {
            return errorFields;
        }
        customer_error_fields.forEach(item -> {
            if (errorTag.equals(item.getTag())) {
                errorFields.put(item.getField(), item.getValue());
            }
        });
        return errorFields;
    }

    /**
     * 获取修复异常字段
     *
     * @param errorTag 异常标签
     * @return 修复后的字段
     */
    public Map<String, Object> getFixedFields(String errorTag) {
        Map<String, Object> fixedFields = new HashMap<>();
        if (CollectionUtils.isEmpty(customer_error_fields_fixed)) {
            return fixedFields;
        }
        customer_error_fields_fixed.forEach(item -> {
            if (errorTag.equals(item.getTag())) {
                fixedFields.put(item.getField(), item.getValue());
            }
        });
        return fixedFields;
    }

    /**
     * 获取所有修复异常字段
     *
     * @return 修复后的字段
     */
    public Map<String, Object> getAllFixedFields() {
        Map<String, Object> fixedFields = new HashMap<>();
        if (CollectionUtils.isEmpty(customer_error_fields_fixed)) {
            return fixedFields;
        }
        customer_error_fields_fixed.forEach(item -> fixedFields.put(item.getField(), item.getValue()));
        return fixedFields;
    }

    public List<String> getCustomerErrorTags() {
        return customer_error_tags;
    }

    public List<String> getCustomerErrorTagsFixed() {
        return customer_error_tags_fixed;
    }

}
