package cn.caijiajia.accountingoperation.service.accountadjust;


import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.AccountAdjustWorkOrder;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

public class LoanCoreAdjustServiceTest {

    @Mock
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;

    @Mock
    private Configs configs;

    @InjectMocks
    private LoanCoreAdjustService loanCoreAdjustService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void checkCollection_ReasonInWhiteList_ReturnsFalse() {
        String workOrderNo = "12345";
        AccountAdjustWorkOrder order = new AccountAdjustWorkOrder();
        order.setReason("系统异常");
        List<String> whiteList = Arrays.asList("系统异常");

        when(accountAdjustWorkOrderRepository.queryWorkOrderRecoredByWorkOrderNo(workOrderNo)).thenReturn(order);
        when(configs.getRebateAdjustWhiteList()).thenReturn(whiteList);

        boolean result = loanCoreAdjustService.checkCollection(workOrderNo);

        assertFalse(result);
    }

    @Test
    public void checkCollection_ReasonNotInWhiteList_ReturnsTrue() {
        String workOrderNo = "12345";
        AccountAdjustWorkOrder order = new AccountAdjustWorkOrder();
        order.setReason("非白名单原因");
        List<String> whiteList = Arrays.asList("系统异常", "还款异常");

        when(accountAdjustWorkOrderRepository.queryWorkOrderRecoredByWorkOrderNo(workOrderNo)).thenReturn(order);
        when(configs.getRebateAdjustWhiteList()).thenReturn(whiteList);

        boolean result = loanCoreAdjustService.checkCollection(workOrderNo);

        assertTrue(result);
    }
}
