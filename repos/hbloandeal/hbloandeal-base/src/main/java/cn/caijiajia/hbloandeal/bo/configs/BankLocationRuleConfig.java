package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

import java.util.List;


/**
 * @author zhuoLing2298
 * @description 资方所在地规则配置
 * @date 2021/8/31 3:24 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankLocationRuleConfig {

    /**
     * 规则集合
     */
    private List<String> rules;

    /**
     * 所在地
     */
    private List<String> locations;

    /**
     * 操作类型
     */
    private String operation;

    /**
     *选中规则
     */
    private LocationSelectedRuleConfig selectedRule;


}
