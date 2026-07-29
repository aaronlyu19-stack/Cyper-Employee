package cn.sunline.service.comm;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.TermRepayReq;
import cn.sunline.cls.own.service.comm.LoadServiceOwn;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Profile;

import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2020/12/24.
 */
@Profile("local")
public class LoadServiceOwnTest extends BaseTest {

    @MockBean
    private LoanInquirer loanInquirer;
    @Autowired
    private LoadServiceOwn loadServiceOwn;

    @Test
    public void loadUnpaidTermList() {
        String billNo = "1111";
        int maxTermNo = 1;
        LoanInquirerMock.findTermUnpaid(loanInquirer, billNo, maxTermNo);
        ClsTxnContext<TermRepayReq, RepayResp> context = new ClsTxnContext<>();
        TermRepayReq req = new TermRepayReq();
        req.setBillNo(billNo);
        context.setReqInfo(req);
        context.setLoanInfo(new LoanInfo());
        List<ClsTerm> clsTerms = loadServiceOwn.loadUnpaidTermList(maxTermNo, context);
        System.out.println(1);
    }

    @Test
    public void loadUnpaidStmtList() {
        String contrNo = "2222";
        String stmtNo = "20201101";
        LoanInquirerMock.findTermByContrNoAndStmtNo(loanInquirer, contrNo, stmtNo);
        ClsTxnContext<RepayStmtReq, RepayStmtResp> context = new ClsTxnContext<>();
        RepayStmtReq req = new RepayStmtReq();
        req.setContrNo(contrNo);
        context.setReqInfo(req);
        context.setLoanInfo(new LoanInfo());
        loadServiceOwn.loadUnpaidStmtList(stmtNo, context);
        System.out.println(1);
    }
}
