package cn.caijiajia.hbloandeal.aspect;

import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.hbloandeal.annotation.CostTimeAopSlice;
import cn.caijiajia.hbloandeal.common.bo.LendCostContext;
import cn.caijiajia.hbloandeal.common.bo.LendCostTimingRecord;
import cn.caijiajia.hbloandeal.producer.KafkaLendCostProducer;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CostTimeAopSliceAspectTest {

    @Mock
    private KafkaLendCostProducer mockProducer;
    @Mock
    private LendV2CacheService mockCacheService;

    @InjectMocks
    private CostTimeAopSliceAspect costTimeAopSliceAspectUnderTest;

    @Test
    void testAnnotationAspect() {
        costTimeAopSliceAspectUnderTest.annotationAspect(null);
    }

    @Test
    void testDoAround() throws Throwable {
        // Setup
        final ProceedingJoinPoint joinPoint = null;
        final CostTimeAopSlice costTimeAopSlice = null;

        // Configure LendV2CacheService.queryLendCostContext(...).
        final LendCostContext context = LendCostContext.builder()
                .bizId("bizId")
                .bizType("bizType")
                .accountType("accountType")
                .lendType("lendType")
                .lendScene("lendScene")
                .build();

        when(mockCacheService.getAccountType("loanLifeToken")).thenReturn("accountType");
        when(mockCacheService.getBizType("loanLifeToken")).thenReturn("bizType");

        // Run the test
        final Object result = costTimeAopSliceAspectUnderTest.doAround(joinPoint, costTimeAopSlice);

        // Verify the results
        verify(mockProducer).sendAsync("msgInfo");
    }

    @Test
    void testDoTimingProcess() {
        // Setup
        // Configure LendV2CacheService.queryLendCostContext(...).
        final LendCostContext context = LendCostContext.builder()
                .bizId("bizId")
                .bizType("bizType")
                .accountType("accountType")
                .lendType("lendType")
                .lendScene("lendScene")
                .build();

        when(mockCacheService.getAccountType("loanLifeToken")).thenReturn("accountType");
        when(mockCacheService.getBizType("loanLifeToken")).thenReturn("bizType");

        // Run the test
        costTimeAopSliceAspectUnderTest.doTimingProcess(new Object[]{"args"}, "methodName", 0L);

        // Verify the results
        verify(mockProducer).sendAsync("msgInfo");
    }

    @Test
    void testSendKafka() {
        // Setup
        final LendCostTimingRecord record = LendCostTimingRecord.builder()
                .uid("uid")
                .bizId("bizId")
                .parentBizId("bizId")
                .loanLifeToken("loanLifeToken")
                .cjjId("cjjId")
                .osType("osType")
                .innerVersion("innerVersion")
                .borrowVersion("borrowVersion")
                .channel("channel")
                .bizType("bizType")
                .accountType("accountType")
                .lendType("lendType")
                .lendScene("lendScene")
                .lendStep("lendStep")
                .nodeName("nodeName")
                .level("level")
                .interval("interval")
                .createdAt("createdAt")
                .updatedAt("updatedAt")
                .build();

        // Run the test
        costTimeAopSliceAspectUnderTest.sendKafka(record, "accountType", "bizType", "lendType", "lendStep", "lendScene",
                "level", 0L, "nodeName", TrackingEventCode.TRADE_SERVER_TRIALBANKRATE);

        // Verify the results
        verify(mockProducer).sendAsync("msgInfo");
    }
}
