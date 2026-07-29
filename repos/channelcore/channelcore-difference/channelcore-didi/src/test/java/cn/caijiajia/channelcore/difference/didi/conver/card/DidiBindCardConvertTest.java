package cn.caijiajia.channelcore.difference.didi.conver.card;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.didi.conver.access.DidiAccessConvert;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.config.Configs;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.annotation.Resource;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class DidiBindCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    DidiBindCardConvert didiBindCardConvert;
    @Mock
    private Configs configs;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private IVcodeService vcodeService;

    @Test
    public void convertorToRequest() {
        UserApply userApply = new UserApply();
        try {
            when(userApplyWrapMapper,"getUserApplyBySerial",any(),any()).thenReturn(userApply);

        } catch (Exception e) {
            e.printStackTrace();
        }
        HttpReqContextLocal.creation();
        JSONObject jsonObject=new JSONObject();
        jsonObject.put("123",123);
        didiBindCardConvert.convertorToRequest(jsonObject);
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        BindCardResponse bindCardResponse = new BindCardResponse();
        bindCardResponse.setResult("S");
        didiBindCardConvert.convertToDto(bindCardResponse);

    }

    @Test
    public void exceptionConvert() {
        try {
            didiBindCardConvert.exceptionConvert(new Exception());
        } catch (Exception e) {
//            e.printStackTrace();
        }
    }
}