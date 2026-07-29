package cn.caijiajia.channelcore.difference.tckj.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendQueryRequest;
import cn.caijiajia.channelcore.difference.tckj.service.lend.TckjLendResultService;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 16:26
 */
public class TckjLendQueryConvertTest {

    @InjectMocks
    private TckjLendQueryConvert tckjLendQueryConvert;

    @Spy
    private TckjLendResultService tckjLendResultService;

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

        // Create expected result
        TckjLendQueryRequest expectedResult = TckjLendQueryRequest.builder()
                .openId("user123")
                .orderId(123L)
                .build();

        // Call the method to be tested
        Request result = tckjLendQueryConvert.convertorToRequest(JSON.toJSONString(expectedResult));


    }

    @Test
    public void convertToDto() {
        // Mocking required objects
        LendOrder serviceDataOrder = new LendOrder();
        serviceDataOrder.setMessage("Test Message");
        serviceDataOrder.setLentTime(Date.valueOf("2022-01-01"));
        serviceDataOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());

        OrdersInfo serviceData = new OrdersInfo();
        serviceData.setAnnualFeeRate(BigDecimal.valueOf(0.05));

        HttpReqContextLocal.get().refreshArgument("serviceDataOrder", serviceDataOrder);
        HttpReqContextLocal.get().refreshArgument("serviceData", serviceData);

        // Calling the function
        Response actualResponse = tckjLendQueryConvert.convertToDto(null);


    }
}