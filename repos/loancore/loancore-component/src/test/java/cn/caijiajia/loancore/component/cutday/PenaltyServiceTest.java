package cn.caijiajia.loancore.component.cutday;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.bo.cutday.PenaltyBO;
import cn.caijiajia.loancore.component.bo.cutday.PenaltyConfig;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.monitor.LogMonitorService;
import cn.caijiajia.loancore.component.service.cutday.PenaltyService;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.config.parameter.bean.PenParameter;
import cn.caijiajia.loancore.dal.dao.domain.*;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PenaltyServiceTest extends BaseTestWithoutSpring {
    @InjectMocks
    private PenaltyService penaltyService;
    @Spy
    private TermManager termManager;
    @Spy
    private LoanManager loanManager;
    @Spy
    private LedgerManager ledgerManager;
    @Spy
    private LoanCheckManager loanCheckManager;

    @Spy
    private LogMonitorService logMonitorService;
    @Spy
    private LoanCodeOperationService loanCodeOperationService;
    @Mock
    private Configs configs;

    private void mock() {
        ReflectionTestUtils.setField(penaltyService, "termManager", termManager);
        ReflectionTestUtils.setField(penaltyService, "loanManager", loanManager);
        ReflectionTestUtils.setField(penaltyService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(penaltyService, "loanCheckManager", loanCheckManager);
        ReflectionTestUtils.setField(loanCheckManager, "logMonitorService", logMonitorService);
        ReflectionTestUtils.setField(penaltyService, "loanCodeOperationService", loanCodeOperationService);
        ReflectionTestUtils.setField(penaltyService, "loanCodeOperationService", loanCodeOperationService);
        ReflectionTestUtils.setField(loanCodeOperationService, "configs", configs);
        Map<String, List<String>> termExtComponentAmountTypes = new HashMap<String, List<String>>() {{
            put("ORIG", Lists.newArrayList("UN_ACCTING","ACCTING"));
            put("SCHD", Lists.newArrayList("UN_ACCTING"));
            put("ADJUST", Lists.newArrayList("UN_ACCTING","ACCTING"));
            put("ORIG_REBATE", Lists.newArrayList("PRINCIPAL","INTEREST","GUARANTEE_FEE","ADV_SETTLE_FEE"));
            put("SCHD_REBATE", Lists.newArrayList("PRINCIPAL","INTEREST","GUARANTEE_FEE","ADV_SETTLE_FEE"));
            put("REBATED", Lists.newArrayList("PRINCIPAL","INTEREST","GUARANTEE_FEE","ADV_SETTLE_FEE"));
        }};
        Mockito.when(configs.getTermExtComponentAmountTypes()).thenReturn(termExtComponentAmountTypes);

    }

    @Test
    public void penaltyInGrace() {
        /**
         *宽限期最后一天
         */
        mock();
        PenaltyBO penaltyBO = initData(LocalDate.of(2024, 11, 14), "cutday/case1", 3);
        Map<Integer, TermDO> map = penaltyBO.getTermDOList().stream().collect(Collectors.toMap(TermDO::getTermNo, Function.identity()));
        TermDO termDO = map.get(2);
        termDO.setAcruPen(0);
        termDO.setSchdTotalPen(0);
        termDO.setUnpaidPen(0);
        termDO.setLastPenAt(LocalDate.of(2024, 11, 13));
        //逾期3天，宽限期最后一天
        termDO.setOverdueDays(3);
        CutDayResult penalty = penaltyService.penalty(penaltyBO);
        Assert.assertTrue(penalty.getLoanCodeDOS().isEmpty());
        Assert.assertTrue(penalty.getTermLogDOS().isEmpty());
        Assert.assertEquals(termDO.getAcruPen(), Integer.valueOf(67));
        Assert.assertEquals(Integer.valueOf(0), termDO.getSchdTotalPen());
        Assert.assertEquals(Integer.valueOf(0), termDO.getUnpaidPen());
        Assert.assertEquals(termDO.getLastPenAt(), penaltyBO.getBizDate());
    }

    @Test
    public void penaltyOutGrace() {
        /**
         *宽限期后第一天
         */
        mock();
        PenaltyBO penaltyBO = initData(LocalDate.of(2024, 11, 14), "cutday/case1", 3);
        Map<Integer, TermDO> map = penaltyBO.getTermDOList().stream().collect(Collectors.toMap(TermDO::getTermNo, Function.identity()));
        TermDO termDO = map.get(2);
        termDO.setAcruPen(10);
        termDO.setSchdTotalPen(0);
        termDO.setUnpaidPen(0);
        termDO.setLastPenAt(penaltyBO.getBizDate().minusDays(1));
        //逾期3天，宽限期最后一天
        termDO.setOverdueDays(4);
        CutDayResult penalty = penaltyService.penalty(penaltyBO);
        Assert.assertEquals(termDO.getAcruPen(), Integer.valueOf(0));
        Assert.assertEquals(Integer.valueOf(77), termDO.getSchdTotalPen());
        Assert.assertEquals(Integer.valueOf(77), termDO.getUnpaidPen());
        Assert.assertEquals(termDO.getLastPenAt(), penaltyBO.getBizDate());

        LoanCodeDO loanCodeDO = penalty.getLoanCodeDOS().get(0);
        Assert.assertEquals("2010", loanCodeDO.getLoanCode());
        Assert.assertEquals(77, loanCodeDO.getAmount());

        LoanLogDO loanLogDO = penalty.getLoanLogDO();
        Assert.assertNotNull(loanLogDO);
        Assert.assertEquals(LoanEventEnum.INTEREST_AND_LATE_FEE, loanLogDO.getAdjustType());

        TermLogDO termLogDO = penalty.getTermLogDOS().get(0);
        Assert.assertNotNull(termLogDO);
        Assert.assertEquals(termLogDO.getPreUnpaidPen(), Integer.valueOf(0));
        Assert.assertEquals(termLogDO.getPostUnpaidPen(), Integer.valueOf(77));
        Assert.assertEquals(termLogDO.getPreSchdTotalPen(), Integer.valueOf(0));
        Assert.assertEquals(termLogDO.getPostSchdTotalPen(), Integer.valueOf(77));
        Assert.assertEquals(termLogDO.getPostPaidPen(), Integer.valueOf(0));
    }


    private PenaltyBO initData(LocalDate bizDate, String folder, int graceDays) {
        List<LoanDO> loanBOList = readFileList(folder + "/loan.json", LoanDO.class);
        LoanDO loanDO = loanBOList.get(0);
        List<TermDO> termList = readFileList(folder + "/term.json", TermDO.class);
        PenaltyBO penaltyBO = new PenaltyBO();
        penaltyBO.setBizDate(bizDate);
        penaltyBO.setLoanDO(loanDO);
        penaltyBO.setTermDOList(termList);
        Map<String, LedgerSeqDO> ledgerSeqDOMap = new HashMap<>();
        LedgerSeqDO ledgerSeqDO = new LedgerSeqDO().setBillNo(loanDO.getBillNo()).setUid(loanDO.getUid()).setEventId(1);
        ledgerSeqDOMap.put(loanDO.getBillNo(), ledgerSeqDO);
        penaltyBO.setCurrentLedgerSeqMap(ledgerSeqDOMap);

        PenParameter penParameter = readFile(folder + "/penconfig.json", PenParameter.class);
        penaltyBO.setPenaltyConfig(new PenaltyConfig().setPenGraceDays(graceDays).setPenParameter(penParameter));
        penaltyBO.setLoanCodeConfigMap(ConfigMockUtil.mockCodeConfig());
        return penaltyBO;
    }
}
