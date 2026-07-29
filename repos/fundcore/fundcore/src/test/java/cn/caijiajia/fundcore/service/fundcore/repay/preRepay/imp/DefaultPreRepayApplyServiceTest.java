package cn.caijiajia.fundcore.service.fundcore.repay.preRepay.imp;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
 * @author machi
 */
public class DefaultPreRepayApplyServiceTest extends BaseMockTest {

    @InjectMocks
    private DefaultPreRepayApplyService defaultPreRepayApplyService;

    @Test
    public void testPreRepayApply() throws Exception {
        defaultPreRepayApplyService.preRepayApply(RepayTransBo.builder().bank(BankEnum.HRBANK.name()).build());
    }
}