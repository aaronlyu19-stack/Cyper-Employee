package cn.caijiajia.channelcore.test.service.proxy;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.UserCertificateHashResp;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.test.BaseSpringTest;
import cn.caijiajia.customercenter.base.enums.HashTypeEnum;
import cn.caijiajia.personas.common.req.CustomerInfoListReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.common.resp.UserHashResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Ignore
public class CustomerCenterGrayServiceTest extends BaseSpringTest {

    @Autowired
    private CustomerCenterGrayService customerCenterGrayService;

    @Test
    public void testUserApplyInfo(){
        String idNo = "653126198808070693";
        String mobile = "13754109606";
        String md5IDNo = "19b102551023030676caba0cec979d57";
        String md5Mobile = "98537cc5f5aefa7dab2c4aebd8f30c08";
        String uid = "e9e0e330-f819-407e-a909-70991e851fbc";
        String channel = "";
        String cardId = "fae50494-bd6c-4196-a819-70dca2483927";
        List<UserApplyInfoResp> userApplyInfo = customerCenterGrayService.getUserApplyInfo(channel, uid);
        System.out.println(JSON.toJSON(userApplyInfo));
        UserRealInfo userInfoByCertInfo = customerCenterGrayService.getUserInfoByCertInfo(channel, idNo, 1);
        System.out.println(JSON.toJSON(userInfoByCertInfo));
        UserRealInfo userInfoByUid = customerCenterGrayService.getUserInfoByUid(channel, uid);
        System.out.println(JSON.toJSON(userInfoByUid));
        CustomerInfoListReq req = CustomerInfoListReq.builder().mobiles(Lists.newArrayList(mobile)).build();
        List<CustomerInfoRes> customerInfoRes = customerCenterGrayService.queryCustomerInfoList(channel, req);
        System.out.println(JSON.toJSON(customerInfoRes));
        UserHashResp userHashByMd5 = customerCenterGrayService.getUserHashByMd5(channel, md5IDNo, HashTypeEnum.CERTIFICATE_NO_MD5.getType(), uid);
        System.out.println(JSON.toJSON(userHashByMd5));
        userHashByMd5 = customerCenterGrayService.getUserHashByMd5(channel,md5Mobile,HashTypeEnum.MOBILE_MD5.getType(),uid);
        System.out.println(JSON.toJSON(userHashByMd5));
        UserCertificateHashResp userCertificateHashByMd5 = customerCenterGrayService.getUserCertificateHashByMd5(channel, md5IDNo, HashTypeEnum.CERTIFICATE_NO_MD5.getType(), uid);
        System.out.println(JSON.toJSON(userCertificateHashByMd5));
        CardWrapper cardByCardId = customerCenterGrayService.getCardByCardId(channel, uid, cardId);
        System.out.println(JSON.toJSON(cardByCardId));


    }
}
