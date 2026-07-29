package cn.sunline.controller;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.helper.BillNoGenerate;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class BillNoGenerateTest extends BaseTest {
    @Autowired
    private BillNoGenerate billNoGenerate;

    @Test
    public void test(){
        String clsLoan = billNoGenerate.genContrNoV1("CS");
        System.out.println(clsLoan);
    }
}
