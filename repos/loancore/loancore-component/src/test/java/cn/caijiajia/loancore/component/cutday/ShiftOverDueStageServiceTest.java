package cn.caijiajia.loancore.component.cutday;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.bo.cutday.ShiftOverDueStageBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeExtraInfoBO;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.monitor.LogMonitorService;
import cn.caijiajia.loancore.component.service.cutday.ShiftOverDueStageService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import com.alibaba.fastjson.JSONObject;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ShiftOverDueStageServiceTest extends BaseTestWithoutSpring {
    @InjectMocks
    private ShiftOverDueStageService shiftOverDueStageService;
    @Spy
    private TermManager termManager;
    @Spy
    private LoanManager loanManager;
    @Spy
    private LedgerManager ledgerManager;
    @Spy
    private LoanCheckManager loanCheckManager;
    @Mock
    private LogMonitorService logMonitorService;

    @Test
    public void shiftOverdueStage() {
        /**
         * 还款日当日
         */
        mock();
        ShiftOverDueStageBO stageBO = initData(LocalDate.of(2024, 11, 10), "case1");
        CutDayResult cutDayResult = shiftOverDueStageService.shiftOverdueStage(stageBO);
        Assert.assertNotNull(cutDayResult);
        Assert.assertTrue(cutDayResult.getLoanCodeDOS().isEmpty());
        Assert.assertTrue(cutDayResult.getTermLogDOS().isEmpty());
    }

    @Test
    public void testOrder(){
        List<OverDueStage> overDueStages = Lists.newArrayList(OverDueStage.M1, OverDueStage.M0, OverDueStage.M2);
        OverDueStage s = overDueStages.stream().max(Comparator.naturalOrder()).get();
        System.out.println(s);
    }

    @Test
    public void overdueOneDays() {
        /**
         * 第二期还款日下一天
         */
        mock();
        ShiftOverDueStageBO stageBO = initData(LocalDate.of(2024, 11, 11), "case1");
        CutDayResult cutDayResult = shiftOverDueStageService.shiftOverdueStage(stageBO);
        Assert.assertNotNull(cutDayResult);
        Map<Integer, TermDO> map = stageBO.getTermDOList().stream().collect(Collectors.toMap(TermDO::getTermNo, Function.identity()));
        TermDO termDO = map.get(2);

        Assert.assertEquals(termDO.getOverdueDays(), Integer.valueOf(1));
        Assert.assertEquals(termDO.getHstMaxOverdueDays(), Integer.valueOf(1));
        Assert.assertEquals(termDO.getOverdueStage(), OverDueStage.M1);
        Assert.assertEquals(termDO.getHstMaxOverdueStage(), OverDueStage.M1);

        LoanDO loanDO = stageBO.getLoanDO();
        Assert.assertEquals(loanDO.getOverdueDays(), Integer.valueOf(1));
        Assert.assertEquals(loanDO.getCutOverDueStage(), OverDueStage.M1);
        Assert.assertEquals(loanDO.getOverDueStage(), OverDueStage.M1);


        List<LoanCodeDO> loanCodeDOS = cutDayResult.getLoanCodeDOS();
        Assert.assertEquals(loanCodeDOS.size(), 4);
        Assert.assertEquals(loanCodeDOS.get(0).getLoanCode(), "8001");

        LoanLogDO loanLogDO = cutDayResult.getLoanLogDO();
        Assert.assertNotNull(loanLogDO);
        Assert.assertEquals(loanLogDO.getPostOverdueStatus(), OverDueStage.M1);

        Assert.assertEquals(cutDayResult.getTermLogDOS().size(), 1);
        TermLogDO termLogDO = cutDayResult.getTermLogDOS().get(0);
        Assert.assertNotNull(termLogDO);
        Assert.assertEquals(termLogDO.getAdjustType(), LoanEventEnum.SHIFT_EXCEED_STATUS);
        Assert.assertEquals(termLogDO.getPreOverdueStatus(), OverDueStage.M0);
        Assert.assertEquals(termLogDO.getPostOverdueStatus(), OverDueStage.M1);

    }

    @Test
    public void overdueOneDays2() {
        /**
         * 第三期还款日下一天
         */
        mock();
        ShiftOverDueStageBO stageBO = initData(LocalDate.of(2024, 12, 11), "case1");
        CutDayResult cutDayResult = shiftOverDueStageService.shiftOverdueStage(stageBO);
        Assert.assertNotNull(cutDayResult);
        Map<Integer, TermDO> map = stageBO.getTermDOList().stream().collect(Collectors.toMap(TermDO::getTermNo, Function.identity()));

        TermDO termDO = map.get(2);
        Assert.assertEquals(termDO.getOverdueDays(), Integer.valueOf(31));
        Assert.assertEquals(termDO.getHstMaxOverdueDays(), Integer.valueOf(31));
        Assert.assertEquals(termDO.getOverdueStage(), OverDueStage.M2);
        Assert.assertEquals(termDO.getHstMaxOverdueStage(), OverDueStage.M2);

        termDO = map.get(3);
        Assert.assertEquals(termDO.getOverdueDays(), Integer.valueOf(1));
        Assert.assertEquals(termDO.getHstMaxOverdueDays(), Integer.valueOf(1));
        Assert.assertEquals(termDO.getOverdueStage(), OverDueStage.M1);
        Assert.assertEquals(termDO.getHstMaxOverdueStage(), OverDueStage.M1);

        LoanDO loanDO = stageBO.getLoanDO();
        Assert.assertEquals(loanDO.getOverdueDays(), Integer.valueOf(31));
        Assert.assertEquals(loanDO.getCutOverDueStage(), OverDueStage.M2);
        Assert.assertEquals(loanDO.getOverDueStage(), OverDueStage.M2);

        List<LoanCodeDO> loanCodeDOS = cutDayResult.getLoanCodeDOS();
        Assert.assertEquals(loanCodeDOS.size(), 4);
        loanCodeDOS.forEach(loanCodeDO -> {
            Assert.assertEquals(loanCodeDO.getBillCutDayExceedStatus(), OverDueStage.M2.name());
            Assert.assertEquals(loanCodeDO.getLoanCode(), "8001");
        });

        LoanLogDO loanLogDO = cutDayResult.getLoanLogDO();
        Assert.assertNotNull(loanLogDO);
        Assert.assertEquals(loanLogDO.getPostOverdueStatus(), OverDueStage.M2);

        Assert.assertEquals(cutDayResult.getTermLogDOS().size(), 2);
        TermLogDO termLogDO = cutDayResult.getTermLogDOS().get(0);
        Assert.assertNotNull(termLogDO);
        Assert.assertEquals(termLogDO.getAdjustType(), LoanEventEnum.SHIFT_EXCEED_STATUS);
        Assert.assertEquals(termLogDO.getPreOverdueStatus(), OverDueStage.M0);
        Assert.assertEquals(termLogDO.getPostOverdueStatus(), OverDueStage.M2);

        termLogDO = cutDayResult.getTermLogDOS().get(1);
        Assert.assertNotNull(termLogDO);
        Assert.assertEquals(termLogDO.getAdjustType(), LoanEventEnum.SHIFT_EXCEED_STATUS);
        Assert.assertEquals(termLogDO.getPreOverdueStatus(), OverDueStage.M0);
        Assert.assertEquals(termLogDO.getPostOverdueStatus(), OverDueStage.M1);
    }

    @Test
    public void overdueOneDays3() {
        /**
         * 向前结转，订单日切前值M1,第一期结清，第一期到期日后一天结转
         */
        mock();
        ShiftOverDueStageBO stageBO = initData(LocalDate.of(2024, 10, 11), "shift/pre_shift");

        CutDayResult cutDayResult = shiftOverDueStageService.shiftOverdueStage(stageBO);
        Assert.assertNotNull(cutDayResult);
        Map<Integer, TermDO> map = stageBO.getTermDOList().stream().collect(Collectors.toMap(TermDO::getTermNo, Function.identity()));

        TermDO termDO = map.get(2);
        Assert.assertEquals(termDO.getOverdueDays(), Integer.valueOf(0));
        Assert.assertEquals(termDO.getHstMaxOverdueDays(), Integer.valueOf(0));
        Assert.assertEquals(termDO.getOverdueStage(), OverDueStage.M0);
        Assert.assertEquals(termDO.getHstMaxOverdueStage(), OverDueStage.M0);

        termDO = map.get(3);
        Assert.assertEquals(termDO.getOverdueDays(), Integer.valueOf(0));
        Assert.assertEquals(termDO.getHstMaxOverdueDays(), Integer.valueOf(0));
        Assert.assertEquals(termDO.getOverdueStage(), OverDueStage.M0);
        Assert.assertEquals(termDO.getHstMaxOverdueStage(), OverDueStage.M0);

        LoanDO loanDO = stageBO.getLoanDO();
        Assert.assertEquals(loanDO.getOverdueDays(), Integer.valueOf(0));
        Assert.assertEquals(loanDO.getCutOverDueStage(), OverDueStage.M0);
        Assert.assertEquals(loanDO.getOverDueStage(), OverDueStage.M0);
        Assert.assertEquals(loanDO.getPaidPrin(),map.get(1).getPaidPrin());
        Assert.assertEquals(loanDO.getPaidInt(),map.get(1).getPaidInt());
        Assert.assertEquals(loanDO.getPaidAmt(),map.get(1).getPaidAmt());

        List<LoanCodeDO> loanCodeDOS = cutDayResult.getLoanCodeDOS();
        Assert.assertEquals(loanCodeDOS.size(), 4);
        loanCodeDOS.forEach(loanCodeDO -> {
            Assert.assertEquals(loanCodeDO.getBillCutDayExceedStatus(), OverDueStage.M0.name());
            Assert.assertEquals(JSONObject.parseObject(loanCodeDO.getExtraInfo(), LoanCodeExtraInfoBO.class).getPreCutDayOverdueStage(), OverDueStage.M1.name());
            Assert.assertEquals(loanCodeDO.getLoanCode(), "8002");
        });
        LoanLogDO loanLogDO = cutDayResult.getLoanLogDO();
        Assert.assertNotNull(loanLogDO);
        Assert.assertEquals(OverDueStage.M0, loanLogDO.getPreOverdueStatus());
        Assert.assertEquals(OverDueStage.M0, loanLogDO.getPostOverdueStatus());
        Assert.assertEquals(OverDueStage.M1, loanLogDO.getPreCutdayExceedStatus());
        Assert.assertEquals(OverDueStage.M0, loanLogDO.getPostCutdayExceedStatus());

        Assert.assertEquals(cutDayResult.getTermLogDOS().size(), 0);
    }

    @Test
    public void overdueOneDays4() {
        /**
         * 包含罚息的结转，第一期还清，第三期到期日后一天结转
         */
        mock();
        ShiftOverDueStageBO stageBO = initData(LocalDate.of(2024, 12, 11), "shift/penalty_shift");
        CutDayResult cutDayResult = shiftOverDueStageService.shiftOverdueStage(stageBO);
        Assert.assertNotNull(cutDayResult);
        Map<Integer, TermDO> map = stageBO.getTermDOList().stream().collect(Collectors.toMap(TermDO::getTermNo, Function.identity()));

        TermDO termDO = map.get(2);
        Assert.assertEquals(termDO.getOverdueDays(), Integer.valueOf(31));
        Assert.assertEquals(termDO.getHstMaxOverdueDays(), Integer.valueOf(31));
        Assert.assertEquals(termDO.getOverdueStage(), OverDueStage.M2);
        Assert.assertEquals(termDO.getHstMaxOverdueStage(), OverDueStage.M2);

        termDO = map.get(3);
        Assert.assertEquals(termDO.getOverdueDays(), Integer.valueOf(1));
        Assert.assertEquals(termDO.getHstMaxOverdueDays(), Integer.valueOf(1));
        Assert.assertEquals(termDO.getOverdueStage(), OverDueStage.M1);
        Assert.assertEquals(termDO.getHstMaxOverdueStage(), OverDueStage.M1);

        LoanDO loanDO = stageBO.getLoanDO();
        Assert.assertEquals(loanDO.getOverdueDays(), Integer.valueOf(31));
        Assert.assertEquals(loanDO.getCutOverDueStage(), OverDueStage.M2);
        Assert.assertEquals(loanDO.getOverDueStage(), OverDueStage.M2);

        List<LoanCodeDO> loanCodeDOS = cutDayResult.getLoanCodeDOS();
        Assert.assertEquals(loanCodeDOS.size(), 5);
        loanCodeDOS.forEach(loanCodeDO -> {
            Assert.assertEquals(loanCodeDO.getBillCutDayExceedStatus(), OverDueStage.M2.name());
            Assert.assertEquals(JSONObject.parseObject(loanCodeDO.getExtraInfo(), LoanCodeExtraInfoBO.class).getPreCutDayOverdueStage(), OverDueStage.M1.name());
            Assert.assertEquals(loanCodeDO.getLoanCode(), "8001");
        });
        LoanLogDO loanLogDO = cutDayResult.getLoanLogDO();
        Assert.assertNotNull(loanLogDO);
        Assert.assertEquals(OverDueStage.M1, loanLogDO.getPreOverdueStatus());
        Assert.assertEquals(OverDueStage.M2, loanLogDO.getPostOverdueStatus());
        Assert.assertEquals(OverDueStage.M1, loanLogDO.getPreCutdayExceedStatus());
        Assert.assertEquals(OverDueStage.M2, loanLogDO.getPostCutdayExceedStatus());

        Assert.assertEquals(2, cutDayResult.getTermLogDOS().size());
    }

    @Test
    public void overdueOneDays5() {
        /**
         * 订单日切逾期状态不变时，继续统计借据、分期汇总信息（到期日等）
         */
        mock();
        ShiftOverDueStageBO stageBO = initData(LocalDate.of(2024, 12, 11), "shift/penalty_shift");
        stageBO.getLoanDO().setCutOverDueStage(OverDueStage.M2);
        CutDayResult cutDayResult = shiftOverDueStageService.shiftOverdueStage(stageBO);
        Assert.assertNotNull(cutDayResult);
        Map<Integer, TermDO> map = stageBO.getTermDOList().stream().collect(Collectors.toMap(TermDO::getTermNo, Function.identity()));

        TermDO termDO = map.get(2);
        Assert.assertEquals(termDO.getOverdueDays(), Integer.valueOf(31));
        Assert.assertEquals(termDO.getHstMaxOverdueDays(), Integer.valueOf(31));
        Assert.assertEquals(termDO.getOverdueStage(), OverDueStage.M2);
        Assert.assertEquals(termDO.getHstMaxOverdueStage(), OverDueStage.M2);

        termDO = map.get(3);
        Assert.assertEquals(termDO.getOverdueDays(), Integer.valueOf(1));
        Assert.assertEquals(termDO.getHstMaxOverdueDays(), Integer.valueOf(1));
        Assert.assertEquals(termDO.getOverdueStage(), OverDueStage.M1);
        Assert.assertEquals(termDO.getHstMaxOverdueStage(), OverDueStage.M1);

        LoanDO loanDO = stageBO.getLoanDO();
        Assert.assertEquals(loanDO.getOverdueDays(), Integer.valueOf(31));
        Assert.assertEquals(loanDO.getCutOverDueStage(), OverDueStage.M2);
        Assert.assertEquals(loanDO.getOverDueStage(), OverDueStage.M2);

        List<LoanCodeDO> loanCodeDOS = cutDayResult.getLoanCodeDOS();
        Assert.assertEquals(loanCodeDOS.size(), 0);
        LoanLogDO loanLogDO = cutDayResult.getLoanLogDO();
        Assert.assertNotNull(loanLogDO);
        Assert.assertEquals(loanLogDO.getPreOverdueStatus(),OverDueStage.M1);
        Assert.assertEquals(loanLogDO.getPostOverdueStatus(),OverDueStage.M2);
        Assert.assertEquals(loanLogDO.getPreCutdayExceedStatus(),OverDueStage.M2);
        Assert.assertEquals(loanLogDO.getPostCutdayExceedStatus(),OverDueStage.M2);

        Assert.assertEquals(2, cutDayResult.getTermLogDOS().size());
    }


    private ShiftOverDueStageBO initData(LocalDate bizDate, String folder) {
        List<LoanDO> loanBOList = readFileList("cutday/" + folder + "/loan.json", LoanDO.class);
        LoanDO loanDO = loanBOList.get(0);
        List<TermDO> termList = readFileList("cutday/" + folder + "/term.json", TermDO.class);
        ShiftOverDueStageBO stageBO = new ShiftOverDueStageBO();
        stageBO.setBizDate(bizDate);
        stageBO.setLoanDO(loanDO);
        stageBO.setTermDOList(termList);
        LedgerSeqDO ledgerSeqDO = new LedgerSeqDO().setBillNo(loanDO.getBillNo()).setUid(loanDO.getUid()).setEventId(1);
        Map<String, LedgerSeqDO> ledgerSeqDOMap = new HashMap<>();
        ledgerSeqDOMap.put(loanDO.getBillNo(), ledgerSeqDO);
        stageBO.setCurrentLedgerSeqMap(ledgerSeqDOMap);

        stageBO.setLoanCodeConfigMap(ConfigMockUtil.mockCodeConfig());
        return stageBO;
    }

    private void mock() {
        ReflectionTestUtils.setField(shiftOverDueStageService, "termManager", termManager);
        ReflectionTestUtils.setField(shiftOverDueStageService, "loanManager", loanManager);
        ReflectionTestUtils.setField(shiftOverDueStageService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(shiftOverDueStageService, "loanCheckManager", loanCheckManager);
        ReflectionTestUtils.setField(loanCheckManager, "logMonitorService", logMonitorService);
    }

}
