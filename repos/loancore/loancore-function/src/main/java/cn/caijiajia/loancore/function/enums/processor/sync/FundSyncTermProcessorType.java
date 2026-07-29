package cn.caijiajia.loancore.function.enums.processor.sync;

import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 同步调整处理
 */
@AllArgsConstructor
@Getter
public enum FundSyncTermProcessorType implements Processor {

    /**
     * 加载订单&分期&检查
     */
    SYNC_FUND_TERM_LOAD_CHECK(10),

    /**
     * 计算调整值
     */
    SYNC_FUND_TERM_CALC(20),

    /**
     * 生成账务码
     */
    SCHD_FUND_LOAN_CODE_GENERATE(30),

    /**
     * 入账处理
     */
    SYNC_FUND_TERM_INCOME(40),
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
        return Arrays.stream(FundSyncTermProcessorType.values())
                .sorted(Comparator.comparing(FundSyncTermProcessorType::getSeq))
                .map(FundSyncTermProcessorType::name)
                .collect(Collectors.toList());
    }

}
