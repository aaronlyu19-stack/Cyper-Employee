package cn.caijiajia.channelcore.difference.jingdong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepaySubmitResponse;
import cn.caijiajia.channelcore.difference.jingdong.service.JingdongBindCardService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/12 15:27
 */
public class JingdongRepaySubmitConvertTest {


    @Mock
    private RepayBasicServiceImpl repayBasicService;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private JingdongBindCardService jingdongBindCardService;

    @InjectMocks
    private JingdongRepaySubmitConvert jingdongRepaySubmitConvert;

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
        JingdongRepaySubmitRequest expectedRequest = new JingdongRepaySubmitRequest();
        expectedRequest.setRepaymentNo("1111");
        expectedRequest.setPaymentNo("2222");
        expectedRequest.setType("REPAYMENT");
        expectedRequest.setTradeType("PAY");
        expectedRequest.setPeriod("3");
        expectedRequest.setBankCardInfo(JingdongRepaySubmitRequest.BankCardInfo.builder().build());

        // Mock dependencies
        RepayOrder repayOrder = new RepayOrder();
        Mockito.when(repayBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(null);
        LendOrder lendOrder = new LendOrder();
        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(lendOrder);
        Mockito.when(jingdongBindCardService.idempCompelBindCard(Mockito.any())).thenReturn("");

        // Act
        RepaySubmitRequest actualResponse = (RepaySubmitRequest) jingdongRepaySubmitConvert.convertorToRequest(JSON.toJSONString(expectedRequest));

    }

    @Test
    public void convertToDto() {
        JingdongRepaySubmitRequest expectedRequest = new JingdongRepaySubmitRequest();
        expectedRequest.setRepaymentNo("1111");
        expectedRequest.setPaymentNo("2222");
        expectedRequest.setType("REPAYMENT");
        expectedRequest.setTradeType("PAY");
        expectedRequest.setPeriod("3");
        expectedRequest.setBankCardInfo(JingdongRepaySubmitRequest.BankCardInfo.builder().build());
        HttpReqContextLocal.get().getArguments().put("serviceData","1111");
        HttpReqContextLocal.getArgs().put("jingdongRepaySubmitRequest",expectedRequest);
        // 创建一个DefaultResponseBody对象作为输入参数
        DefaultResponseBody responseBody = new DefaultResponseBody();
        // 调用convertToDto方法，将DefaultResponseBody对象转换为Response对象
        JingdongRepaySubmitResponse actualResponse = (JingdongRepaySubmitResponse) jingdongRepaySubmitConvert.convertToDto(responseBody);
    }

    @Test
    public void exceptionConvert() {
    }
}