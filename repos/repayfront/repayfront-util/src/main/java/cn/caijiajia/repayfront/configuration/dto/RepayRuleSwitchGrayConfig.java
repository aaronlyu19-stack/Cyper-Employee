package cn.caijiajia.repayfront.configuration.dto;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 还款规则切换灰度&验证配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/26
 */
@Getter
@Setter
public class RepayRuleSwitchGrayConfig {

    /**
     * 还款方式
     */
    private String repayWay;
    /**
     * 是否切换账务车间灰度开关
     */
    private boolean enabled = false;
    /**
     * 是否启全量灰度
     */
    private boolean completed = false;
    /**
     * 非全量灰度配置-资金 + Uid前缀灰度
     */
    private Map<String, List<String>> assetGray = Maps.newHashMap();
    /**
     * 是否异步校验
     */
    private boolean asyncCheck = false;
    /**
     * 异步校验-分布概率
     */
    private int probability = 10;
    /**
     * 异步校验-权重总数
     */
    private int weight = 1000;
    /**
     * 异步校验-还款规则校验失效字段
     */
    private List<String> repayRuleInvalidFields = Lists.newArrayList();
}
