package cn.caijiajia.lendengine.producer;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.bizevent.enums.TrackingHierarchy;
import cn.caijiajia.bizevent.enums.TrackingStatus;
import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LendEngineTrackingProducerTest {

    @Mock
    private TrackingProducer mockTrackingProducer;

    @InjectMocks
    private LendEngineTrackingProducer lendEngineTrackingProducerUnderTest;

    @Test
    void testCalc() {
        // Setup
        final TrackingMessage trackingMessage = TrackingMessage.builder()
                .eventCode(TrackingEventCode.LOAN_SRV_API_FUNDCORE_TRIAL_FAILED)
                .eventHierarchy(TrackingHierarchy.BFF)
                .eventVersion(0)
                .eventTime(0L)
                .bizActionCode("bizActionCode")
                .duration(0L)
                .bizBehaviorId("bizBehaviorId")
                .uid("e7fbf06f-e425-4a8d-8d86-c9fc0c3dfcfc")
                .cjjId("cjjId")
                .status(TrackingStatus.SUCCESS)
                .ext1("assetId")
                .ext2("fieldName")
                .ext3("fieldValue")
                .ext4("userValue1")
                .ext5("userValue2")
                .build();

        // Run the test
        lendEngineTrackingProducerUnderTest.calc(trackingMessage);

        // Verify the results
        verify(mockTrackingProducer).sendAsync(TrackingMessage.builder()
                .eventCode(TrackingEventCode.LOAN_SRV_API_FUNDCORE_TRIAL_FAILED)
                .eventHierarchy(TrackingHierarchy.BFF)
                .eventVersion(0)
                .eventTime(0L)
                .bizActionCode("bizActionCode")
                .duration(0L)
                .bizBehaviorId("bizBehaviorId")
                .uid("e7fbf06f-e425-4a8d-8d86-c9fc0c3dfcfc")
                .cjjId("cjjId")
                .status(TrackingStatus.SUCCESS)
                .ext1("assetId")
                .ext2("fieldName")
                .ext3("fieldValue")
                .ext4("userValue1")
                .ext5("userValue2")
                .build());
    }

    @Test
    void testBuildTracking() {
        // Setup
        final LendRouteContextV3 context = LendRouteContextV3.builder()
                .bizDuration(0L)
                .build();
        final TrackingMessage expectedResult = TrackingMessage.builder()
                .eventCode(TrackingEventCode.LOAN_SRV_API_FUNDCORE_TRIAL_FAILED)
                .eventHierarchy(TrackingHierarchy.BFF)
                .eventVersion(0)
                .eventTime(0L)
                .bizActionCode("bizActionCode")
                .duration(0L)
                .bizBehaviorId("bizBehaviorId")
                .uid("e7fbf06f-e425-4a8d-8d86-c9fc0c3dfcfc")
                .cjjId("cjjId")
                .status(TrackingStatus.SUCCESS)
                .ext1("assetId")
                .ext2("fieldName")
                .ext3("fieldValue")
                .ext4("userValue1")
                .ext5("userValue2")
                .build();

        // Run the test
        final TrackingMessage result = lendEngineTrackingProducerUnderTest.buildTracking(context, "assetId",
                "fieldName", "fieldValue", "userValue1", "userValue2", "e7fbf06f-e425-4a8d-8d86-c9fc0c3dfcfc",
                "bizBehaviorId", TrackingEventCode.LOAN_SRV_API_FUNDCORE_TRIAL_FAILED, "bizActionCode", null);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }
}
