package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSchemeReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSubmitReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSureReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreTryLendReq;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LendPreProcessRecordServiceTest {

    private LendPreProcessRecordService lendPreProcessRecordServiceUnderTest;

    @BeforeEach
    void setUp() {
        lendPreProcessRecordServiceUnderTest = new LendPreProcessRecordService();
    }

    @Test
    void testTryLendRecord() {
        // Setup
        final PreTryLendReq req = PreTryLendReq.builder()
                .uid("uid")
                .accountType("accountType")
                .bizType("bizType")
                .lendType("lendType")
                .loanLifeToken("bizSerial")
                .lendV5Flag(false)
                .build();

        // Run the test
        lendPreProcessRecordServiceUnderTest.tryLendRecord(req);

        // Verify the results
    }

    @Test
    void testSchemeLendRecord() {
        // Setup
        final PreSchemeReq req = PreSchemeReq.builder()
                .lendType("lendType")
                .bizType("bizType")
                .uid("uid")
                .lendAmount(0)
                .loanLifeToken("bizSerial")
                .repaymentWayType("repaymentWayType")
                .stage(0)
                .lendV5Flag(false)
                .build();

        // Run the test
        lendPreProcessRecordServiceUnderTest.schemeLendRecord(req);

        // Verify the results
    }

    @Test
    void testSubmitLendRecord() {
        // Setup
        final PreSubmitReq req = PreSubmitReq.builder()
                .uid("uid")
                .lendType("lendType")
                .loanLifeToken("bizSerial")
                .bizType("bizType")
                .lendV5Flag(false)
                .build();

        // Run the test
        lendPreProcessRecordServiceUnderTest.submitLendRecord(req);

        // Verify the results
    }

    @Test
    void testSureLendRecord() {
        // Setup
        final PreSureReq req = PreSureReq.builder()
                .uid("uid")
                .bizType("bizType")
                .lendAmount(0)
                .stage(0)
                .loanLifeToken("bizSerial")
                .repaymentWayType("repaymentWayType")
                .lendType("lendType")
                .lendV5Flag(false)
                .build();

        // Run the test
        lendPreProcessRecordServiceUnderTest.sureLendRecord(req);

        // Verify the results
    }

    @Test
    void testSendMetricsLogger() {
        // Setup
        final LendPrepositionRecord record = LendPrepositionRecord.builder()
                .uid("uid")
                .cjjId("cjjId")
                .osType("osType")
                .innVer("innVer")
                .borrowVersion("borrowVersion")
                .bsyType("bsyType")
                .accountTypeLink("accountTypeLink")
                .createdAt("createdAt")
                .updatedAt("updatedAt")
                .lendProcessVersion("lendProcessVersion")
                .lendStep("lendStep")
                .bizSerial("bizSerial")
                .lendAmount("lendAmount")
                .stage("stage")
                .repayType("repayType")
                .appChannel("appChannel")
                .lendType("lendType")
                .build();

        // Run the test
        lendPreProcessRecordServiceUnderTest.sendMetricsLogger(record);

        // Verify the results
    }
}
