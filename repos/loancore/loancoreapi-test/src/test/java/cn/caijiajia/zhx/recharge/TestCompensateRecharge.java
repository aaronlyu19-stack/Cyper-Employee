package cn.caijiajia.zhx.recharge;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.loancore.common.type.GuaranteeModelEnum;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.BatchJobConfigBo;
import cn.caijiajia.loancore.component.bo.common.LoanFileRechargeConfig;
import cn.caijiajia.loancore.component.bo.lend.ZhxFundCfgBo;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.LoanRechargeService;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.zhx.ZhxDaoTestExtService;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 代偿文件回灌
 * @description: TestCompensateRecharge
 * @author: zfl
 * @create: 2025-08-24 11:33
 **/
public class TestCompensateRecharge extends ZhxRechargeBaseTest {

    @Autowired
    private LoanRechargeService loanRechargeService;
    @MockBean
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private ZhxDaoTestExtService daoTestExtService;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;


    @Override
    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildLendConfig());
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildRechargeConfig());
        LoanFileRechargeConfig rechargeConfig = DataFileUtil.readFile("recharge/lendFileRechargeConfig.json", LoanFileRechargeConfig.class);
        BatchJobConfigBo jobConfigBo = DataFileUtil.readFile("recharge/zhxloancore_loan_batch_job_config.json", BatchJobConfigBo.class);
        Map<String, BatchJobConfigBo> batchJobConfigBoMap = Maps.newHashMap();
        batchJobConfigBoMap.put("LoanRechargeJob", jobConfigBo);
        Mockito.when(configs.getLoanFileRechargeConfig()).thenReturn(rechargeConfig);
        Mockito.when(configs.getBatchJobConfigBoMap()).thenReturn(batchJobConfigBoMap);
        Map<String, ZhxFundCfgBo> fundCfgBoMap = Maps.newHashMap();
        ZhxFundCfgBo zhxFundCfgBo = new ZhxFundCfgBo();
        zhxFundCfgBo.setGuaranteeCompany("ZHX");
        zhxFundCfgBo.setRealFundCostIntRate(new BigDecimal("0.05990000"));
        zhxFundCfgBo.setGuaranteeModel(GuaranteeModelEnum.INDEPENDENT_B);
        fundCfgBoMap.put("ZHX_JSBANK_ANTLM", zhxFundCfgBo);
        Mockito.when(configs.getZhxFundCfgBoMap()).thenReturn(fundCfgBoMap);
        Map<String, List<String>> tableIndexMap = getTableIndexMap();
        Mockito.when(configs.getDatabaseTableIndexConfig()).thenReturn(tableIndexMap);

    }

    /**
     * 获取表索引
     * @return 表索引
     */
    private static Map<String, List<String>> getTableIndexMap() {
        Map<String, List<String> > tableIndexMap = Maps.newHashMap();
        List<String> clsLoan0 = Lists.newArrayList("0", "1");
        List<String> clsLoan1 = Lists.newArrayList("2", "3");
        List<String> clsCustomerSummary0 = Lists.newArrayList("0", "1");
        List<String> clsCustomerSummary1 = Lists.newArrayList("2", "3");
        List<String> clsTerm0 = Lists.newArrayList("0", "1");
        List<String> clsTerm1 = Lists.newArrayList("2", "3");
        tableIndexMap.put("ds_0_cls_loan", clsLoan0);
        tableIndexMap.put("ds_1_cls_loan", clsLoan1);
        tableIndexMap.put("ds_0_customer_summary", clsCustomerSummary0);
        tableIndexMap.put("ds_1_customer_summary", clsCustomerSummary1);
        tableIndexMap.put("ds_0_cls_term", clsTerm0);
        tableIndexMap.put("ds_1_cls_term", clsTerm1);
        return tableIndexMap;
    }


    /**
     * 后购执行
     */
    @Test
    public void testPackageCompensate() {
        // ~ 打包还款还款流水号
        final String bizKey = "738401fd-cb0b-4d1b-840a-24d8c79b3bb6";
        LoanLendFileDO loanLendFileDO = packageCompensateInitAndMock(bizKey);
        String uid=loanLendFileDO.getUid();
        // 放款执行
        loanRechargeService.run("RD_JSYH",loanLendFileDO.getBatchNo(),loanLendFileDO.getAssetId(), UUID.randomUUID().toString(),0);
        // 代偿执行
        loanRechargeService.run("RD_JSYH","RD_JSYH-20250821-0",loanLendFileDO.getAssetId(), UUID.randomUUID().toString(),0);
//        // 扣款tc
//        ILoanRepayFileDao loanRepayFileDao = daoFactory.getDao(ILoanRepayFileDao.class);
//        List<LoanRepayFileDO> loanRepayFileDOS = loanRepayFileDao.findAllByCondition(loanLendFileDO.getBatchNo(),
//                Lists.newArrayList(repaySerialNo), Lists.newArrayList(uid));
//        loanRepayFileDOS.forEach(it ->
//                Assert.assertEquals("SUCCESS", it.getHandleStatus()));
//        // ~ 扣款交易码校验
//        ILoanCodeDao loanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
//        Optional<LoanCodeDO> first = loanCodeDao.findByUid(uid).stream()
//                .filter(it -> it.getBizSerial().equals(repaySerialNo)
//                        && it.getLoanCode().equals("9020")).findFirst();
//        Assert.assertTrue(first.isPresent());
//        LoanCodeDO loanCodeDO = first.get();
//        Assert.assertEquals(37820, loanCodeDO.getAmount());
//        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
//        uid001.checkLoanCode("FGO202507201000004", 1, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 7457),
//                new LoanCodeCheck("9010", TermComponentType.INTEREST, 1998),
//                new LoanCodeCheck("2020", TermComponentType.PRINCIPAL, 7457),
//                new LoanCodeCheck("2020", TermComponentType.INTEREST, 1998)));
//        uid001.checkLoanCode("FGO202507191000009", 1, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 7457),
//                new LoanCodeCheck("9010", TermComponentType.INTEREST, 1998),
//                new LoanCodeCheck("2020", TermComponentType.PRINCIPAL, 7457),
//                new LoanCodeCheck("2020", TermComponentType.INTEREST, 1998)));
//        uid001.checkLoanCode("FGO202507211000009", 1, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 14914),
//                new LoanCodeCheck("9010", TermComponentType.INTEREST, 3996),
//                new LoanCodeCheck("2020", TermComponentType.PRINCIPAL, 14914),
//                new LoanCodeCheck("2020", TermComponentType.INTEREST, 3996)));
//        uid001.checkLoanLog("MYJQ2025082111001001603128365689495A","FGO202507201000004", loanLendFileDO.getProductCd(),
//                loanLendFileDO.getBank(), loanLendFileDO.getAssetId(), "ZHX_JSBANK_ANTLM",
//                loanLendFileDO.getLoanPrincipal(), loanLendFileDO.getLoanTerm(), loanLendFileDO.getRiskIntRate(), null);
//        uid001.checkTermRepay("FGO202507201000004", 1, TermStatus.S, 7457, 1998, 0, 0,
//                7457, 1998, PaidOutType.EARLY);
//        uid001.checkTermLogRepay("FGO202507201000004", 1, "MYJQ2025082111001001603128365689495A", TermStatus.S, 7457, 1998,
//                0, 0, 7457, 1998,
//                PaidOutType.EARLY);


//        FundLoanCheckData fundCOde = daoTestExtService.findFundLoanData("uid111");
//        Assert.assertNotNull(fundCOde);
//        fundCOde.checkLoanCode("FGO202507201000004", 1, Lists.newArrayList(new LoanCodeCheck("5000", TermComponentType.PRINCIPAL, 7457),
//                new LoanCodeCheck("5000", TermComponentType.INTEREST, 1998),
//                new LoanCodeCheck("5002", TermComponentType.PRINCIPAL, 7457),
//                new LoanCodeCheck("5002", TermComponentType.INTEREST, 1998),
//                new LoanCodeCheck("5004", TermComponentType.PRINCIPAL, 7457),
//                new LoanCodeCheck("5004", TermComponentType.INTEREST, 1998)));
//        fundCOde.checkTermRepay("FGO202507201000004", 1, TermStatus.S, 7457, 1998, 0, 0,
//                7457, 1998, PaidOutType.EARLY);
//        fundCOde.checkTermLogRepay("FGO202507201000004", 1, "MYJQ2025082111001001603128365689495A", TermStatus.S, 7457, 1998,
//                0, 0, 7457, 1998,
//                0, 0, PaidOutType.EARLY);

    }

    /**
     * 打包还款测试-单扣款-多订单-提前结清
     */
    public void testPackageRepayOff() {

    }
}
