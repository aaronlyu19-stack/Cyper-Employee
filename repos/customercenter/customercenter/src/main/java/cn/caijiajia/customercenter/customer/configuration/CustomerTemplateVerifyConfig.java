package cn.caijiajia.customercenter.customer.configuration;

import lombok.*;

import java.util.Map;

/**
 * 客户数据模板校验配置类
 *
 * @author 付晓飞
 * @date 2024/5/23 7:13 下午
 */
@Setter
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CustomerTemplateVerifyConfig {

    /**
     * 字段名和模板code称对应关系
     */
    private Map<String, FieldVerifyConfig> fieldNameAndTemplateCodeMap;



    /**
     * 字段校验配置
     */
    @Getter
    @Setter
    public static class FieldVerifyConfig {
        
        /**
         * 主体
         */
        private String tenantId;

        /**
         * 信息分类
         */
        private String type;

        /**
         * 信息字段编码
         */
        private String code;

        /**
         * 是否启用
         */
        private boolean enable;

        /**
         * 是否跳过错误
         */
        private boolean skipError;

    }

}