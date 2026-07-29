package cn.caijiajia.channelcore.difference.jingdong.conver.access;

import cn.caijiajia.channelcore.difference.jingdong.conver.lend.JingdongLendQueryConvert;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.access.JingdongAccessRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.access.JingdongAccessResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;

public class JingdongAccessConvertTest extends PowerMockBaseTest {
    @InjectMocks
    private JingdongAccessConvert jingdongAccessConvert;
    @Mock
    private ConfigsUtil configsUtil;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        JingdongAccessRequest jingdongAccessRequest=new JingdongAccessRequest();
        jingdongAccessRequest.setBusinessType("LOAN_APPLY");
        JingdongAccessRequest.UserInfo userInfo=new JingdongAccessRequest.UserInfo();
        userInfo.setCertType("IdNo");
        userInfo.setEncryptedCertNo("IdNo0000001");
        userInfo.setUserId("userId00001");
        userInfo.setUsername("userName");

        jingdongAccessRequest.setUserInfo(userInfo);
        jingdongAccessConvert.convertorToRequest(JSONObject.toJSONString(jingdongAccessRequest));
    }

    @Test
    public void convertToDto() {
        jingdongAccessConvert.convertToDto(new JingdongAccessResponse());
    }
}