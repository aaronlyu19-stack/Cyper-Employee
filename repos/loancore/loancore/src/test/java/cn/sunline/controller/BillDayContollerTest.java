/*
package cn.sunline.controller;

import cn.sunline.BaseTest;
import cn.sunline.BillDayContoller;
import cn.sunline.cls.base.facility.manager.ContractManager;
import cn.sunline.cls.base.facility.manager.CustManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillDayReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillDayResp;
import cn.sunline.cls.own.service.api.tfm.proto.TFMBillDayChangeReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMBillDayChangeResp;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

*/
/**
 * @program loancore
 * @description: 账单日相关接口mock
 * @author: moruihai
 * @create: 2020/12/17 15:15
 *//*

public class BillDayContollerTest extends BaseTest {
    @Autowired
    private BillDayContoller billDayContollerl;

    @MockBean
    private ContrInquirer contrInquirer;

    @MockBean
    private OrderInquirer orderInquirer;

    @MockBean
    private ContractManager contractManager;

    @MockBean
    private CustManager custManager;

    @MockBean
    private LoanInquirer loanInquirer;

    //@Test
    @Ignore
    public void tnqBillDayTest(){
        TNQBillDayReq req = new TNQBillDayReq();
        req.setUid("uid123456");
        TNQBillDayResp resp = billDayContollerl.tnqBillDay(req);
        Assert.assertTrue(resp != null);

    }

    //@Test
    @Ignore
    public void tfmBillDayChangeTest(){
        TFMBillDayChangeReq req = new TFMBillDayChangeReq();
        req.setContrNo("ch_bill_001");
        req.setNewCycleDay(1);
        req.setNewPmtDay(10);
        req.setUpdatedBy("HB");
        TFMBillDayChangeResp resp = billDayContollerl.tfmBillDayChangeGroup(req);
        Assert.assertTrue(resp != null);

    }

}
*/
