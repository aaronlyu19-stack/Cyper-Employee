package cn.caijiajia.channelcore.difference.tckj.conver.loan;

import cn.caijiajia.channelcore.difference.tckj.entity.webvo.loan.TckjLoanQueryRequest;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 17:09
 */
public class TckjLoanQueryConvertTest {

    @InjectMocks
    private TckjLoanQueryConvert tckjLoanQueryConvert;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.TCKJ.getChannel());
    }

    @Test
    public void convertorToRequest() {
        TckjLoanQueryRequest tckjLoanQueryRequest = new TckjLoanQueryRequest();
        tckjLoanQueryRequest.setOrderId(Long.valueOf("1111"));
        tckjLoanQueryRequest.setOpenId(String.valueOf(1111));

        // Convert the object to a request
        TckjLoanQueryRequest request = (TckjLoanQueryRequest) tckjLoanQueryConvert.convertorToRequest(JSON.toJSONString(tckjLoanQueryRequest));


    }

    @Test
    public void convertToDto() {
    }
}