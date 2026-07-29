package cn.caijiajia.accountingoperation.negotiateRepay;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.req.negotiateRepayment.NegotiateRepaymentTrialReq;
import cn.caijiajia.accountingoperation.common.resp.negotiateRepayment.NegotiateRepayTrialAmountResp;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.AccountBillWorkShopService;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayServiceImpl;
import cn.caijiajia.accountingoperation.service.negotiateRepayment.NegotiateRepayService;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CommonRuleElementObject;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.sun.xml.fastinfoset.util.ValueArray;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import static cn.caijiajia.accountingoperation.constant.NegotiateConstants.GuaranteeCompanyInfo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/22 13:43
 */
// @Ignore
public class RegotiateRepayTest  extends BaseTest {
    @Autowired
    private NegotiateRepayServiceImpl negotiateRepayService;
    @Autowired
    private AccountBillWorkShopService accountBillWorkShopService;
    @Resource
    private TnqBillClientProxy billClientProxy;
    @Test
    public void negotiateRepayTrialAmountTest() {
        NegotiateRepaymentTrialReq trialReq = NegotiateRepaymentTrialReq.builder()
                .orderNo("CH202309151000018")
                .uid("2d0e1f4e-efc5-4ad3-9289-6e20789d3fd8")
                .internalHandleId("0d4eec05-d102-4be0-8d9f-210435252b7b")
                .handleId(2140l).build();
        NegotiateRepayTrialAmountResp resp = negotiateRepayService.negotiateRepayTrialAmount(trialReq);
    }

    @Test
    public void getBasicConfigTest() {
        // 担保方检查
        boolean b = negotiateRepayService.checkGuarantee("FOCUS_LOAN", "FOCUS_LOAN_ZHX", GuaranteeCompanyInfo);
        System.out.println(b);
    }

    @Test
    public void testGetFirstNegotiateDateRange() {
        // 账务车间获取’首期还款日与当前日期最大间隔参数‘
        Integer result = negotiateRepayService.getFirstNegotiateDateRange();
        System.out.println(result);
    }

    @Test
    public void testCheckOffLineReverseRepay() {
        // 线下还款预约-检查是否可还
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = billClientProxy.findByUidBill("48c76277-4623-4c93-a5fd-a87fc2f10f76", "CH202304101000034", RangeType.L);
        negotiateRepayService.validateOfflineReserveRepay(loanInfoNewItemFeignV2);
    }


}
