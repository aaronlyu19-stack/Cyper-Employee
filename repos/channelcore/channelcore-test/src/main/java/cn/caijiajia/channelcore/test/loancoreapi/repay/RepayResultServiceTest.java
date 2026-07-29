package cn.caijiajia.channelcore.test.loancoreapi.repay;

import cn.caijiajia.channelcoreapi.domain.repay.RepayQueryResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.repay.IRepayEngineDelegator;
import cn.caijiajia.channelcoreapi.integration.repay.impl.HbRepayEngineDelegator;
import cn.caijiajia.channelcoreapi.service.repay.RepayResultService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepayResultServiceTest {

    @Mock
    private DelegatorFactory mockDelegatorFactory;
    @Mock
    private HbRepayEngineDelegator hbRepayEngineDelegator;

    @InjectMocks
    private RepayResultService repayResultServiceUnderTest;

    @Test
    void testQueryApplyResult() {
        // Setup
        when(mockDelegatorFactory.getDelegator(IRepayEngineDelegator.class)).thenReturn(hbRepayEngineDelegator);
        when(hbRepayEngineDelegator.queryApplyResult(any())).thenReturn(new RepayQueryResultBO().setRepayAmount(100));

        // Run the test
        final RepayQueryResultBO result = repayResultServiceUnderTest.queryApplyResult(new RepayRecordBO());

        // Verify the results
        assertThat(result.getRepayAmount()).isEqualTo(100);
    }
}
