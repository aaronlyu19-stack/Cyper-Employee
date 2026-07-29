package cn.caijiajia.channelcore.difference.ppd.conver.access;

import cn.caijiajia.card.common.resp.UserCertificateHashResp;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdInDTO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.difference.ppd.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

public class PPdAccessConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private PPdAccessConvert ppdAccessConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private CustomerCenterGrayService customerCenterGrayService;

    @Test
    public void test() throws Exception {

        UserCertificateHashResp userCertificateHashResp = new UserCertificateHashResp();
        Mockito.when(customerCenterGrayService.getUserCertificateHashByMd5(Mockito.anyString(),Mockito.anyString(), Mockito.anyString(),Mockito.anyString()))
                        .thenReturn(userCertificateHashResp);

        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(PPdInDTO.builder().build());
        ppdAccessConvert.convertorToRequest(JSONObject.parseObject("{\"md5\": \"D41D8CD98F00B204E9800998ECF8427E\", \"name\": \"\\u9c81\\u96c5\\u6657\", \"productId\": \"60019\"}  "));

        DefaultResponseBody defaultResponseBody = new DefaultResponseBody();
        defaultResponseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());
        ppdAccessConvert.convertToDto(defaultResponseBody);

    }


}
