package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process;

import cn.caijiajia.loancore.common.type.GuaranteeType;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;

/**
 * 日切路由处理器 - 根据担保类型动态选择处理器
 * <p>
 * 该处理器根据订单的担保类型(guarType)决定使用哪个处理器链：
 * - 无担保订单(UNSECURED)：使用cutDayNoGuaranteeProcess（只执行 loadCutDayDataProcess、outAccountItemProcess 和 acctingItemProcess）
 * - 有担保订单(INDEPENDENT/INDEPENDENT_B/UNION)：使用cutDayProcess（执行完整的处理流程）
 *
 * @author zfl
 * @date 2026/01/10
 */
@Slf4j
public class CutDayRouteProcessor extends AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> {

    private final ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> cutDayProcess;
    private final ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> cutDayNoGuaranteeProcess;

    public CutDayRouteProcessor(
            ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> cutDayProcess,
            ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> cutDayNoGuaranteeProcess) {
        this.cutDayProcess = cutDayProcess;
        this.cutDayNoGuaranteeProcess = cutDayNoGuaranteeProcess;
    }

    @Override
    protected CutDayContext doProcess(CutDayContext context) {
        if (context == null) {
            return context;
        }

        try {
            // 创建ProcessData包装器
            ProcessData<CutDayContext, CutDayContext> processData = new ProcessData<>();
            processData.setReadData(context);

            // 根据担保类型选择处理器
            ProcessData<CutDayContext, CutDayContext> result;
            if (isUnsecured(context)) {
                log.info("处理无担保订单, billNo: {}",
                        context.getLoanDO() != null ? context.getLoanDO().getBillNo() : "N/A");
                result = cutDayNoGuaranteeProcess.process(processData);
            } else {
                log.info("处理有担保订单, billNo: {}",
                        context.getLoanDO() != null ? context.getLoanDO().getBillNo() : "N/A");
                result = cutDayProcess.process(processData);
            }

            return result != null ? result.getWriteDate() : null;
        } catch (Exception e) {
            throw new RuntimeException("日切路由处理器执行失败", e);
        }
    }

    /**
     * 判断是否为无担保订单
     *
     * @param context 日切上下文
     * @return true-无担保订单，false-有担保订单
     */
    private boolean isUnsecured(CutDayContext context) {
        if (context == null || context.getLoanDO() == null) {
            // 保守处理：当数据不完整时，视为有担保订单
            return false;
        }
        return GuaranteeType.UNSECURED.equals(context.getLoanDO().getGuarType());
    }
}