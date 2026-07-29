package cn.caijiajia.channelcore.difference.tckj.conver.card;

import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjQueryBankRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 15:04
 */
public class TckjQueryBankConvertorTest {


    @InjectMocks
    private TckjQueryBankConvertor tcpQueryBankConvertor;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.TCKJ.getChannel());

    }

    @Test
    public void convertorToRequest() {
        TckjQueryBankRequest tckjQueryBankRequest = TckjQueryBankRequest.builder()
                .openId("1111")
                .build();
        Request request = tcpQueryBankConvertor.convertorToRequest(JSON.toJSONString(tckjQueryBankRequest));
    }

    @Test
    public void convertToDto() {
        // Create a dummy QueryBankResponse object
        QueryBankResponse queryBankResponse = new QueryBankResponse();
        List<QueryBankResponse.BankResponse> bankList = new ArrayList<>();
        QueryBankResponse.BankResponse bankResponse1 = new QueryBankResponse.BankResponse();
        bankResponse1.setBankNo("123");
        bankResponse1.setBankName("Bank A");
        bankList.add(bankResponse1);
        QueryBankResponse.BankResponse bankResponse2 = new QueryBankResponse.BankResponse();
        bankResponse2.setBankNo("456");
        bankResponse2.setBankName("Bank B");
        bankList.add(bankResponse2);
        queryBankResponse.setBankList(bankList);

        // Call the convertToDto method
        Response response = tcpQueryBankConvertor.convertToDto(queryBankResponse);

    }
}