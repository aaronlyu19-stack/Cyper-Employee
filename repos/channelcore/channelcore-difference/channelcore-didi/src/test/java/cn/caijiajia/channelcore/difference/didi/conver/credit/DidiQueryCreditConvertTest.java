package cn.caijiajia.channelcore.difference.didi.conver.credit;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.credit.DidiCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

import static org.junit.Assert.*;
import static reactor.core.publisher.Mono.when;

public class DidiQueryCreditConvertTest extends PowerMockBaseTest {


    @InjectMocks
    DidiQueryCreditConvert didiQueryCreditConvert;
    @Mock
    private Configs configs;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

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
        try {
            didiQueryCreditConvert.convertorToRequest(jsonObject);
        } catch (Exception e) {
//            e.printStackTrace();
        }
    }

    @Test
    public void convertorToRequest1() {

        JSONObject jsonObject=new JSONObject();
        jsonObject.put("123",123);
        jsonObject.put("contractType","CREDIT");
        DidiCreditApplyRequest.OcrInfo ocrInfo=DidiCreditApplyRequest.OcrInfo.builder()
                .build();
        DidiCreditApplyRequest.UserInfo userInfo=DidiCreditApplyRequest.UserInfo.builder()
                .ocrInfo(ocrInfo)
                .build();
        jsonObject.put("userInfo",userInfo);
        try {

            UserApplyLog userApplyLog = new UserApplyLog();
            when(userApplyLogWrapMapper,"getUserApplyLogBySerialAndChannelLatest",any(),any()).thenReturn(userApplyLog);
            didiQueryCreditConvert.convertorToRequest(jsonObject);
        } catch (Exception e) {
//            e.printStackTrace();
        }
    }

    @Test
    public void convertorToRequest2() {

        JSONObject jsonObject=new JSONObject();
        jsonObject.put("123",123);
        jsonObject.put("contractType","CREDIT");
        DidiCreditApplyRequest.OcrInfo ocrInfo=DidiCreditApplyRequest.OcrInfo.builder()
                .build();
        DidiCreditApplyRequest.UserInfo userInfo=DidiCreditApplyRequest.UserInfo.builder()
                .ocrInfo(ocrInfo)
                .build();
        jsonObject.put("userInfo",userInfo);
        try {

            UserApplyLog userApplyLog = new UserApplyLog();
            when(userApplyWrapMapper,"getUserApplyBySerial",any(),any()).thenReturn(new UserApply() );
            didiQueryCreditConvert.convertorToRequest(jsonObject);
        } catch (Exception e) {
//            e.printStackTrace();
        }
    }

    @Test
    public void convertToDto1() {
        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setResult("S");
        List<Float> loanRates = new ArrayList<>();
        loanRates.add(1f);
        queryCreditResponse.setLoanRate(loanRates);
        queryCreditResponse.setApprovalTime(121212121212121L);
        didiQueryCreditConvert.convertToDto(queryCreditResponse);
    }

    @Test
    public void convertToDto2() {
        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setResult("P");
        List<Float> loanRates = new ArrayList<>();
        loanRates.add(1f);
        queryCreditResponse.setLoanRate(loanRates);
        didiQueryCreditConvert.convertToDto(queryCreditResponse);
    }


    @Test
    public void convertToDto3() {
        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setResult("F");
        List<Float> loanRates = new ArrayList<>();
        loanRates.add(1f);
        queryCreditResponse.setLoanRate(loanRates);
        didiQueryCreditConvert.convertToDto(queryCreditResponse);
    }

    @Test
    public void exceptionConvert1() {
        HttpReqContextLocal.creation();
        ServiceException serviceException=new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode());
        didiQueryCreditConvert.exceptionConvert(serviceException);
    }

    @Test
    public void exceptionConvert2() {
        HttpReqContextLocal.creation();
        ServiceException serviceException=new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode());
        didiQueryCreditConvert.exceptionConvert(serviceException);
    }

}