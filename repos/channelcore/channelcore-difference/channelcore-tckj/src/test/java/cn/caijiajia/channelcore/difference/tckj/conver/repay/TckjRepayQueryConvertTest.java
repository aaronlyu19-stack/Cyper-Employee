package cn.caijiajia.channelcore.difference.tckj.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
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

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 17:12
 */
public class TckjRepayQueryConvertTest {

    @InjectMocks
    private TckjRepayQueryConvert tckjRepayQueryConvert;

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
        TckjRepayQueryRequest tckjRepayQueryRequest = new TckjRepayQueryRequest();
        tckjRepayQueryRequest.setOpenId("123456");
        tckjRepayQueryRequest.setRepayNo(123456789L);

        Request request = tckjRepayQueryConvert.convertorToRequest(JSON.toJSONString(tckjRepayQueryRequest));

    }

    @Test
    public void convertToDto() {
        // Arrange

        RepayQueryResponse repayQueryResponse =  new RepayQueryResponse();
        repayQueryResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        repayQueryResponse.setRemark(RespChannelCoreCode.STATUS_S.getCode());
        repayQueryResponse.setResultTime(new Date().getTime());

        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setStatus(RepayOrderStatusEnum.REPAY_SUCCESS.name());
        repayOrder.setRepayType(RepayModeEnum.PAYOFF.name());

        HttpReqContextLocal.get().refreshArgument("serviceDataRepayOrder", repayOrder);

        // Act
        Response response = tckjRepayQueryConvert.convertToDto(repayQueryResponse);

    }
}