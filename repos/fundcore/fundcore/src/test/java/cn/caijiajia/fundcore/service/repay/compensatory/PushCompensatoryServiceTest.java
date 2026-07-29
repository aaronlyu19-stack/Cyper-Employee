package cn.caijiajia.fundcore.service.repay.compensatory;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.repay.SendCompensatoryBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import junit.framework.TestCase;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class PushCompensatoryServiceTest extends BaseTest {

    @Autowired
    private PushCompensatoryService service;

    @Test
    public void testPushCompensatory() {
        SendCompensatoryBo sendCompensatoryBo = new SendCompensatoryBo();
        sendCompensatoryBo.setBank(BankEnum.SPDBANK.getBankName());
        sendCompensatoryBo.setCompensatoryDay(14);
        service.pushCompensatory(sendCompensatoryBo);

    }
}
