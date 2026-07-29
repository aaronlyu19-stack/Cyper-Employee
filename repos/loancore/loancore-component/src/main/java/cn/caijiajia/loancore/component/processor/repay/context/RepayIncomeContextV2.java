package cn.caijiajia.loancore.component.processor.repay.context;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * <pre>
 * 还款入账上下文对象基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class RepayIncomeContextV2 extends RepayIncomeContext {

    /**
     * 主子借据集合，key：子借据号，value：主借据号
     */
    private Map<String, String> billNoGroupBySub;

}
