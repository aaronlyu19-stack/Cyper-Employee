package cn.caijiajia.channelcore.difference.didi.conver.contract;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.difference.didi.conver.card.DidiSigningCardConvert;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.contract.DidiContractUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.Configs;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.annotation.Resource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class DidiContractUrlConvertTest  extends PowerMockBaseTest {

    @InjectMocks
    DidiContractUrlConvert didiContractUrlConvert;
    @Mock
    private Configs configs;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        JSONObject jsonObject=new JSONObject();
        jsonObject.put("123",123);
        jsonObject.put("contractType","CREDIT");

        didiContractUrlConvert.convertorToRequest(jsonObject);
    }

    @Test
    public void convertToDto() {
        ContractUrlResponse contractUrlResponse= ContractUrlResponse.builder().build();

        HttpReqContextLocal.creation();

        DidiContractUrlRequest didiContractUrlRequest =new DidiContractUrlRequest();
        didiContractUrlRequest.setContractType("CREDIT");
        HttpReqContextLocal.getArgs().put("didiContractUrlRequest",didiContractUrlRequest);
        didiContractUrlConvert.convertToDto(contractUrlResponse);
    }

    @Test
    public void convertToDto1() {
        ContractUrlResponse contractUrlResponse= ContractUrlResponse.builder().build();

        HttpReqContextLocal.creation();

        DidiContractUrlRequest didiContractUrlRequest =new DidiContractUrlRequest();
        didiContractUrlRequest.setContractType("APPLY");
        HttpReqContextLocal.getArgs().put("didiContractUrlRequest",didiContractUrlRequest);

        List<ContractUrlResponse> contractUrlResponseList=new ArrayList<>();
        ContractUrlResponse contractUrlResponse1= ContractUrlResponse.builder()
                .contractPage(2)
                .build();

        ContractUrlResponse contractUrlResponse2= ContractUrlResponse.builder()
                .contractPage(3)
                .build();
        contractUrlResponseList.add(contractUrlResponse1);
        contractUrlResponseList.add(contractUrlResponse2);
        HttpReqContextLocal.getArgs().put("contractUrlResponseList",contractUrlResponseList);

        didiContractUrlConvert.convertToDto(contractUrlResponse);
    }
}