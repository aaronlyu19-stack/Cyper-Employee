package cn.caijiajia.hbloandeal.service.lendv4;

import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.domain.LendOperationRecord;
import cn.caijiajia.hbloandeal.domain.LendOperationRecordExample;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.mapper.LendOperationRecordMapper;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeadLineInterceptTest {

    @Mock
    private LendUpgradeConfigs mockConfigs;
    @Mock
    private TryLendV4Manage mockTryLendV4Manage;
    @Mock
    private LendOperationRecordService mockOperationRecordService;
    @Mock
    private LendOperationRecordMapper mockLendOperationRecordMapper;

    @InjectMocks
    private DeadLineIntercept deadLineInterceptUnderTest;

    @Test
    void testDeadLineIntercept() {
        // Setup
        // Configure LendOperationRecordService.queryRecord(...).
        final LendOperationRecord lendOperationRecord = new LendOperationRecord();
        lendOperationRecord.setId(0L);
        lendOperationRecord.setUid("uid");
        lendOperationRecord.setLoanLifeToken("loanLifeToken");
        lendOperationRecord.setReasonCode("reasonCode");
        lendOperationRecord.setReasonDesc("reasonDesc");
        when(mockOperationRecordService.queryRecord("loanLifeToken")).thenReturn(lendOperationRecord);

        when(mockConfigs.getDeadLineConfirmInfo()).thenReturn(new HashMap<>());
        when(mockTryLendV4Manage.hitLendV4Gray("loanLifeToken", "accountType",
                LendSchemeSceneEnum.LEND_RESULT_PAGE)).thenReturn(false);

        // Run the test
        final ConfirmInfo result = deadLineInterceptUnderTest.deadLineIntercept("lendStep", "loanLifeToken",
                "accountType", LendSchemeSceneEnum.LEND_RESULT_PAGE);

        // Verify the results
        verify(mockLendOperationRecordMapper).updateByExampleSelective(any(LendOperationRecord.class),
                any(LendOperationRecordExample.class));
    }

    @Test
    void testBuildHbDSIntercept() {
        // Setup
        when(mockConfigs.getDeadLineConfirmInfo()).thenReturn(new HashMap<>());

        // Run the test
        final ConfirmInfo result = deadLineInterceptUnderTest.buildHbDSIntercept();

        // Verify the results
    }

    @Test
    void testHasHbDSChannel() {
        assertThat(deadLineInterceptUnderTest.hasHbDSChannel()).isFalse();
    }

    @Test
    void testBuildMainIntercept() {
        // Setup
        when(mockConfigs.getDeadLineConfirmInfo()).thenReturn(new HashMap<>());

        // Run the test
        final ConfirmInfo result = deadLineInterceptUnderTest.buildMainIntercept();

        // Verify the results
    }
}
