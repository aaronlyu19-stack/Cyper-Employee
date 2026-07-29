package cn.caijiajia.loancore.component.service.repay;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.req.RepayTrialReq;
import cn.caijiajia.loancore.common.resp.RepayTrialLoan;
import cn.caijiajia.loancore.common.resp.RepayTrialResp;
import cn.caijiajia.loancore.common.resp.RepayTrialTerm;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.base.BaseBeanMock;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.config.ProcessorConfig;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import org.apache.commons.lang3.ObjectUtils;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class RepayTrialTest extends BaseTestWithoutSpring {
    @InjectMocks
    private RepayService repayService;
    @Mock
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Mock
    private LoanQueryService loanQueryService;
    @Mock
    private TermQueryService termQueryService;
    @Mock
    private ParameterGatewayProxy parameterGatewayProxy;
    @Mock
    private ConfigsProxy configsProxy;

    /**
     * 测试用例包名
     */
    public static final List<String> casePackageNames = Lists.newArrayList();

    static {
        /**
         * 1.本金100000 利息10000
         * 1.单期到期还款
         */
        casePackageNames.add("case1");
        /**
         * 1.第一期到期还款
         * 2.第一期还款日发起 第二期 三期提前结清
         */
        casePackageNames.add("case2");
        /**
         * 1.第一期到期还款
         * 2.第一期还款日后一天发起 第二期 三期提前结清
         */
        casePackageNames.add("case3");
        /**
         * 1.第一期到期还款
         * 2.第二期逾期 + 第三期提前结清
         */
        casePackageNames.add("case4");
        /**
         * 两个订单
         * 1.第一期到期还款
         * 2.第二期逾期 + 第三期提前结清
         */
        casePackageNames.add("case5");
        /**
         * 1.第一期到期还款
         * 2.第二期逾期 + 第三期提前结清
         * 指定金额不足，退化为按期还款
         */
        casePackageNames.add("case6");
        // 逾期+提前结清，第一期逾期，在第二期期内发起打包还款
        casePackageNames.add("case7");
        // 逾期+提前结清，第一期逾期，在第二期期内发起打包还款，提前结清按计提金额处理
        casePackageNames.add("case8");

// ============================================================联合贷====================================================
        // 单个联合贷订单到期还款
        casePackageNames.add("case9");
        // 单个联合贷订单提前结清
        casePackageNames.add("case10");
        // 常规订单 + 联合贷 合并试算提前结清
        casePackageNames.add("case11");


// ============================================================联合贷====================================================
    }

    @Override
    public void initData() {
        ProcessorConfig processorConfig = BaseBeanMock.mockProcessorConfig("config-processor.properties");
        ProcessorChain processorChain = BaseBeanMock.mockRepayTrialIProcessorMap(configsProxy, processorConfig, loanQueryService, termQueryService, parameterGatewayProxy);
        ReflectionTestUtils.setField(repayService, "processorChain", processorChain);
    }

    @Test
    public void repayTrial() {
        String key = "case11";
        repayTrialCheck(key);
    }

    @Test
    public void repayTrialAll() {
        boolean allPass = true;

        for (String caseKey : casePackageNames) {
            try {
                repayTrialCheck(caseKey);
                System.out.println("校验通过，" + caseKey);
            } catch (Throwable e) {
                allPass = false;
                System.out.printf("校验异常，caseKey：%s，msg:【%s】", caseKey, e);
            }
        }
        Assert.assertTrue(allPass);
    }

    private void repayTrialCheck(String key) {
        mock(key);
        RepayTrialReq trialReq = readFile("repaytrial/" + key + "/request.json", RepayTrialReq.class);
        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(trialReq);
        RepayTrialResp repayTrialResp = repayService.repayTrial(repayBO);
//        System.out.println("case:" + key + " , resp:" + JSONObject.toJSONString(repayTrialResp));
        RepayTrialResp expectResp = readFile("repaytrial/" + key + "/resp.json", RepayTrialResp.class);
        expectResp.getRepayTrialLoanList().forEach(exceptLoan -> {
            RepayTrialLoan actualLoan = repayTrialResp.getRepayTrialLoanList().stream().filter(actual -> actual.getBillNo().equals(exceptLoan.getBillNo())).findFirst().orElseThrow(RuntimeException::new);
            exceptLoan.getRepayTrialTermList().forEach(exceptTerm -> {
                RepayTrialTerm actualTerm = actualLoan.getRepayTrialTermList().stream().filter(actual -> actual.getTermNo().equals(exceptTerm.getTermNo())).findFirst().orElseThrow(RuntimeException::new);
                check(exceptTerm, actualTerm);
            });
            check(exceptLoan, actualLoan);
        });
        check(expectResp, repayTrialResp);
    }

    protected void mock(String folder) {
        Mockito.when(dailyRepositoryProxy.querySystemStatus()).thenAnswer(it -> new SystemStatusDO().setOrg("SHUHE")
                .setBusinessDate(LocalDate.now()).setProcessDate(LocalDate.now()));
        repayService.setDailyRepositoryProxy(dailyRepositoryProxy);

        Mockito.when(configsProxy.getRepayGrayConfig()).thenAnswer(it ->
                RepayGrayConfig.builder().repayGrayType(RepayGrayConfig.RepayGrayType.BY_UID).uidPrefixes(Lists.newArrayList()).build());

        List<LoanDO> loanDOList = readFileList("repaytrial/" + folder + "/loan.json", LoanDO.class);
        Map<String, LoanBO> loanMap = loanDOList.stream().map(LoanQueryMapper.INSTANCE::convertLoan).collect(Collectors.toMap(LoanBO::getBillNo, Function.identity()));
        Mockito.when(loanQueryService.loadLoanMap(Mockito.anyString(), Mockito.anyList())).thenAnswer(it -> loanMap);

        List<TermDO> termDOList = readFileList("repaytrial/" + folder + "/term.json", TermDO.class);
        Map<String, List<TermBO>> termBOMap = termDOList.stream().map(LoanQueryMapper.INSTANCE::convertTerm).collect(Collectors.groupingBy(TermBO::getBillNo));
        Mockito.when(termQueryService.loadTermMap(Mockito.anyString(), Mockito.anyList())).thenAnswer(it -> termBOMap);

        List<SubLoanBO> subloanDOList = readFileList("repaytrial/" + folder + "/sub_loan.json", SubLoanBO.class);
        if (subloanDOList != null) {
            Map<String, List<SubLoanBO>> subLoanMap = subloanDOList.stream().collect(Collectors.groupingBy(SubLoanBO::getMainBillNo));
            Mockito.when(loanQueryService.findSubLoanGroupByMainBills(Mockito.anyString(), Mockito.anyList())).thenAnswer(it -> subLoanMap);
        }
        List<SubTermBO> subTermDOList = readFileList("repaytrial/" + folder + "/sub_term.json", SubTermBO.class);
        Mockito.when(termQueryService.findSubTermBOByMainBills(Mockito.anyString(), Mockito.anyList())).thenAnswer(it -> subTermDOList);

        LendConfig lendConfig = getLendConfig(folder);
        LendConfig jointLendConfig = getJointLendConfig(folder);
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any(LoanBO.class))).thenAnswer(invocation -> {
            LoanBO loanBO = invocation.getArgument(0);
            if (Indicator.isTrue(loanBO.getIsJointLoan())) {
                return jointLendConfig;
            } else {
                return lendConfig;
            }
        });

        RepayConfig repayConfig = readFile("repaytrial/" + folder + "/repay_config.json", RepayConfig.class);
        if (repayConfig == null) {
            repayConfig = readFile("repaytrial/default_repay_config.json", RepayConfig.class);
        }
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenReturn(ObjectUtils.defaultIfNull(repayConfig, ConfigMockUtil.buildRepayConfig()));
        Mockito.when(configsProxy.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
    }

    private static LendConfig getJointLendConfig(String folder) {
        LendConfig jointLendConfig = readFile("repaytrial/" + folder + "/joint_lend_config.json", LendConfig.class);
        if (jointLendConfig == null) {
            jointLendConfig = readFile("repaytrial/default_joint_lend_config.json", LendConfig.class);
        }
        return jointLendConfig;
    }

    private static LendConfig getLendConfig(String folder) {
        LendConfig lendConfig = readFile("repaytrial/" + folder + "/lend_config.json", LendConfig.class);
        if (lendConfig == null) {
            lendConfig = readFile("repaytrial/default_lend_config.json", LendConfig.class);
        }
        return lendConfig;
    }


}
