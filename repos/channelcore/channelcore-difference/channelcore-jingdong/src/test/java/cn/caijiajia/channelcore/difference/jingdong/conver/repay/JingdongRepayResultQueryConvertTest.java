package cn.caijiajia.channelcore.difference.jingdong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayResultQueryRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayResultQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/12 15:21
 */
public class JingdongRepayResultQueryConvertTest {


    @Mock
    private RepayBasicServiceImpl repayBasicService;

    @InjectMocks
    private JingdongRepayResultQueryConvert jingdongRepayResultQueryConvert;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(JingdongSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, JingdongSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, JingdongSystemConstant.RouteName_Code);

    }

    @Test
    public void convertorToRequest() {
        // Arrange
        JingdongRepayResultQueryRequest jingdongRepayQueryRequest = new JingdongRepayResultQueryRequest();
        jingdongRepayQueryRequest.setRepaymentNo("111");
        jingdongRepayQueryRequest.setPaymentNo("111");
        jingdongRepayQueryRequest.setTradeType("PAY");

        RepayOrder repayOrder = new RepayOrder();
        Mockito.when(repayBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(repayOrder); // Mock the repayOrder

        // Act
        Request result = jingdongRepayResultQueryConvert.convertorToRequest(JSON.toJSONString(jingdongRepayQueryRequest));


    }

    @Test
    public void convertToDto() {
        // Mocking repayOrder
        RepayOrder mockRepayOrder = new RepayOrder();
        mockRepayOrder.setStatus(RepayOrderStatusEnum.REPAY_SUCCESS.name());
        mockRepayOrder.setResultInfo("{\"repayAmount\":100}");
        mockRepayOrder.setUpdatedAt(new Date());

        // Mocking HttpReqContextLocal
        HttpReqContextLocal.getArgs().put("repayOrder", mockRepayOrder);

        RepayQueryResponse repayQueryResponse = new RepayQueryResponse();
        // Running the function to be tested
        JingdongRepayResultQueryResponse result = (JingdongRepayResultQueryResponse) jingdongRepayResultQueryConvert.convertToDto(repayQueryResponse);


    }
}