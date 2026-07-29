package cn.sunline.service.repay;

import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.own.service.api.tfb.proto.TFBPPSynReq;
import cn.sunline.common.DateUtils;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.io.Charsets;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/9/1.
 */
@Component
public class RepayPrepare {

    @Autowired
    @Qualifier("tfdSetupWithdraw")
    private CommonProcessor tfdSetupWithdraw;
    @Autowired
    @Qualifier("tfbPPSyn")
    private CommonProcessor tfbPPSyn;
    @Autowired
    @Qualifier("tfdWithdraw")
    private CommonProcessor tfdWithdraw;
    @Autowired
    @Qualifier("tnqBill")
    private CommonProcessor tnqBill;

    /**
     * 创建订单制订单
     *
     * @return
     */
    public String createOrder() {
        String fileName = "订单类等额本息.json";
        // 订单号
        String billNo = btBillNo();
        String exBizOrderId = UUID.randomUUID().toString();
        // 开户放款
        TFDSetupWithdrawReq withdrawReq = loanTestObject("setupwithdraw", fileName, TFDSetupWithdrawReq.class);
        withdrawReq.setApplyNo(SimpleUUIDUtils.generator());
        withdrawReq.setContrNo(SimpleUUIDUtils.generator());
        withdrawReq.getWithdrawReq().setBillNo(billNo);
        withdrawReq.getWithdrawReq().setExBizOrderId(exBizOrderId);
        withdrawReq.getWithdrawReq().setCusOrderNo(SimpleUUIDUtils.generator());
        TFDSetupWithdrawResp tfdSetupWithdrawResp = (TFDSetupWithdrawResp) tfdSetupWithdraw.process(withdrawReq);
        // 支付回调
        TFBPPSynReq pushReq = loanTestObject("ppsyn", fileName, TFBPPSynReq.class);
        pushReq.setBillNo(billNo);
        pushReq.setExBizOrderId(exBizOrderId);
        List<ScheduleReq> scheduleList = pushReq.getScheduleList();
        for (int i = 0; i < scheduleList.size(); i++) {
            ScheduleReq scheduleReq = scheduleList.get(i);
            scheduleReq.setTermId(billNo + i);
        }
        PushResp pushResp = (PushResp) tfbPPSyn.process(pushReq);
        return billNo;
    }

    /**
     * 创建订单制订单
     *
     * @return
     */
    public LoanInfoNewItem createOrderLoanInfo(){
        String billNo = this.createOrder();
        return getLoanInfoNewItem(billNo);
    }


    /**
     * 创建账单制订单
     *
     * @return
     */
    public String createBill() {
        String fileName = "账单制单借据一次性还本付息.json";
        // 订单号
        String billNo = epBillNo();
        String exBizOrderId = UUID.randomUUID().toString();
        // 开户放款
        TFDSetupWithdrawReq withdrawReq = loanTestObject("setupwithdraw", fileName, TFDSetupWithdrawReq.class);
        TFDSetupWithdrawResp tfdSetupWithdrawResp = (TFDSetupWithdrawResp) tfdSetupWithdraw.process(withdrawReq);
        Assert.assertNotNull(tfdSetupWithdrawResp);
        Assert.assertEquals("S_000", tfdSetupWithdrawResp.getRespCode());
        // 贷款提用
        TFDWithdrawReq tfdWithdrawReq = loanTestObject("withdraw", fileName, TFDWithdrawReq.class);
        tfdWithdrawReq.setContrNo(tfdSetupWithdrawResp.getContrNo());
        tfdWithdrawReq.getWithdrawReq().setBillNo(billNo);
        tfdWithdrawReq.getWithdrawReq().setExBizOrderId(exBizOrderId);
        TFDWithdrawResp tfdWithdrawResp = (TFDWithdrawResp) tfdWithdraw.process(tfdWithdrawReq);
        Assert.assertNotNull(tfdWithdrawResp);
        Assert.assertEquals("S_000", tfdWithdrawResp.getRespCode());
        // 支付回调
        TFBPPSynReq pushReq = loanTestObject("ppsyn", "账单制单借据一次性还本付息-多账期.json", TFBPPSynReq.class);
        pushReq.setBillNo(billNo);
        pushReq.setExBizOrderId(exBizOrderId);
        List<ScheduleReq> scheduleList = pushReq.getScheduleList();
        for (int i = 0; i < scheduleList.size(); i++) {
            ScheduleReq scheduleReq = scheduleList.get(i);
            scheduleReq.setTermId(billNo + i);
        }
        PushResp pushResp = (PushResp) tfbPPSyn.process(pushReq);
        return billNo;
    }

    /**
     * 创建账单制订单
     *
     * @return
     */
    public LoanInfoNewItem createBillLoanInfo(){
        String billNo = this.createBill();
        return getLoanInfoNewItem(billNo);
    }

    public LoanInfoNewItem getLoanInfoNewItem(String billNo) {
        TNQBillReq tnqBillReq = new TNQBillReq();
        tnqBillReq.setBillNos(Lists.newArrayList(billNo));
        tnqBillReq.setRange("T");
        TNQBillResp tnqBillResp = (TNQBillResp) tnqBill.process(tnqBillReq);
        Assert.assertNotNull(tnqBillResp);
        List<LoanInfoNewItem> loanList = tnqBillResp.getLoanList();
        Assert.assertNotNull(loanList);
        return loanList.get(0);
    }

    private String loanCaseJson(String path, String fileName) {
        try {
            ClassLoader classLoader = this.getClass().getClassLoader();
            InputStream resource = StringUtils.isBlank(path) ? classLoader.getResourceAsStream(fileName) :
                    classLoader.getResourceAsStream(path + File.separator + fileName);
            byte[] data = new byte[resource.available()];
            resource.read(data);
            String json = StringUtils.toEncodedString(data, Charsets.UTF_8);
            resource.close();
            return json;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private <T> T loanTestObject(String path, String fileName, Class<T> clazz) {
        String data = loanCaseJson(path, fileName);
        return JSON.parseObject(data, clazz);
    }

    private String btBillNo() {
        return "BT" + DateUtils.format(new Date(), DateUtils.YYMMDD) + Math.abs(UUID.randomUUID().toString().hashCode());
    }

    private String epBillNo() {
        return "EP" + DateUtils.format(new Date(), DateUtils.YYMMDD) + Math.abs(UUID.randomUUID().toString().hashCode());
    }
}
