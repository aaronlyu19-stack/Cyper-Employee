package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process;

import cn.caijiajia.loancore.common.type.GuaranteeType;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import lombok.extern.slf4j.Slf4j;

/**
 * 条件执行处理器包装器 - 根据订单担保类型决定是否执行被包装的处理器
 * <p>
 * 无担保订单：跳过被包装的处理器
 * 有担保订单：执行被包装的处理器
 *
 * @author zfl
 * @date 2026/01/06
 */
@Slf4j
public class ConditionalProcessor extends AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> {

    private final AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> wrappedProcessor;
    private final String processorName;

    public ConditionalProcessor(AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> wrappedProcessor, String processorName) {
        this.wrappedProcessor = wrappedProcessor;
        this.processorName = processorName;
    }

    @Override
    protected CutDayContext doProcess(CutDayContext context) {
        if (context == null) {
            return context;
        }

        if (isUnsecured(context)) {
            // 无担保订单，跳过被包装的处理器
            log.info("[{}] 跳过无担保订单的处理, billNo: {}", processorName,
                    context.getLoanDO() != null ? context.getLoanDO().getBillNo() : "N/A");
            return context;
        } else {
            // 有担保订单，执行被包装的处理器
            log.info("[{}] 执行有担保订单的处理, billNo: {}", processorName,
                    context.getLoanDO() != null ? context.getLoanDO().getBillNo() : "N/A");

            // 通过process()方法调用，而不是直接调用doProcess()
            try {
                ProcessData<CutDayContext, CutDayContext> processData = new ProcessData<>();
                processData.setReadData(context);
                ProcessData<CutDayContext, CutDayContext> result = wrappedProcessor.process(processData);
                return result != null ? result.getWriteDate() : null;
            } catch (Exception e) {
                // 将checked exception包装为unchecked exception
                throw new RuntimeException("处理器执行失败: " + processorName, e);
            }
        }
    }

    /**
     * 判断是否为无担保订单
     */
    private boolean isUnsecured(CutDayContext context) {
        return context.getLoanDO() != null
                && GuaranteeType.UNSECURED.equals(context.getLoanDO().getGuarType());
    }
}