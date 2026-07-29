package cn.caijiajia.customercenter.customer.configuration;

import lombok.*;

import java.util.List;

/**
 * 邮箱格式校验规则配置类
 *
 * @author 陈敬轩
 * @date 2024/5/23 7:13 下午
 */
@Setter
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MailRulesConfig {

    /**
     * 正向格式校验规则列表，符合列表内所有规则才通过
     */
    private List<Rule> ruleList;

    /**
     * 反向格式校验规则列表，不符合列表中任意规则就不通过
     */
    private List<Rule> blackRuleList;

    /**
     * 字段校验配置
     */
    @Getter
    @Setter
    @Data
    public static class Rule {
        
        /**
         * 邮箱格式规则，正则表达式
         */
        private String regex;

        /**
         * 错误信息
         */
        private String message;


    }

}