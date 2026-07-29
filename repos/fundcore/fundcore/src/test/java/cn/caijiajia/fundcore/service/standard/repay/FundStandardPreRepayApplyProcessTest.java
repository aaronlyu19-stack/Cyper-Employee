package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.PreRepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.preRepay.factory.PreRepayApplyCustomFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.preRepay.imp.DefaultPreRepayApplyService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.when;

/**
 * @author machi
 */
public class FundStandardPreRepayApplyProcessTest extends BaseMockTest {

    @InjectMocks
    private FundStandardPreRepayApplyProcess process;
    @Mock
    private PreRepayApplyCustomFactory preRepayApplyCustomFactory;
    @Mock
    private DefaultPreRepayApplyService defaultPreRepayApplyService;


    @Test
    public void testDoProcessAction() {
        RepayTransBo repayTransBo = RepayTransBo.builder().bank(BankEnum.HRBANK.name()).build();

        PreRepayResult successRepayResult = PreRepayResult.builder().status(StatusEnum.SUCCESS).build();
        PreRepayResult failRepayResult = PreRepayResult.builder().status(StatusEnum.FAIL).build();
        PreRepayResult nullRepayResult = null;

        when(preRepayApplyCustomFactory.findPreRepayApplyService(BankEnum.HRBANK.name())).thenReturn(defaultPreRepayApplyService);
        ProcessContext<RepayTransBo> context = null;
        when(defaultPreRepayApplyService.preRepayApply(repayTransBo)).thenReturn(successRepayResult);
        process.doProcessAction(context, repayTransBo);

        when(defaultPreRepayApplyService.preRepayApply(repayTransBo)).thenReturn(failRepayResult);
        process.doProcessAction(context, repayTransBo);

        when(defaultPreRepayApplyService.preRepayApply(repayTransBo)).thenReturn(nullRepayResult);
        process.doProcessAction(context, repayTransBo);

        when(defaultPreRepayApplyService.preRepayApply(repayTransBo)).thenThrow(new RuntimeException());
        process.doProcessAction(context, repayTransBo);
    }


    @Test
    public void testGetName() {
        process.getName();
    }
}