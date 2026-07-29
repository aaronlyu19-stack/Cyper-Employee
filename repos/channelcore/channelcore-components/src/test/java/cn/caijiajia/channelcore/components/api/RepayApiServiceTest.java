package cn.caijiajia.channelcore.components.api;

import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayResultBo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.repository.entity.RepayOrder;
import cn.caijiajia.channelcore.resp.RepayIncomeOrderVo;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.channelcore.components.service.repay.RepayDbService;
import cn.caijiajia.channelcore.components.service.repay.RepayService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RepayApiServiceTest {

    private RepayApiService repayApiService;

    private RepayDbService repayDbService;

    private RepayService repayService;

    @BeforeEach
    void setUp() {
        repayDbService = mock(RepayDbService.class);
        repayService = mock(RepayService.class);

        repayApiService = new RepayApiService();
        // 使用反射注入依赖
        try {
            RepayApiService.class.getDeclaredField("repayDbService").setAccessible(true);
            RepayApiService.class.getDeclaredField("repayDbService").set(repayApiService, repayDbService);
            RepayApiService.class.getDeclaredField("repayService").setAccessible(true);
            RepayApiService.class.getDeclaredField("repayService").set(repayApiService, repayService);
        } catch (Exception e) {
            fail("依赖注入失败");
        }
    }

    /**
     * TC01: 数据库无对应记录，抛出异常
     */
    @Test
    void testRepayIncome_NoRecordFound_ShouldThrowException() {
        // Arrange
        RepayResultBo input = new RepayResultBo();
        input.setChannel("testChannel");
        input.setBizSerial("testBizSerial");

        when(repayDbService.listByChannelSerial("testChannel", "testBizSerial")).thenReturn(Collections.emptyList());

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            repayApiService.repayIncome(input);
        });

        assertTrue(exception.getMessage().contains(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.name()));
    }

    /**
     * TC02: 存在记录且状态一致，成功设置入账明细
     */
    @Test
    void testRepayIncome_RecordFoundAndStatusConsistent_ShouldReturnSuccess() {
        // Arrange
        RepayResultBo input = new RepayResultBo();
        input.setChannel("testChannel");
        input.setBizSerial("testBizSerial");

        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setStatus(RepayOrderStatusEnum.REPAY_SUCCESS.name());
        repayOrder.setUid("testUid");

        when(repayDbService.listByChannelSerial("testChannel", "testBizSerial")).thenReturn(Arrays.asList(repayOrder));

        List<RepayIncomeOrderVo> incomeList = Arrays.asList(new RepayIncomeOrderVo());
        when(repayService.getRepayIncomeInfo("testBizSerial", "testUid")).thenReturn(incomeList);

        // Act
        RepayResultBo result = repayApiService.repayIncome(input);

        // Assert
        assertNotNull(result);
        assertEquals(incomeList, result.getRepayIncomeOrderList());
    }

    /**
     * TC03: 存在记录但状态不一致，返回 PROCESSING
     */
    @Test
    void testRepayIncome_RecordFoundButStatusInconsistent_ShouldReturnProcessing() {
        // Arrange
        RepayResultBo input = new RepayResultBo();
        input.setChannel("testChannel");
        input.setBizSerial("testBizSerial");

        RepayOrder order1 = new RepayOrder();
        order1.setStatus(RepayOrderStatusEnum.REPAY_SUCCESS.name());
        order1.setUid("testUid");

        RepayOrder order2 = new RepayOrder();
        order2.setStatus(RepayOrderStatusEnum.SUBMIT_FAIL.name());
        order2.setUid("testUid");

        when(repayDbService.listByChannelSerial("testChannel", "testBizSerial")).thenReturn(Arrays.asList(order1, order2));

        List<RepayIncomeOrderVo> incomeList = Arrays.asList(new RepayIncomeOrderVo());
        when(repayService.getRepayIncomeInfo("testBizSerial", "testUid")).thenReturn(incomeList);

        // Act
        RepayResultBo result = repayApiService.repayIncome(input);

        // Assert
        assertNotNull(result);
        assertEquals(RepayOrderStatusEnum.PROCESSING, result.getRepayOrderStatusEnum());
    }
}
