package cn.caijiajia.fundcore.service.fundcore.lend.pre.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class PreLendServiceTest extends BaseTest {

    @Autowired
    private PreLendService preLendService;


    @Test
    public void testLend() {
        LendForm lendForm = new LendForm();
        lendForm.setUid("111");
        lendForm.setBizSerial("111");
        preLendService.lend(lendForm);

    }
}
