package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.loanutil.enums.BankEnum;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.HashMap;
import java.util.Map;

public class IRepaySplitCustomSerivceImplTest extends BaseMockTest {

    @InjectMocks
    private IRepaySplitCustomSerivceImpl serivce;

    @Test
    public void testCanSplit(){
        PreRepayReq repayReq = new PreRepayReq();
        Map<String, Integer> resultMap = new HashMap<>();

        Boolean res = serivce.canSplit(repayReq, resultMap);
        Assert.assertEquals(true,res);
    }

    @Test
    public void testGetBank(){
        BankEnum bank = serivce.getBank();
        Assert.assertEquals(bank,BankEnum.JMX);
    }

}