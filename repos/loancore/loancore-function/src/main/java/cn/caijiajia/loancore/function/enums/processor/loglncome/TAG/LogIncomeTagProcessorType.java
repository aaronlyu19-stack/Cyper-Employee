package cn.caijiajia.loancore.function.enums.processor.loglncome.TAG;

import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 打标回灌处理器类型枚举
 *
 * 处理流程：
 * 1. 加载账务数据（复用LoanLoadProcessor）
 * 2. 加载标签表数据（loanTag、termTag）
 * 3. 根据回灌数据构建LoanChangeBO（含标签变更）
 * 4. 生成TC码
 * 5. 根据TC更新业务表 + 更新标签表 + 生成log
 *
 * @author zfl
 * @date 2026-02-10
 */
@AllArgsConstructor
@Getter
public enum LogIncomeTagProcessorType implements Processor {
    /**
     * 账务数据加载处理器（复用LoanLoadProcessor）
     */
    LOAD_LOAN_INFO(10),

    /**
     * 标签数据加载（loanTag、termTag）
     */
    TAG_DATA_LOAD(20),

    /**
     * 构建LoanChangeBO（含标签变更TagChangeBO）
     */
    TAG_CHANGE_BUILD(30),

    /**
     * 打标TC码生成
     */
    TAG_LOAN_CODE_GENERATE(40),

    /**
     * 打标入账（更新业务表 + 标签表 + 生成log）
     */
    TAG_INCOME(50),
    ;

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
        return Arrays.stream(LogIncomeTagProcessorType.values())
                .sorted(Comparator.comparing(LogIncomeTagProcessorType::getSeq))
                .map(LogIncomeTagProcessorType::name)
                .collect(Collectors.toList());
    }
}
