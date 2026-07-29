package cn.caijiajia.loancore.function.enums.processor;

import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 借款试算处理器类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/17
 */
@AllArgsConstructor
@Getter
public enum AccountOpenProcessorType implements Processor {

    /**
     * 信贷账户配置
     */
    ACCOUNT_OPEN_IDEMPOTENT(1),
    /**
     * 信贷账户配置
     */
    ACCOUNT_CONFIG(2),
    /**
     * 信贷账户业务处理
     */
    ACCOUNT_OPEN_BIZ(3),
    ;

    /**
     * 执行顺序
     */
    private final Integer seq;

    /**
     * 获取执行器列表
     *
     * @return
     */
    public static List<String> getProcessorList() {
        return Arrays.stream(AccountOpenProcessorType.values())
                .sorted(Comparator.comparing(AccountOpenProcessorType::getSeq))
                .map(AccountOpenProcessorType::name)
                .collect(Collectors.toList());
    }
}
