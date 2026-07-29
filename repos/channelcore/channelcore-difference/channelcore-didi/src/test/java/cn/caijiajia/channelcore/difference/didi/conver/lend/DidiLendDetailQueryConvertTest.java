package cn.caijiajia.channelcore.difference.didi.conver.lend;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendDetailQueryRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendDetailQueryResponse;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.config.Configs;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;

public class DidiLendDetailQueryConvertTest  extends PowerMockBaseTest {

    @InjectMocks
    DidiLendDetailQueryConvert didiLendDetailQueryConvert;
    @Mock
    private Configs configs;

    @Test
    public void convertorToRequest() {
        DidiLendDetailQueryRequest didiLendDetailQueryRequest=new DidiLendDetailQueryRequest();
        didiLendDetailQueryRequest.setApplicationId("1212121");
        didiLendDetailQueryRequest.setLoanOrderId("21213212");

        didiLendDetailQueryConvert.convertorToRequest(didiLendDetailQueryRequest);
    }

    @Test
    public void convertToDto() {
        DidiLendDetailQueryResponse didiLendDetailQueryResponse=new DidiLendDetailQueryResponse();
        didiLendDetailQueryConvert.convertToDto(didiLendDetailQueryResponse);
    }

    @Test
    public void exceptionConvert() {
        didiLendDetailQueryConvert.exceptionConvert(new ServiceException());
    }
}