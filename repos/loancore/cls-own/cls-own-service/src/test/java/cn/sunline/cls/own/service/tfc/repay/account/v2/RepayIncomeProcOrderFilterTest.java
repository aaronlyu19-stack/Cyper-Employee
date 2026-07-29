package cn.sunline.cls.own.service.tfc.repay.account.v2;

import cn.sunline.cls.base.facility.migrate.LoanLogExtInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.compress.utils.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/11/28 1:35 PM
 */
public class RepayIncomeProcOrderFilterTest {

    @Test
    public void testFinalRepayStatus1(){
        List<ClsLoanLog> clsLoanLogList = Lists.newArrayList();
        ClsLoanLog clsLoanLog = new ClsLoanLog();
        clsLoanLog.setEventId("1");
        clsLoanLog.setPostLoanStatus("A");
        clsLoanLogList.add(clsLoanLog);

        ClsLoanLog clsLoanLog2 = new ClsLoanLog();
        clsLoanLog2.setEventId("3");
        clsLoanLog2.setPostLoanStatus("Z");
        clsLoanLogList.add(clsLoanLog2);
        ReflectionTestUtils.invokeMethod(new RepayIncomeProcOrderFilter(), "updateFinalRepayStatus", clsLoanLogList);
        clsLoanLogList.forEach(log-> Assert.assertEquals(JSONObject.parseObject(log.getExtInfo(), LoanLogExtInfo.class).getFinalOrderRepaymentStatus(), "Z"));
        System.out.println(JSONObject.toJSONString(clsLoanLogList));
    }

    @Test
    public void testFinalRepayStatus2(){
        List<ClsLoanLog> clsLoanLogList = Lists.newArrayList();
//        ClsLoanLog clsLoanLog = new ClsLoanLog();
//        clsLoanLog.setEventId("1");
//        clsLoanLog.setPostLoanStatus("A");
//        clsLoanLogList.add(clsLoanLog);
//
//        ClsLoanLog clsLoanLog2 = new ClsLoanLog();
//        clsLoanLog2.setEventId("3");
//        clsLoanLog2.setPostLoanStatus("Z");
//        clsLoanLogList.add(clsLoanLog2);
        ReflectionTestUtils.invokeMethod(new RepayIncomeProcOrderFilter(), "updateFinalRepayStatus", clsLoanLogList);
        clsLoanLogList.forEach(log-> Assert.assertEquals(JSONObject.parseObject(log.getExtInfo(), LoanLogExtInfo.class).getFinalOrderRepaymentStatus(), "Z"));
        System.out.println(JSONObject.toJSONString(clsLoanLogList));
    }

    @Test
    public void testFinalRepayStatus3(){
        List<ClsLoanLog> clsLoanLogList = Lists.newArrayList();
        ClsLoanLog clsLoanLog = new ClsLoanLog();
        clsLoanLog.setEventId("1");
        clsLoanLog.setPostLoanStatus("Z");
        clsLoanLog.setExtInfo("{}");
        clsLoanLogList.add(clsLoanLog);
        ReflectionTestUtils.invokeMethod(new RepayIncomeProcOrderFilter(), "updateFinalRepayStatus", clsLoanLogList);
        clsLoanLogList.forEach(log-> Assert.assertEquals(JSONObject.parseObject(log.getExtInfo(), LoanLogExtInfo.class).getFinalOrderRepaymentStatus(), "Z"));
        System.out.println(JSONObject.toJSONString(clsLoanLogList));
    }
    @Test
    public void testFinalRepayStatus4(){
        List<ClsLoanLog> clsLoanLogList = Lists.newArrayList();
        ClsLoanLog clsLoanLog = new ClsLoanLog();
        clsLoanLog.setEventId("1");
        clsLoanLog.setPostLoanStatus("Z");
        LoanLogExtInfo loanLogExtInfo = new LoanLogExtInfo();
        loanLogExtInfo.setRefundType("xsq");
        clsLoanLog.setExtInfo(JSONObject.toJSONString(loanLogExtInfo));
        clsLoanLogList.add(clsLoanLog);
        ReflectionTestUtils.invokeMethod(new RepayIncomeProcOrderFilter(), "updateFinalRepayStatus", clsLoanLogList);
        clsLoanLogList.forEach(log-> {
            Assert.assertEquals(JSONObject.parseObject(log.getExtInfo(), LoanLogExtInfo.class).getFinalOrderRepaymentStatus(), "Z");
            Assert.assertEquals(JSONObject.parseObject(log.getExtInfo(), LoanLogExtInfo.class).getRefundType(), "xsq");
        });
        System.out.println(JSONObject.toJSONString(clsLoanLogList));
    }

    @Test
    public void testFinalRepayStatus5(){
        // 多订单场景
        List<ClsLoanLog> clsLoanLogList = Lists.newArrayList();
        ClsLoanLog clsLoanLog = new ClsLoanLog();
        clsLoanLog.setEventId("1");
        clsLoanLog.setPostLoanStatus("A");
        clsLoanLog.setBillNo("aaa");
        clsLoanLogList.add(clsLoanLog);


        ClsLoanLog clsLoanLog2 = new ClsLoanLog();
        clsLoanLog2.setEventId("2");
        clsLoanLog2.setPostLoanStatus("S");
        clsLoanLog2.setBillNo("bbb");
        clsLoanLogList.add(clsLoanLog2);

        ClsLoanLog clsLoanLog3 = new ClsLoanLog();
        clsLoanLog3.setEventId("3");
        clsLoanLog3.setPostLoanStatus("Z");
        clsLoanLog3.setBillNo("bbb");
        clsLoanLogList.add(clsLoanLog3);

        ReflectionTestUtils.invokeMethod(new RepayIncomeProcOrderFilter(), "updateFinalRepayStatus", clsLoanLogList);
        clsLoanLogList.forEach(log-> {
            if(log.getBillNo().equals("aaa")){
                Assert.assertEquals(JSONObject.parseObject(log.getExtInfo(), LoanLogExtInfo.class).getFinalOrderRepaymentStatus(), "A");
            }else{
                Assert.assertEquals(JSONObject.parseObject(log.getExtInfo(), LoanLogExtInfo.class).getFinalOrderRepaymentStatus(), "Z");
            }
        });
        System.out.println(JSONObject.toJSONString(clsLoanLogList));
    }
}