package cn.caijiajia.loancore.component.cutday;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.bo.cutday.OutAccountBO;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.service.cutday.OutAccountService;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/11/8 11:32 AM
 */
public class OutAccountServiceTest extends BaseTestWithoutSpring {

    @InjectMocks
    private OutAccountService outAccountService;
    @Spy
    private RepayMapperProxy repayMapperProxy;
    @Spy
    private LedgerManager ledgerManager;

    @Override
    public void initData() {
        super.initData();
        ReflectionTestUtils.setField(outAccountService, "ledgerManager", ledgerManager);
    }

    /**
     * 不出账。第1期退货，2、3期未还，第2期到期日当天
     */
    @Test
    public void testOutAccount1() {
        LocalDate bizDate = LocalDate.of(2024, 11, 10);
        String folder = "case1";
        OutAccountBO outAccountBO = mockData(folder, bizDate);
        LoanDO preLoan = RepayMapper.INSTANCE.copy(outAccountBO.getLoanDO());
        List<TermDO> preTermDO = repayMapperProxy.copyTermDO(outAccountBO.getTermDOList());
        CutDayResult cutDayResult = outAccountService.outAccount(outAccountBO);
        System.out.println(JSONObject.toJSONString(outAccountBO));
        System.out.println(JSONObject.toJSONString(cutDayResult));
        // 未出账，所有值不变
        check(preLoan, outAccountBO.getLoanDO());
        preTermDO.forEach(expectTerm -> check(expectTerm, outAccountBO.getTermDOList().stream().filter(e -> e.getTermNo().equals(expectTerm.getTermNo())).findFirst().orElseThrow(RuntimeException::new)));
        Assert.assertTrue(CollectionUtils.isEmpty(cutDayResult.getLoanCodeDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(cutDayResult.getTermLogDOS()));
        Assert.assertNull(cutDayResult.getLoanLogDO());
    }
    /**
     * 出账。第1期退货，2、3期未还，第3期到期日后一天
     */
    @Test
    public void testOutAccount2() {
        LocalDate bizDate = LocalDate.of(2024, 12, 11);
        String folder = "case1";
        OutAccountBO outAccountBO = mockData(folder, bizDate);
        LoanDO preLoan = RepayMapper.INSTANCE.copy(outAccountBO.getLoanDO());
        Map<String, TermDO> preTermMap = repayMapperProxy.copyTermDO(outAccountBO.getTermDOList()).stream().collect(Collectors.toMap(TermDO::getTermId, e -> e));
        CutDayResult cutDayResult = outAccountService.outAccount(outAccountBO);
        Assert.assertEquals(4, cutDayResult.getLoanCodeDOS().size());
        cutDayResult.getLoanCodeDOS().forEach(e -> {
            TermDO termDO = preTermMap.get(e.getTermId());
            Assert.assertEquals(e.getAmount(), LoanAmtReflectionUtil.getTermIntAmt(termDO, TermComponentType.getByAlias(e.getBalanceComponent()), ComponentAmountType.SCHD));
        });
    }


    /**
     * 出账,第2期到期日后一天，第2期之前已出账，本次第3期出账
     */
    @Test
    public void testOutAccount3() {
        LocalDate bizDate = LocalDate.of(2024, 12, 11);
        String folder = "case1";
        OutAccountBO outAccountBO = mockData(folder, bizDate);
        outAccountBO.getTermDOList().get(1).setOutAccount(Indicator.Y);
        LoanDO preLoan = RepayMapper.INSTANCE.copy(outAccountBO.getLoanDO());
        Map<String, TermDO> preTermMap = repayMapperProxy.copyTermDO(outAccountBO.getTermDOList()).stream().collect(Collectors.toMap(TermDO::getTermId, e -> e));
        CutDayResult cutDayResult = outAccountService.outAccount(outAccountBO);
        Assert.assertEquals(2, cutDayResult.getLoanCodeDOS().size());
        cutDayResult.getLoanCodeDOS().forEach(e -> {
            TermDO termDO = preTermMap.get(e.getTermId());
            Assert.assertEquals(e.getAmount(), LoanAmtReflectionUtil.getTermIntAmt(termDO, TermComponentType.getByAlias(e.getBalanceComponent()), ComponentAmountType.SCHD));
        });
    }

    /**
     * 第1期退货，2、3期未还，第2期到期日后一天,第二期计提10
     */
    @Test
    public void testOutAccount4() {
        LocalDate bizDate = LocalDate.of(2024, 11, 11);
        String folder = "case1";
        OutAccountBO outAccountBO = mockData(folder, bizDate);
        outAccountBO.getTermDOList().forEach(term->{
            if (term.getTermNo() == 1) {
                term.setOutAccount(Indicator.Y);
            }
            if (term.getTermNo() == 2) {
                term.setAcctingInt(10);
            }
        });
        LoanDO preLoan = RepayMapper.INSTANCE.copy(outAccountBO.getLoanDO());
        List<TermDO> preTermDO = repayMapperProxy.copyTermDO(outAccountBO.getTermDOList());
        CutDayResult cutDayResult = outAccountService.outAccount(outAccountBO);
        System.out.println(JSONObject.toJSONString(outAccountBO));
        System.out.println(JSONObject.toJSONString(cutDayResult));
        // 未出账，所有值不变
        check(preLoan, outAccountBO.getLoanDO());
        for (TermDO termDO : outAccountBO.getTermDOList()) {
            if (termDO.getTermNo() == 2) {
                Assert.assertEquals(0, (int) termDO.getAcctingInt());
                Assert.assertEquals(Indicator.Y,termDO.getOutAccount());
            }
        }
        Assert.assertEquals(3, cutDayResult.getLoanCodeDOS().size());
        Assert.assertEquals(1, cutDayResult.getTermLogDOS().size());
    }

    private static OutAccountBO mockData(String folder, LocalDate bizDate) {
        List<LoanDO> loanBOList = readFileList("cutday/" + folder + "/loan.json", LoanDO.class);
        LoanDO loanDO = loanBOList.get(0);
        List<TermDO> termList = readFileList("cutday/" + folder + "/term.json", TermDO.class);

        OutAccountBO outAccountBO = new OutAccountBO();
        outAccountBO.setBizDate(bizDate);
        outAccountBO.setLoanDO(loanDO);
        outAccountBO.setTermDOList(termList);
        outAccountBO.setLoanCodeConfigMap(ConfigMockUtil.mockCodeConfig());
        outAccountBO.setLoanEventMappingConfig(ConfigMockUtil.mockEventMappingConfig().get(LoanEventEnum.OUT_ACCOUNT));
        Map<String, LedgerSeqDO> ledgerSeqDOMap = new HashMap<>();
        LedgerSeqDO ledgerSeqDO = new LedgerSeqDO().setBillNo(loanDO.getBillNo()).setUid(loanDO.getUid()).setEventId(1);
        ledgerSeqDOMap.put(loanDO.getBillNo(), ledgerSeqDO);
        outAccountBO.setCurrentLedgerSeqMap(ledgerSeqDOMap);
        return outAccountBO;
    }

}