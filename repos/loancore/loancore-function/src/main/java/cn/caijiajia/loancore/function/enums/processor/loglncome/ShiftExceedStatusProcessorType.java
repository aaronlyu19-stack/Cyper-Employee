package cn.caijiajia.loancore.function.enums.processor.loglncome;

import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 逾期结转处理器
 *
 * @author wangzhicheng
 **/
@Getter
@AllArgsConstructor
public enum ShiftExceedStatusProcessorType implements Processor {
    /**
     * 账务数据加载处理器
     */
    LOAD_LOAN_INFO(1),

    /**
     * 逾期结转出账处理
     */
    LOG_SHIFT_OUT_ACCOUNT(2),

    /**
     * 逾期状态事件处理
     */
    LOG_SHIFT_EXCEED_STATUS(3),

    /**
     * 逾期结转数据保存处理器
     */
    LOG_SHIFT_DATA_SAVE(4),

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
        return Arrays.stream(ShiftExceedStatusProcessorType.values())
                .sorted(Comparator.comparing(ShiftExceedStatusProcessorType::getSeq))
                .map(ShiftExceedStatusProcessorType::name)
                .collect(Collectors.toList());
    }
}
