package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.preloan.PendingLendRequestBo;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class P5UpdateCardProcessTest {

    @Mock
    private CardFeignClient mockCardFeignClient;
    @Mock
    private PreLoanManageService mockPreLoanManageService;

    @InjectMocks
    private P5UpdateCardProcess p5UpdateCardProcessUnderTest;

    @Test
    void testGetName() {
        assertThat(p5UpdateCardProcessUnderTest.getName()).isEqualTo("result");
    }

    @Test
    void testDealProcess() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;
        final ProcessResult expectedResult = ProcessResult.builder().processExecStatus(BizFlowStatus.INIT).message("message").isSaveProcessInfo(false).build();

        // Configure CardFeignClient.getCardByCardNo(...).
        final CardVo cardVo = new CardVo();
        cardVo.setCardId("cardId");
        cardVo.setCardNo("cardNo");
        cardVo.setMobile("mobile");
        cardVo.setCreditLimit(0);
        cardVo.setCreditDueDate("creditDueDate");
        final CardWrapper cardWrapper = new CardWrapper(cardVo);
        when(mockCardFeignClient.getCardByCardNo("cardNo", "uid", true)).thenReturn(cardWrapper);

        // Run the test
        final ProcessResult result = p5UpdateCardProcessUnderTest.dealProcess(context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockPreLoanManageService).updateCardInfo(any(ProcessContext.class), eq(PendingLendRequestBo.builder()
                .id(0)
                .lendCardNo("cardNo")
                .repayCardNo("cardNo")
                .build()), eq("cardId"), eq("cardId"));
    }

    @Test
    void testDealProcess_CardFeignClientReturnsNull() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;
        when(mockCardFeignClient.getCardByCardNo("cardNo", "uid", true)).thenReturn(null);

        // Run the test
        assertThatThrownBy(() -> p5UpdateCardProcessUnderTest.dealProcess(context))
                .isInstanceOf(CjjServerException.class);
        verify(mockPreLoanManageService).preLoanFailedWithReason("uid", "loanLifeToken", 0, "userStatus",
                PreLoanFailReason.FAILED_BY_UPDATE_CARD, "10070", "风险授信成功,卡片未实名放款终止");
    }
}
