package cn.caijiajia.xd.loanlog;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.gateway.standingbook.StandingBookGateway;
import cn.caijiajia.loancore.component.task.LoanLogSendTaskExecutor;
import cn.caijiajia.loancore.component.task.base.ShardingTaskBo;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanLogRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.TermLogRepository;
import cn.caijiajia.xd.XdBaseTest;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class LoanLogSendTaskExecutorTest extends XdBaseTest {
    @MockBean
    protected StandingBookGateway standingBookGateway;
    @Autowired
    private LoanLogSendTaskExecutor loanLogSendTaskExecutor;
    @Autowired
    private LoanLogRepository loanLogRepository;
    @Autowired
    private TermLogRepository termLogRepository;

    @Override
    protected void mock() {
        Mockito.when(standingBookGateway.sendLoanCode(Mockito.any())).thenAnswer(it -> true);
        Mockito.when(standingBookGateway.sendLoanEvent(Mockito.any())).thenAnswer(it -> true);
    }

    @Test
    public void test() {
        mock();
        init("1");
        ClsLoanLogEntity init = init("2");
        ShardingTaskBo shardingTaskBo = new ShardingTaskBo();
        shardingTaskBo.setLimitSize(1);
        shardingTaskBo.setBatchProcess(true);
        shardingTaskBo.setTableIndexes(Lists.newArrayList(""));
        shardingTaskBo.setDsName("dataSource");
        loanLogSendTaskExecutor.execute(shardingTaskBo);
        List<ClsLoanLogEntity> byUid = loanLogRepository.findByUid(init.getUid());
        Assert.assertNotNull(byUid);
        byUid.forEach(it->{
            Assert.assertEquals(it.getAdjustStatus(), AdjustStatus.S.name());
        });
    }

    private ClsLoanLogEntity init(String loanUnionId) {
        ClsLoanLogEntity logEntity = new ClsLoanLogEntity();
        logEntity.setId(null);
        logEntity.setCreatedAt(new Date());
        logEntity.setUpdatedAt(new Date());
        logEntity.setCreatedBy("SYS_AUTO");
        logEntity.setUpdatedBy("SYS_AUTO");
        logEntity.setJpaVersion(0);
        logEntity.setChannel("SYS");
        logEntity.setUid("uid");
        logEntity.setBillNo("billNo");
        logEntity.setEventId(1);
        logEntity.setLogUnionId(loanUnionId);
        logEntity.setAdjustId("adjustId");
        logEntity.setAdjustType(LoanEventEnum.ADJUST.name());
        logEntity.setAdjustStatus(AdjustStatus.F.name());
        logEntity.setPreOverdueStatus(OverDueStage.M0.name());
        logEntity.setPostOverdueStatus(OverDueStage.M0.name());
        logEntity.setPreLoanStatus(LoanStatus.N.name());
        logEntity.setPostLoanStatus(LoanStatus.N.name());
        logEntity.setPreCutdayExceedStatus(OverDueStage.M0.name());
        logEntity.setPostCutdayExceedStatus(OverDueStage.M0.name());
        logEntity.setLoanPrin(100);
        logEntity.setBizType("bizType");
        logEntity.setBank("bank");
        logEntity.setProductCd("cash");
        logEntity.setInitTerm(0);
        logEntity.setIntRate(new BigDecimal(0));
        logEntity.setLendingDate(new Date());
        logEntity.setOrderCreateTime(new Date());
        logEntity.setAssetId("assetId");
        logEntity.setLendFundId("lendFundId");
        logEntity.setRefundedAmount(0);
        logEntity.setRefundChannel("");
        logEntity.setDepositBal(0);
        logEntity.setRepayAmount(0);
        logEntity.setChannel("channel");
        logEntity.setInComeserial("income");
        logEntity.setWorkOrderType("workorderType");
        logEntity.setOverdueDays(0);
        logEntity.setBatchNo("");
        logEntity.setCoupInfo("");
        logEntity.setTransDate(new Date());
        logEntity.setExtInfo("");
        logEntity.setRefundType("");
        logEntity.setRebateDetails("");
        logEntity.setDockingIncomeDate(new Date());
        logEntity.setAdjustTerm("");
        loanLogRepository.save(logEntity);
        List<ClsLoanLogEntity> byUid = loanLogRepository.findByUid(logEntity.getUid());
        System.out.println(byUid.size());
        createTermLog(logEntity);
        return logEntity;
    }

    private void createTermLog(ClsLoanLogEntity logEntity){
        ClsTermLogEntity termLogEntity = new ClsTermLogEntity();
        termLogEntity.setId(null);
        termLogEntity.setTermId("BT001");
        termLogEntity.setTermNo(1);
        termLogEntity.setPmtDueDate(new Date());
        termLogEntity.setAdjustType(logEntity.getAdjustType());
        termLogEntity.setCreatedAt(new Date());
        termLogEntity.setUpdatedAt(new Date());
        termLogEntity.setCreatedBy("SYS_AUTO");
        termLogEntity.setUpdatedBy("SYS_AUTO");
        termLogEntity.setJpaVersion(0);
        termLogEntity.setUid(logEntity.getUid());
        termLogEntity.setBillNo(logEntity.getBillNo());
        termLogEntity.setLogUnionId(logEntity.getLogUnionId());
        termLogEntity.setAdjustId(logEntity.getAdjustId());
        termLogEntity.setTermNo(1);
        termLogEntity.setPreTermStatus(TermStatus.U.name());
        termLogEntity.setPostTermStatus(TermStatus.U.name());
        termLogEntity.setPreOverdueStatus(OverDueStage.M0.name());
        termLogEntity.setPostOverdueStatus(OverDueStage.M0.name());
        termLogEntity.setTermRepayAmt(1);
        termLogEntity.setPreSchdTotalPrin(1);
        termLogEntity.setPostSchdTotalPrin(1);
        termLogEntity.setPreSchdTotalPrin( 1);
        termLogEntity.setPreSchdTotalInt(1);
        termLogEntity.setPostSchdTotalInt(1);
        termLogEntity.setPreSchdTotalGuarFee(1);
        termLogEntity.setPostSchdTotalGuarFee(1);
        termLogEntity.setPreSchdTotalPen(1);
        termLogEntity.setPostSchdTotalPen(1);
        termLogEntity.setPreSchdTotalLateFee(1);
        termLogEntity.setPostSchdTotalLateFee(1);
        termLogEntity.setPreSchdTotalComp(1);
        termLogEntity.setPostSchdTotalComp(1);
        termLogEntity.setPreSchdTotalPreFee(1);
        termLogEntity.setPostSchdTotalPreFee(1);
        termLogEntity.setPreUnpaidPrin(1);
        termLogEntity.setPostUnpaidPrin(1);
        termLogEntity.setPreUnpaidInt(1);
        termLogEntity.setPostUnpaidInt(1);
        termLogEntity.setPreUnpaidGuarFee(1);
        termLogEntity.setPostUnpaidGuarFee(1);
        termLogEntity.setPreUnpaidPen(1);
        termLogEntity.setPostUnpaidPen(1);
        termLogEntity.setPreUnpaidComp(1);
        termLogEntity.setPostUnpaidComp(1);
        termLogEntity.setPreUnpaidLateFee(1);
        termLogEntity.setPostUnpaidLateFee(1);
        termLogEntity.setPreUnpaidPreFee(1);
        termLogEntity.setPostUnpaidPreFee(1);
        termLogEntity.setPreCoupPrin(1);
        termLogEntity.setPostCoupPrin(1);
        termLogEntity.setPreCoupInt(1);
        termLogEntity.setPostCoupInt(1);
        termLogEntity.setPreCoupGuarFee(1);
        termLogEntity.setPostCoupGuarFee(1);
        termLogEntity.setAdjCompAdjust(1);
        termLogEntity.setAdjIntAdjust(1);
        termLogEntity.setAdjPrinAdjust(1);
        termLogEntity.setAdjGuarFeeAdjust(1);
        termLogEntity.setAdjLateFeeAdjust(1);
        termLogEntity.setAdjPenAdjust(1);
        termLogEntity.setAdjPreFeeAdjust(1);
        termLogRepository.save(termLogEntity);
    }
}
