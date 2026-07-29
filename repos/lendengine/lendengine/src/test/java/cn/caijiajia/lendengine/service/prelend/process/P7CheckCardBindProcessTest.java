package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.preloan.PreLoanFailReason;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class P7CheckCardBindProcessTest {

    @Mock
    private PreLoanManageService mockPreLoanManageService;

    @InjectMocks
    private P7CheckCardBindProcess p7CheckCardBindProcessUnderTest;

    @Test
    void testGetName() {
        assertThat(p7CheckCardBindProcessUnderTest.getName()).isEqualTo("result");
    }

    @Test
    void testDealProcess() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;
        final ProcessResult expectedResult = ProcessResult.builder().processExecStatus(BizFlowStatus.INIT).message("message").isSaveProcessInfo(false).build();
        when(mockPreLoanManageService.cardHasUnbind("lendCardId", "repayCardId", "uid")).thenReturn(false);

        // Run the test
        final ProcessResult result = p7CheckCardBindProcessUnderTest.dealProcess(context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testDealProcess_PreLoanSupportServiceCardHasUnbindReturnsTrue() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;
        when(mockPreLoanManageService.cardHasUnbind("lendCardId", "repayCardId", "uid")).thenReturn(true);

        // Run the test
        assertThatThrownBy(() -> p7CheckCardBindProcessUnderTest.dealProcess(context))
                .isInstanceOf(CjjServerException.class);
        verify(mockPreLoanManageService).preLoanFailedWithReason("uid", "loanLifeToken", 0, "userStatus",
                PreLoanFailReason.FAILED_BY_CARD_UNBIND, "10072", "预借款放款流程卡已经解绑，放款流程终止");
    }
}
