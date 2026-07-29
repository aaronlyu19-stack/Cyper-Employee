package cn.sunline.service.bpmlimitwhite;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.message.consumer.BpmLimitWhiteListMsg;
import cn.sunline.cls.base.facility.message.consumer.BpmLimitWhiteConsumer;
import cn.sunline.cls.base.facility.query.CustInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsAccountLimitWhite;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 〈一句话功能简述〉<br>
 * RiskAccountEngineConsumer单测
 *
 * @author wangtaotao
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 */
@Ignore
public class BpmLimitWhiteConsumerTest extends BaseTest {

    @Autowired
    private BpmLimitWhiteConsumer bpmLimitWhiteConsumer;
    @Autowired
    private CustInquirer custInquirer;

    @Test
    public void testAdd(){
        BpmLimitWhiteListMsg bpmlimitwhite = loanTestObject("bpmlimitwhite", "add.json", BpmLimitWhiteListMsg.class);
        bpmLimitWhiteConsumer.dealLimitWhiteList(bpmlimitwhite);

        String uid = "b4cbccfa-0224-4e1b-9c82-b910815d85fe";
        ClsAccountLimitWhite cash = custInquirer.findAccountLimitWhite(uid, "CASH");
        ClsAccountLimitWhite businessLoan = custInquirer.findAccountLimitWhite(uid, "BUSINESS_LOAN");
        ClsAccountLimitWhite enjoyPay = custInquirer.findAccountLimitWhite(uid, "ENJOY_PAY");
        Assert.assertNotNull(cash);
        Assert.assertNotNull(businessLoan);
        Assert.assertNotNull(enjoyPay);
    }

    @Test
    public void testDelete(){
        BpmLimitWhiteListMsg bpmlimitwhite = loanTestObject("bpmlimitwhite", "delete.json", BpmLimitWhiteListMsg.class);
        bpmLimitWhiteConsumer.dealLimitWhiteList(bpmlimitwhite);

        String uid = "b4cbccfa-0224-4e1b-9c82-b910815d85fe";
        ClsAccountLimitWhite cash = custInquirer.findAccountLimitWhite(uid, "CASH");
        ClsAccountLimitWhite businessLoan = custInquirer.findAccountLimitWhite(uid, "BUSINESS_LOAN");
        ClsAccountLimitWhite enjoyPay = custInquirer.findAccountLimitWhite(uid, "ENJOY_PAY");
        Assert.assertNull(cash);
        Assert.assertNull(businessLoan);
        Assert.assertNotNull(enjoyPay);
    }
}
