package cn.caijiajia.channelcore.difference.didi.conver.credit;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.difference.didi.conver.contract.DidiContractUrlConvert;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.credit.DidiCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.Configs;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DidiCreditApplyConvertTest  extends PowerMockBaseTest {

    @InjectMocks
    DidiCreditApplyConvert didiCreditApplyConvert;
    @Mock
    private Configs configs;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private Validator validator;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Before
    public void init(){
        HttpReqContextLocal.creation();
        Map<String, Object> facts = new HashMap<>();
        CreditApplyRequest creditApplyRequest =new CreditApplyRequest();
        facts.put("creditApplyRequest",creditApplyRequest);
        facts.put("lawId","lawId");

        HttpReqContextLocal.getArgs().put("facts",facts);
    }

    @Test
    public void convertorToRequest() {

        JSONObject jsonObject=new JSONObject();
        jsonObject.put("123",123);
        jsonObject.put("contractType","CREDIT");
        DidiCreditApplyRequest.OcrInfo ocrInfo=DidiCreditApplyRequest.OcrInfo.builder()
                .build();
        DidiCreditApplyRequest.UserInfo userInfo=DidiCreditApplyRequest.UserInfo.builder()
                .ocrInfo(ocrInfo)
                .build();
        jsonObject.put("userInfo",userInfo);
        didiCreditApplyConvert.convertorToRequest(jsonObject);
    }

    @Test
    public void convertToDto() {
        DefaultResponseBody responseBody = new DefaultResponseBody();
        didiCreditApplyConvert.convertToDto(responseBody);
    }


    @Test
    public void convertToDto1() {
        DefaultResponseBody responseBody = new DefaultResponseBody();
        responseBody.setResult("S");
        didiCreditApplyConvert.convertToDto(responseBody);
    }

    @Test
    public void exceptionConvert() {
        try {
            didiCreditApplyConvert.exceptionConvert(new Exception());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}