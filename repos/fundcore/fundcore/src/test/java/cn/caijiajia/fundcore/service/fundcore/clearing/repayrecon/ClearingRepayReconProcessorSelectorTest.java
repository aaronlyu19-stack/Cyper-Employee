package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.enums.clearing.ClearingReconProcessorLevel;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.processor.IClearingRepayReconProcessor;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.processor.SimpleClearingRepayReconProcessor;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingRepayReconProcessorSelectorTest extends BaseMockTest {

    @InjectMocks
    private ClearingRepayReconProcessorSelector clearingRepayReconProcessorSelector;

    @Mock
    private Map<ClearingReconProcessorLevel, List<IClearingRepayReconProcessor>> clearingRepayReconProcessorMap;

    @Mock
    private SimpleClearingRepayReconProcessor simpleClearingRepayReconProcessor;
    @Test
    public void testSelectAndProcess() {
        RepayReconInfo repayReconInfo = new RepayReconInfo();
        repayReconInfo.setActualRepaidPrincipal(10);

        ClearingRepayReconOperationContext context = new ClearingRepayReconOperationContext();
        RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
        repayReconInfo.setActualRepaidPrincipal(10);
        context.setRepayPlanItemBoList(Arrays.asList(repayPlanItemBo));

        when(clearingRepayReconProcessorMap.get(any())).thenReturn(Arrays.asList(new IClearingRepayReconProcessor() {
            @Override
            public boolean ifParseCondition(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context) {
                return false;
            }

            @Override
            public void process(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context) {

            }

            @Override
            public ClearingReconProcessorLevel processorLevel() {
                return null;
            }
        }));
        doNothing().when(simpleClearingRepayReconProcessor).process(any(),any());
        clearingRepayReconProcessorSelector.selectAndProcess(repayReconInfo,context);
    }

}