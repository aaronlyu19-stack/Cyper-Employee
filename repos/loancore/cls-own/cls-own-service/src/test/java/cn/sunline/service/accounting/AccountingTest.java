package cn.sunline.service.accounting;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingApplyReq;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingApplyResp;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingCancelReq;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingCancelResp;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.service.repay.RepayPrepare;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import java.util.UUID;

/**
 * <pre>
 * 资产打标测试类
 * </pre>
 * Created by wangtaotao on 2021/12/6.
 */
public class AccountingTest extends BaseTest {

    @Autowired
    @Qualifier("tfbAccountingApply")
    private CommonProcessor tfbAccountingApply;
    @Autowired
    @Qualifier("tfbAccountingCancel")
    private CommonProcessor tfbAccountingCancel;
    @Autowired
    private RepayPrepare repayPrepare;

    /**
     * 1.账务申请
     * 2.账务解锁
     */
    @Test
    public void test() {
        LoanInfoNewItem loanInfo = repayPrepare.getLoanInfoNewItem("CH202401031000039");

        String bizSerial = UUID.randomUUID().toString();
        // 账务申请
        AccountingApplyReq req = new AccountingApplyReq();
        req.setBizSerial(bizSerial);
        req.setOrderNoList(Lists.newArrayList(loanInfo.getBillNo()));
        AccountingApplyResp accountingApplyResp = (AccountingApplyResp) tfbAccountingApply.process(req);
        Assert.assertEquals(RespCode.S_000.name(), accountingApplyResp.getRespCode());

        // 账务解锁
        AccountingCancelReq accountingCancelReq = new AccountingCancelReq();
        accountingCancelReq.setBizSerial(bizSerial);
        AccountingCancelResp accountingCancelResp = (AccountingCancelResp) tfbAccountingCancel.process(accountingCancelReq);
        Assert.assertEquals(RespCode.S_000.name(), accountingCancelResp.getRespCode());
    }


}
