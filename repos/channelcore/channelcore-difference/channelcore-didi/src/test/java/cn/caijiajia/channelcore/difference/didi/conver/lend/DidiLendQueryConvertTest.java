package cn.caijiajia.channelcore.difference.didi.conver.lend;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendQueryRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.config.Configs;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;

public class DidiLendQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    DidiLendQueryConvert didiLendQueryConvert;
    @Mock
    private Configs configs;

    @Test
    public void convertorToRequest() {
        DidiLendQueryRequest didiLendQueryRequest =new DidiLendQueryRequest();
        didiLendQueryRequest.setLoanOrderId("3121212");
        didiLendQueryConvert.convertorToRequest(JSONObject.toJSONString(didiLendQueryRequest));
    }

    @Test
    public void convertToDto() {
        didiLendQueryConvert.convertToDto(new Object());
    }

    @Test
    public void exceptionConvert() {
        didiLendQueryConvert.exceptionConvert(new Exception());
    }

    @Test
    public void exceptionConvert01() {
        didiLendQueryConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST));
    }


}