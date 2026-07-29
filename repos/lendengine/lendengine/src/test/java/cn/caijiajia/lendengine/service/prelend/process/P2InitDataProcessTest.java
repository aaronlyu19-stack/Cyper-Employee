package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.lendengine.common.preloan.PreLoanMsgTypeEnum;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.BizCacheService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class P2InitDataProcessTest {

    @Mock
    private CardFeignClient mockCardFeignClient;
    @Mock
    private BizCacheService mockBizCacheService;
    @Mock
    private PendingLendRequestService mockPendingLendRequestService;
    @Mock
    private LendengineProducer mockLendengineProducer;

    @InjectMocks
    private P2InitDataProcess p2InitDataProcessUnderTest;

    @Test
    void testGetName() {
        assertThat(p2InitDataProcessUnderTest.getName()).isEqualTo("result");
    }

    @Test
    void testDealProcess() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;
        final ProcessResult expectedResult = ProcessResult.builder().build();

        // Configure CardFeignClient.getCard(...).
        final CardVo cardVo = new CardVo();
        cardVo.setCardId("cardId");
        cardVo.setCardNo("cardNo");
        cardVo.setMobile("mobile");
        cardVo.setCreditLimit(0);
        cardVo.setCreditDueDate("creditDueDate");
        final CardWrapper cardWrapper = new CardWrapper(cardVo);
        when(mockCardFeignClient.getCard("cardId")).thenReturn(cardWrapper);

        // Run the test
        final ProcessResult result = p2InitDataProcessUnderTest.dealProcess(context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockBizCacheService).cachePreLendCjjId("uid", "cjjId");
        verify(mockPendingLendRequestService).savePendingLendRequest(any(PendingLendRequest.class));
        verify(mockLendengineProducer).sendHeavyPreLoanMsg("uid", PreLoanMsgTypeEnum.PRE_LOAN_COMMIT);
        verify(mockBizCacheService).cachePendingLendRequestExtend("lendToken", "result", 3);
    }

    @Test
    void testDealProcess_CardFeignClientReturnsNull() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;
        final ProcessResult expectedResult = ProcessResult.builder().build();
        when(mockCardFeignClient.getCard("cardId")).thenReturn(null);

        // Run the test
        final ProcessResult result = p2InitDataProcessUnderTest.dealProcess(context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
        verify(mockBizCacheService).cachePreLendCjjId("uid", "cjjId");
        verify(mockPendingLendRequestService).savePendingLendRequest(any(PendingLendRequest.class));
        verify(mockLendengineProducer).sendHeavyPreLoanMsg("uid", PreLoanMsgTypeEnum.PRE_LOAN_COMMIT);
        verify(mockBizCacheService).cachePendingLendRequestExtend("lendToken", "result", 3);
    }
}
