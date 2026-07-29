package cn.caijiajia.zhx.recharge;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.LoanCheckData;
import cn.caijiajia.LoanCodeCheck;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.BatchJobConfigBo;
import cn.caijiajia.loancore.component.bo.common.LoanFileRechargeConfig;
import cn.caijiajia.loancore.component.bo.lend.ZhxFundCfgBo;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.dal.dao.ILoanCodeDao;
import cn.caijiajia.loancore.dal.dao.ILoanRepayFileDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.LoanRechargeService;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.zhx.ZhxDaoTestExtService;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: TestRepayRecharge
 * @author: zfl
 * @create: 2025-08-24 11:33
 **/

public class TestRepayRecharge extends ZhxRechargeBaseTest {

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
        Map<String,String> ownedOrgMapping = Maps.newHashMap();
        ownedOrgMapping.put("ZHX", "ZHONGHEXIN");
        ownedOrgMapping.put("SHKJ", "SHUHE");
        ownedOrgMapping.put("SJKJ", "SHUJI");
        Map<String, BatchJobConfigBo> batchJobConfigBoMap = Maps.newHashMap();
        batchJobConfigBoMap.put("LoanRechargeJob", jobConfigBo);
        Mockito.when(configs.getLoanFileRechargeConfig()).thenReturn(rechargeConfig);
        Mockito.when(configs.getBatchJobConfigBoMap()).thenReturn(batchJobConfigBoMap);
        Mockito.when(configs.getOwnedOrgMapping()).thenReturn(ownedOrgMapping);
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
     * 打包还款测试-单扣款-多订单
     */
    private LoanLendFileDO packageRepayInitAndMock(List<String> repaySerialNos) {
        // 初始化还款文件
        List<LoanRepayFileDO> loanRepayFileDOS = initLoanRepayFile(repaySerialNos);
        // 初始化还款明细
        List<LoanRepayDetailDO> loanRepayDetailDOS = initLoanRepayDetailFile(repaySerialNos);
        List<String> billNos = loanRepayDetailDOS.stream()
                .map(LoanRepayDetailDO::getBillNo).collect(Collectors.toList());
        String uid = loanRepayDetailDOS.get(0).getUid();
        // 初始化放款文件
        List<LoanLendFileDO> loanLendFileDOS = initLoanLendFile(billNos);
        // 初始化账务文件
        List<LoanFileDO> loanFileDOS = initLoanFile(billNos);
        // 初始化还款计划文件
        List<LoanTermFileDO> loanTermFileDOS = initLoanTermFile(billNos);
        LoanLendFileDO loanLendFileDO = loanLendFileDOS.get(0);
        Set<String> batchNos = loanTermFileDOS.stream()
                .map(LoanTermFileDO::getBatchNo).collect(Collectors.toSet());
        // 回灌任务初始化
        initLoanRechargeTaskDOs(Lists.newArrayList(batchNos));
        // 账户初始化
        initAndClean(uid, loanLendFileDO.getAssetId(), loanLendFileDO.getChannel(), loanLendFileDO.getProductCd());
        return loanLendFileDO;
    }

    /**
     * 打包还款测试-多扣款-多订单-还单期
     *
     */
    @Test
    public void testPackageRepay() {
        // ~ 打包还款还款流水号
        final String repaySerialNo = "MYJQ2025082111001001603128365689495A";
        final String repaySerialNo1 = "MYJQ2025082111001001603128365689496A";
        final String repaySerialNo2 = "MYJQ20250821110010016031283656894957A";
        final String bizKey = "738401fd-cb0b-4d1b-840a-24d8c79b3bb6";
        packageCompensateInitAndMock(bizKey);
        LoanLendFileDO loanLendFileDO = packageRepayInitAndMock(Lists.newArrayList(repaySerialNo, repaySerialNo1,repaySerialNo2));
        String uid=loanLendFileDO.getUid();
        // 放款执行
        loanRechargeService.run("RD_JSYH",loanLendFileDO.getBatchNo(),loanLendFileDO.getAssetId(), UUID.randomUUID().toString(),0);
        // 还款执行
        loanRechargeService.run("RD_JSYH","RD_JSYH-20250821-0",loanLendFileDO.getAssetId(), UUID.randomUUID().toString(),0);
        // 扣款tc
        ILoanRepayFileDao loanRepayFileDao = daoFactory.getDao(ILoanRepayFileDao.class);
        List<LoanRepayFileDO> loanRepayFileDOS = loanRepayFileDao.findAllByCondition("RD_JSYH-20250821-0",
                Lists.newArrayList(repaySerialNo), Lists.newArrayList(uid));
        loanRepayFileDOS.forEach(it ->
                Assert.assertEquals("SUCCESS", it.getHandleStatus()));
        // ~ 扣款交易码校验
        ILoanCodeDao loanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
        Optional<LoanCodeDO> first = loanCodeDao.findByUid(uid).stream()
                .filter(it -> it.getBizSerial().equals(repaySerialNo)
                        && it.getLoanCode().equals("9020")).findFirst();
        Assert.assertTrue(first.isPresent());
        LoanCodeDO loanCodeDO = first.get();
        Assert.assertEquals(35822, loanCodeDO.getAmount());
        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
        uid001.checkLoanCode("FGO202507201000004", 1, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 7457),
                new LoanCodeCheck("9010", TermComponentType.INTEREST, 1998),
                new LoanCodeCheck("2020", TermComponentType.PRINCIPAL, 7457),
                new LoanCodeCheck("2020", TermComponentType.INTEREST, 1998)));
        uid001.checkLoanCode("FGO202507191000009", 1, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 7457),
                new LoanCodeCheck("9010", TermComponentType.INTEREST, 1998),
                new LoanCodeCheck("2020", TermComponentType.PRINCIPAL, 7457),
                new LoanCodeCheck("2020", TermComponentType.INTEREST, 1998)));
        uid001.checkLoanCode("FGO202507211000009", 1, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 14914),
                new LoanCodeCheck("9010", TermComponentType.INTEREST, 3996),
                new LoanCodeCheck("2020", TermComponentType.PRINCIPAL, 14914),
                new LoanCodeCheck("2020", TermComponentType.INTEREST, 3996)));
        uid001.checkLoanLog("MYJQ2025082111001001603128365689495A","FGO202507201000004", loanLendFileDO.getProductCd(),
                loanLendFileDO.getBank(), loanLendFileDO.getAssetId(), "ZHX_JSBANK_ANTLM",
                loanLendFileDO.getLoanPrincipal(), loanLendFileDO.getLoanTerm(), loanLendFileDO.getRiskIntRate(), null);
        uid001.checkTermRepay("FGO202507201000004", 1, TermStatus.S, 7457, 1998, 0, 0,
                7457, 1998, PaidOutType.OVERDUE);
        uid001.checkTermLogRepay("FGO202507201000004", 1, repaySerialNo, TermStatus.S, 7457, 1998,
                0, 0, 7457, 1998,
                PaidOutType.OVERDUE);
        Optional<LoanRepayFileDO> fileDO = loanRepayFileDOS.stream()
                .filter(it -> it.getRepaySerialNo().equals(repaySerialNo)).findFirst();
        Assert.assertTrue(fileDO.isPresent());
        uid001.checkTerm("FGO202507201000004", 1, TermStatus.S, 7457, 1998, 0,
                0,7457, 1998, DateUtil.toLocalDateTime(fileDO.get().getRepayTime()));

    }

    /**
     * 打包还款测试-单扣款-多订单-提前结清
     */
    public void testPackageRepayOff() {

    }
}
