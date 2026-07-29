package cn.caijiajia.zhx.sync;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.LoanCheckData;
import cn.caijiajia.LoanCodeCheck;
import cn.caijiajia.loancore.common.req.RepayApplyReq;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermItemBO;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.repay.RepayConfigProcessor;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.component.service.sync.AdjustUtilService;
import cn.caijiajia.loancore.component.service.sync.SyncTermService;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.zhx.ZhxBaseTest;
import cn.caijiajia.zhx.ZhxDaoTestExtService;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


public class SyncTermServiceTest extends ZhxBaseTest {
    @Autowired
    private RepayService repayService;
    @MockBean
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private RepayConfigProcessor repayConfigProcessor;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private ZhxDaoTestExtService daoTestExtService;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private SyncTermService syncTermService;
    @Autowired
    private AccountConfigProcessor accountConfigProcessor;
    @Autowired
    private AdjustUtilService adjustUtilService;

    @Override
    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildLendConfig());
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildRepayConfig());
        repayConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
        accountConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
    }

    /**
     * 利息保费调整1
     *
     * @param applyReq
     * @param termList
     * @return
     */
    private SyncTermBO buildSyncTermBO(RepayApplyReq applyReq,
                                       List<TermDO> termList,
                                       Set<Integer> termNos) {
        SyncTermBO syncTermBO = new SyncTermBO();
        syncTermBO.setUid(applyReq.getUid());
        syncTermBO.setBillNo(applyReq.getRepayLoanList().get(0).getBillNo());
        syncTermBO.setBusinessDate(LocalDate.now());
        syncTermBO.setAdjustSerialNo(UUID.randomUUID().toString());
        List<SyncTermItemBO> collect = termList.stream()
                .filter(it -> !it.getTermStatus().isEnd())
                .map(it -> {
                    SyncTermItemBO syncTermItemBO = new SyncTermItemBO();
                    syncTermItemBO.setTermNo(it.getTermNo());
                    syncTermItemBO.setPrincipal(it.getSchdTotalPrin());
                    syncTermItemBO.setInterest(IntegerUtil.null2Zero(it.getSchdTotalInt()));
                    if (syncTermItemBO.getInterest().compareTo(0) > 0) {
                        syncTermItemBO.setInterest(syncTermItemBO.getInterest() - 1);
                    }
                    syncTermItemBO.setGuaranteeFee(IntegerUtil.null2Zero(it.getSchdTotalGuarFee()));
                    if (syncTermItemBO.getGuaranteeFee().compareTo(0) > 0) {
                        syncTermItemBO.setGuaranteeFee(syncTermItemBO.getGuaranteeFee() - 1);
                    }
                    syncTermItemBO.setPen(it.getSchdTotalPen());
                    syncTermItemBO.setPreFee(it.getSchdTotalPreFee());
                    return syncTermItemBO;
                }).collect(Collectors.toList());
        if (termNos != null) {
            collect = collect.stream().filter(it -> termNos.contains(it.getTermNo())).collect(Collectors.toList());
        }
        syncTermBO.setSyncTermItemBOS(collect);
        return syncTermBO;
    }

    private SyncTermBO buildSyncTermBOFuture(RepayApplyReq applyReq,
                                             List<TermDO> termList) {
        SyncTermBO syncTermBO = new SyncTermBO();
        syncTermBO.setUid(applyReq.getUid());
        syncTermBO.setBillNo(applyReq.getRepayLoanList().get(0).getBillNo());
        syncTermBO.setBusinessDate(LocalDate.now());
        syncTermBO.setAdjustSerialNo(UUID.randomUUID().toString());
        int leftPrincipal = termList.stream().filter(it -> !it.getTermStatus().isEnd())
                .mapToInt(TermDO::getSchdTotalPrin).sum();

        List<SyncTermItemBO> collect = termList.stream()
                .filter(it -> it.getTermStatus().isEnd())
                .map(it -> {
                    SyncTermItemBO syncTermItemBO = new SyncTermItemBO();
                    syncTermItemBO.setTermNo(it.getTermNo());
                    syncTermItemBO.setPrincipal(it.getSchdTotalPrin());
                    syncTermItemBO.setInterest(IntegerUtil.null2Zero(it.getSchdTotalInt()));
                    syncTermItemBO.setGuaranteeFee(IntegerUtil.null2Zero(it.getSchdTotalGuarFee()));
                    syncTermItemBO.setPen(it.getSchdTotalPen());
                    syncTermItemBO.setPreFee(it.getSchdTotalPreFee());
                    return syncTermItemBO;
                }).collect(Collectors.toList());
        int asInt = collect.stream().mapToInt(SyncTermItemBO::getTermNo).max().getAsInt();
        SyncTermItemBO syncTermItemBO = new SyncTermItemBO();
        syncTermItemBO.setTermNo(asInt + 1);
        syncTermItemBO.setPrincipal(leftPrincipal);
        syncTermItemBO.setInterest(0);
        syncTermItemBO.setGuaranteeFee(0);
        syncTermItemBO.setPen(0);
        syncTermItemBO.setPreFee(0);
        collect.add(syncTermItemBO);
        syncTermBO.setSyncTermItemBOS(collect);
        return syncTermBO;
    }

    private Pair<LoanDO, RepayApplyReq> initAndMock() {
        String loanPath = "repayapply/case1/loan.json";
        LoanDO loanDO = DataFileUtil.readFileList(loanPath, LoanDO.class).get(0);
        RepayApplyReq req = DataFileUtil.readFile("repayapply/case1/request.json", RepayApplyReq.class);
        this.initAndClean(req.getUid(), loanDO.getAssetId(), loanDO.getChannel(), loanDO.getProductCd());
        daoTestExtService.initLoan(loanPath, "repayapply/case1/term.json");
        return Pair.of(loanDO, req);
    }

    @Test
    public void adjustInterest() throws InterruptedException {
        Pair<LoanDO, RepayApplyReq> pair = initAndMock();
        RepayApplyReq applyReq = pair.getRight();
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<TermDO> termList = dao.findTermList(applyReq.getUid(), applyReq.getRepayLoanList().get(0).getBillNo());
        SyncTermBO syncTermBO = buildSyncTermBO(applyReq, termList, null);
        List<TermBO> termBOS = syncTermService.syncAdjust(syncTermBO);
        Assert.assertNotNull(termBOS);

        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
        Assert.assertNotNull(uid001);

        LoanDO loanDO = pair.getLeft();
        uid001.checkLoanLog("BT001", loanDO.getProductCd(), loanDO.getBank(), loanDO.getAssetId(), null,
                loanDO.getLoanPrin(), loanDO.getLoanTerm(), loanDO.getRiskIntRate(), loanDO.getFundCostIntRate());

        uid001.checkTerm("BT001", 2, TermStatus.O, 100000, 10000 - 1, 100000, 10000 - 1, 0, 0);
        uid001.checkTermLog("BT001", 2, syncTermBO.getAdjustSerialNo(), TermStatus.O, 100000, 10000 - 1, 100000, 10000 - 1, 0, 0);
        uid001.checkLoanCode("BT001", 2,
                Lists.newArrayList(new LoanCodeCheck("3010", TermComponentType.INTEREST, 1)));

        uid001.checkTerm("BT001", 3, TermStatus.O, 100000, 10000 - 1, 100000, 10000 - 1, 0, 0);
        uid001.checkTermLog("BT001", 3, syncTermBO.getAdjustSerialNo(), TermStatus.O, 100000, 10000 - 1, 100000, 10000 - 1, 0, 0);
        uid001.checkLoanCode("BT001", 3,
                Lists.newArrayList(new LoanCodeCheck("3010", TermComponentType.INTEREST, 1)));
    }

    @Test
    public void adjustInterestOne() throws InterruptedException {
        Pair<LoanDO, RepayApplyReq> pair = initAndMock();
        RepayApplyReq applyReq = pair.getRight();
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<TermDO> termList = dao.findTermList(applyReq.getUid(), applyReq.getRepayLoanList().get(0).getBillNo());

        SyncTermBO syncTermBO = buildSyncTermBO(applyReq, termList, Sets.newHashSet(2));
        List<TermBO> termBOS = syncTermService.syncAdjust(syncTermBO);
        Assert.assertNotNull(termBOS);

        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
        Assert.assertNotNull(uid001);

        LoanDO loanDO = pair.getLeft();
        uid001.checkLoanLog("BT001", loanDO.getProductCd(), loanDO.getBank(), loanDO.getAssetId(), null,
                loanDO.getLoanPrin(), loanDO.getLoanTerm(), loanDO.getRiskIntRate(), loanDO.getFundCostIntRate());

        uid001.checkTerm("BT001", 2, TermStatus.O, 100000, 10000 - 1, 100000, 10000 - 1, 0, 0);
        uid001.checkTermLog("BT001", 2, syncTermBO.getAdjustSerialNo(), TermStatus.O, 100000, 10000 - 1, 100000, 10000 - 1, 0, 0);
        uid001.checkLoanCode("BT001", 2,
                Lists.newArrayList(new LoanCodeCheck("3010", TermComponentType.INTEREST, 1)));
    }

    @Test
    public void adjustFuturePrincipal() throws InterruptedException {
        Pair<LoanDO, RepayApplyReq> pair = initAndMock();
        LoanDO loanDO = pair.getLeft();
        RepayApplyReq applyReq = pair.getRight();
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<TermDO> termList = dao.findTermList(applyReq.getUid(), applyReq.getRepayLoanList().get(0).getBillNo());
        SyncTermBO syncTermBO = buildSyncTermBOFuture(applyReq, termList);
        List<SyncTermItemBO> syncTermItemBOS = adjustUtilService.rechargeEarlySettleEnhance(loanDO.getUid(),
                loanDO.getBillNo(), syncTermBO.getSyncTermItemBOS());
        syncTermBO.setSyncTermItemBOS(syncTermItemBOS);

        List<TermBO> termBOS = syncTermService.syncAdjust(syncTermBO);
        Assert.assertNotNull(termBOS);

        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
        Assert.assertNotNull(uid001);


        uid001.checkLoanLog("BT001", loanDO.getProductCd(), loanDO.getBank(), loanDO.getAssetId(), null,
                loanDO.getLoanPrin(), loanDO.getLoanTerm(), loanDO.getRiskIntRate(), loanDO.getFundCostIntRate());

        uid001.checkTerm("BT001", 2, TermStatus.O,
                200000, 0, 200000, 0, 0, 0);

        uid001.checkTermLog("BT001", 2, syncTermBO.getAdjustSerialNo(), TermStatus.O,
                200000, 0, 200000, 0, 0, 0);
        uid001.checkLoanCode("BT001", 2,
                Lists.newArrayList(new LoanCodeCheck("3011", TermComponentType.PRINCIPAL, 100000),
                        new LoanCodeCheck("3010", TermComponentType.INTEREST, 10000)));

        uid001.checkTerm("BT001", 3, TermStatus.S,
                0, 0, 0, 0, 0, 0);
        uid001.checkTermLog("BT001", 3, syncTermBO.getAdjustSerialNo(), TermStatus.S,
                0, 0, 0, 0, 0, 0);
        uid001.checkLoanCode("BT001", 3,
                Lists.newArrayList(new LoanCodeCheck("3010", TermComponentType.PRINCIPAL, 100000),
                        new LoanCodeCheck("3010", TermComponentType.INTEREST, 10000)));
    }

}
