package cn.sunline.service.repay;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repay.proto.*;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveDetailReq.ReserveDetail;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayReq.ReserveTerm;
import cn.sunline.cls.param.enums.AccountAdjust;
import cn.sunline.cls.param.enums.ReserveStatus;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 预约线下还款测试
 * </pre>
 * Created by wangtaotao on 2021/12/24.
 */
@Ignore
public class OfflineReserveRepayTest extends BaseTest {

    @Autowired
    private RepayPrepare prepare;
    @Autowired
    @Qualifier("offlineReserveRepay")
    private CommonProcessor offlineReserveRepay;
    @Autowired
    @Qualifier("updateReserveDetail")
    private CommonProcessor updateReserveDetail;
    @Autowired
    @Qualifier("queryOfflineRepayReserveInfo")
    private CommonProcessor queryOfflineRepayReserveInfo;
    @Autowired
    @Qualifier("queryPageOfflineRepayReserveInfo")
    private CommonProcessor queryPageOfflineRepayReserveInfo;

    @Test
    public void test1() {
        LoanInfoNewItem orderLoanInfo = prepare.createBillLoanInfo();
        // 新增预约线下还款
        OfflineReserveRepayReq req = buildOfflineReserveRepayReq(orderLoanInfo);
        OfflineReserveRepayResp offlineReserveRepayResp = (OfflineReserveRepayResp) offlineReserveRepay.process(req);
        Assert.assertNotNull(offlineReserveRepayResp);
        Assert.assertEquals("S_000", offlineReserveRepayResp.getRespCode());
        String reserveNo = offlineReserveRepayResp.getReserveNo();
        // 更新金额
        OfflineReserveDetailReq reserveDetailReq = buildOfflineReserveDetailReq(orderLoanInfo, offlineReserveRepayResp);
        OfflineReserveDetailResp offlineReserveDetailResp = (OfflineReserveDetailResp) updateReserveDetail.process(reserveDetailReq);
        Assert.assertNotNull(offlineReserveDetailResp);
        Assert.assertEquals("S_000", offlineReserveDetailResp.getRespCode());
        // 更新预约状态
        req.setReserveNo(reserveNo);
        req.setCurrentReserveStatus(ReserveStatus.INIT.name());
        req.setReserveStatus(ReserveStatus.INVALID.name());
        OfflineReserveRepayResp offlineReserveRepayResp1 = (OfflineReserveRepayResp) offlineReserveRepay.process(req);
        Assert.assertNotNull(offlineReserveRepayResp1);
        Assert.assertEquals("S_000", offlineReserveRepayResp1.getRespCode());
        // 查询
        OfflineReserveRepayQueryReq repayQueryReq = new OfflineReserveRepayPageQueryReq();
        repayQueryReq.setReserveNo(reserveNo);
        OfflineReserveRepayQueryResp offlineReserveRepayQueryResp = (OfflineReserveRepayQueryResp) queryOfflineRepayReserveInfo.process(repayQueryReq);
        Assert.assertNotNull(offlineReserveRepayQueryResp);
        Assert.assertEquals("S_000", offlineReserveRepayQueryResp.getRespCode());
        // 分页查询
        OfflineReserveRepayPageQueryReq repayPageQueryReq = new OfflineReserveRepayPageQueryReq();
        repayPageQueryReq.setPageSize(1);
        repayPageQueryReq.setPageNo(1);
        repayPageQueryReq.setReserveNo(reserveNo);
        OfflineReserveRepayPageQueryResp offlineReserveRepayPageQueryResp = (OfflineReserveRepayPageQueryResp) queryPageOfflineRepayReserveInfo.process(repayPageQueryReq);
        Assert.assertNotNull(offlineReserveRepayPageQueryResp);
        Assert.assertEquals("S_000", offlineReserveRepayPageQueryResp.getRespCode());


    }

    /**
     * 多订单多账期预约还款
     */
    @Test
    public void test2() {
        LoanInfoNewItem orderLoanInfo = prepare.createBillLoanInfo();
        // 新增预约线下还款
        OfflineReserveRepayReq req = buildAppOfflineReserveRepayReq(orderLoanInfo);
        OfflineReserveRepayResp offlineReserveRepayResp = (OfflineReserveRepayResp) offlineReserveRepay.process(req);
        Assert.assertNotNull(offlineReserveRepayResp);
        Assert.assertEquals("S_000", offlineReserveRepayResp.getRespCode());
        String reserveNo = offlineReserveRepayResp.getReserveNo();
        // 更新预约状态
        req.setReserveNo(reserveNo);
        req.setCurrentReserveStatus(ReserveStatus.INIT.name());
        req.setReserveStatus(ReserveStatus.INVALID.name());
        OfflineReserveRepayResp offlineReserveRepayResp1 = (OfflineReserveRepayResp) offlineReserveRepay.process(req);
        Assert.assertNotNull(offlineReserveRepayResp1);
        Assert.assertEquals("S_000", offlineReserveRepayResp1.getRespCode());
        // 查询
        OfflineReserveRepayQueryReq repayQueryReq = new OfflineReserveRepayPageQueryReq();
        repayQueryReq.setReserveNo(reserveNo);
        OfflineReserveRepayQueryResp offlineReserveRepayQueryResp = (OfflineReserveRepayQueryResp) queryOfflineRepayReserveInfo.process(repayQueryReq);
        Assert.assertNotNull(offlineReserveRepayQueryResp);
        Assert.assertEquals("S_000", offlineReserveRepayQueryResp.getRespCode());
    }

    private OfflineReserveDetailReq buildOfflineReserveDetailReq(LoanInfoNewItem orderLoanInfo, OfflineReserveRepayResp offlineReserveRepayResp) {
        OfflineReserveDetailReq reserveDetailReq = new OfflineReserveDetailReq();
        reserveDetailReq.setReserveNo(offlineReserveRepayResp.getReserveNo());
        reserveDetailReq.setRepayAmount(2222);

        List<ReserveDetail> reserveDetails = Lists.newArrayList();
        orderLoanInfo.getTermList().forEach(term -> {
            ReserveDetail reserveDetail = new ReserveDetail();
            reserveDetail.setStagePlanNo(term.getTermId());
            reserveDetail.setRepayAmount(2222);
            reserveDetails.add(reserveDetail);
        });
        reserveDetailReq.setReserveDetails(reserveDetails);
        return reserveDetailReq;
    }

    private OfflineReserveRepayReq buildOfflineReserveRepayReq(LoanInfoNewItem orderLoanInfo) {
        OfflineReserveRepayReq req = new OfflineReserveRepayReq();
        req.setUid(orderLoanInfo.getUid());
        req.setName("test");
        req.setMobile("110");
        req.setReserveChannel("ao");
        req.setReserveDate(new Date());
        req.setAmount(1111);
        req.setRepayAmount(1111);
        req.setIsAccountAdjust(AccountAdjust.NO_ADJUST.name());
        req.setRemark("test");
        req.setOperator("test");
        req.setReserveStatus(ReserveStatus.INIT.name());
        req.setCreatedId("test");
        req.setParRepaymentFlag("N");
        req.setSuperiorReserveNo("N");
        req.setSubmitAmount(1111);
        req.setTradeType("STMT");

        List<LoanTermNewItem> termList = orderLoanInfo.getTermList();
        List<String> stmtNos = termList.stream().map(LoanTermNewItem::getStmtNo).distinct().collect(Collectors.toList());
        req.setStmtNos(stmtNos);

        List<ReserveTerm> reserveTerms = Lists.newArrayList();
        termList.forEach(term -> {
            ReserveTerm reserveTerm = new ReserveTerm();
            reserveTerm.setOrderNo(orderLoanInfo.getBillNo());
            reserveTerm.setStagePlanNo(term.getTermId());
            reserveTerm.setStageNo(Integer.valueOf(term.getTermNo()));
            reserveTerm.setAmount(term.getSchdAmt().intValue());
            reserveTerm.setRepayAmount(term.getSchdAmt().intValue());
            reserveTerm.setRepayDate(new Date());
            reserveTerm.setStmtNo(term.getStmtNo());
            reserveTerms.add(reserveTerm);
        });
        req.setReserveTerms(reserveTerms);
        return req;
    }

    private OfflineReserveRepayReq buildAppOfflineReserveRepayReq(LoanInfoNewItem orderLoanInfo) {
        OfflineReserveRepayReq req = new OfflineReserveRepayReq();
        req.setUid(orderLoanInfo.getUid());
        req.setName("test");
        req.setMobile("110");
        req.setReserveChannel("ao");
        req.setReserveDate(new Date());
        req.setAmount(1111);
        req.setRepayAmount(1111);
        req.setIsAccountAdjust(AccountAdjust.NO_ADJUST.name());
        req.setRemark("test");
        req.setOperator("test");
        req.setReserveStatus(ReserveStatus.INIT.name());
        req.setCreatedId("test");
        req.setParRepaymentFlag("N");
        req.setSuperiorReserveNo("N");
        req.setSubmitAmount(1111);
        req.setTradeType("STMT");

        List<LoanTermNewItem> termList = orderLoanInfo.getTermList();
        List<String> stmtNos = termList.stream().map(LoanTermNewItem::getStmtNo).distinct().collect(Collectors.toList());
        req.setStmtNos(stmtNos);

        return req;
    }
}
