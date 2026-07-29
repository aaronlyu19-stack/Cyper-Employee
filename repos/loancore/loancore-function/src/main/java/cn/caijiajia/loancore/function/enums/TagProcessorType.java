package cn.caijiajia.loancore.function.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 标的标签执行器
 */
@AllArgsConstructor
@Getter
public enum TagProcessorType  implements Processor {

    /**
     * 打标基础数据加载及校验
     */
    ASSET_TAGGING_LOAD_CHECK(10),

    /**
     * 打标变更
     */
    ASSET_TAGGING_TAG_INCOME(20),

    /**
     * 打标账务码生成
     */
    ASSET_TAGGING_LOAN_CODE(30),

    /**
     * 打标入账
     */
    ASSET_TAGGING_INCOME(40);
    /**
     * 执行顺序
     */
    private final Integer seq;

    /**
     * 获取执行器列表
     *
     * @return 执行器列表
     */
    public static List<String> getProcessorList() {
        return Arrays.stream(TagProcessorType.values())
                .sorted(Comparator.comparing(TagProcessorType::getSeq))
                .map(TagProcessorType::name)
                .collect(Collectors.toList());
    }
}
