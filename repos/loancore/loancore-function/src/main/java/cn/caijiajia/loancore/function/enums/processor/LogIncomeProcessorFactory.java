package cn.caijiajia.loancore.function.enums.processor;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.function.enums.processor.lend.LendLogIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.loglncome.ADJUST.LogIncomeAdjustProcessorType;
import cn.caijiajia.loancore.function.enums.processor.loglncome.CommonLogIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.loglncome.REPAY.LogIncomeRepayProcessorType;
import cn.caijiajia.loancore.function.enums.processor.loglncome.REPAY_REVERSE.LogIncomeRepayReverseProcessorType;
import cn.caijiajia.loancore.function.enums.processor.loglncome.ReverseLogIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.loglncome.ShiftExceedStatusProcessorType;
import cn.caijiajia.loancore.function.enums.processor.loglncome.TAG.LogIncomeTagProcessorType;
import cn.caijiajia.loancore.function.enums.processor.refund.RefundLogIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.refund.RefundedLogIncomeProcessorType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * <pre>
 * log入账处理器工厂
 * </pre>
 *
 * @author wangzhicheng
 **/
public class LogIncomeProcessorFactory {
    /**
     * 事件类型与处理器列表的映射关系
     */
    private static final Map<String, Supplier<List<String>>> EVENT_PROCESSOR_MAP = new HashMap<>();

    static {
        EVENT_PROCESSOR_MAP.put(LoanEventEnum.CREATION.name(), LendLogIncomeProcessorType::getProcessorList);
        EVENT_PROCESSOR_MAP.put(LoanEventEnum.REFUND_AMOUNT.name(), RefundLogIncomeProcessorType::getProcessorList);
        EVENT_PROCESSOR_MAP.put(LoanEventEnum.REFUNDED_AMOUNT.name(), RefundedLogIncomeProcessorType::getProcessorList);
        EVENT_PROCESSOR_MAP.put(LoanEventEnum.ADJUST.name(), LogIncomeAdjustProcessorType::getProcessorList);
        EVENT_PROCESSOR_MAP.put(LoanEventEnum.REPAY.name(), LogIncomeRepayProcessorType::getProcessorList);
        EVENT_PROCESSOR_MAP.put(LoanEventEnum.REPAY_REVERSE.name(), LogIncomeRepayReverseProcessorType::getProcessorList);
        EVENT_PROCESSOR_MAP.put(LoanEventEnum.SHIFT_EXCEED_STATUS.name(), ShiftExceedStatusProcessorType::getProcessorList);
        EVENT_PROCESSOR_MAP.put(LoanEventEnum.INTEREST_AND_LATE_FEE.name(), CommonLogIncomeProcessorType::getProcessorList);
        EVENT_PROCESSOR_MAP.put(LoanEventEnum.ORDER_LEND_REVERSE.name(), ReverseLogIncomeProcessorType::getProcessorList);
        EVENT_PROCESSOR_MAP.put(LoanEventEnum.TAG.name(), LogIncomeTagProcessorType::getProcessorList);
    }

    /**
     * 根据事件类型获取对应的处理器列表
     *
     * @param eventType 事件类型
     * @return 处理器列表
     * @throws IllegalArgumentException 不支持的事件类型
     */
    public static List<String> getProcessorList(String eventType) {
        Supplier<List<String>> supplier = EVENT_PROCESSOR_MAP.get(eventType);
        if (supplier == null) {
            throw new IllegalArgumentException("不支持的事件类型: " + eventType);
        }
        return supplier.get();
    }
}
