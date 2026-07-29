package cn.caijiajia.lendengine.producer;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.lendengine.configuration.Configs;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KafkaLendCostProducerTest {

    @Mock
    private Configs mockConfigs;
    @Mock
    private LendEngineTrackingProducer mockTrackingProducer;

    @InjectMocks
    private KafkaLendCostProducer kafkaLendCostProducerUnderTest;

    @Test
    void testSend() {
        // Setup
        final TrackingMessage trackingMessage = TrackingMessage.builder().build();
        when(mockConfigs.getLendCostKafkaGrayConfig()).thenReturn(0);

        // Run the test
        kafkaLendCostProducerUnderTest.send(trackingMessage, "bizId");

        // Verify the results
        verify(mockTrackingProducer).calc(TrackingMessage.builder().build());
    }
}
