package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class PersonasFeignClientProxyTest extends BaseTest {


    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;


    @Test
    public void findCustomer() {
        CustomerInfoRes customer = personasFeignClientProxy.findCustomer("9f783904-c0f3-4a17-a940-b9c0746cd8c3", false);
        System.out.println();
    }

    @Test
    public void find() {
        OrderInfoQueryByUserReq orderInfoQueryByUserReq = new OrderInfoQueryByUserReq();
        orderInfoQueryByUserReq.setPhoneNum("13622002558");
        CustomerInfoRes customerInfoRes = personasFeignClientProxy.find(orderInfoQueryByUserReq);
        System.out.println();
    }

}
