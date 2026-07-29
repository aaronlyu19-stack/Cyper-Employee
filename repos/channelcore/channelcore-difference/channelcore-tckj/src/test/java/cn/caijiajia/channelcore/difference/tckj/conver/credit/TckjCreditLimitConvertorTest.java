package cn.caijiajia.channelcore.difference.tckj.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjCreditLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 15:57
 */
public class TckjCreditLimitConvertorTest {

    @Mock
    private CreditQueryServiceImpl creditQueryService;

    @InjectMocks
    private TckjCreditLimitConvertor tckjCreditLimitConvertor;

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
        // Mock data
        TckjCreditLimitRequest tckjAccessRequest = new TckjCreditLimitRequest();
        tckjAccessRequest.setOrderId(123456L);
        tckjAccessRequest.setOpenId("user123");
        tckjAccessRequest.setIdCard("11111");
        tckjAccessRequest.setPhone("138222222");
        tckjAccessRequest.setUserName("hhh");

        UserApply userApply = new UserApply();
        userApply.setSerial(String.valueOf(789012));
        userApply.setStatus(CreditStatusEnum.ACCEPTED.name());

        List<UserApply> userApplyList = new ArrayList<>();
        userApplyList.add(userApply);

        Mockito.when(creditQueryService.queryUserApplyByCuid(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApplyList);

        // Execute the function
        Request request = tckjCreditLimitConvertor.convertorToRequest(JSON.toJSONString(tckjAccessRequest));

    }

    @Test
    public void convertToDto() {
        CreditLimitResponse creditLimitResponse = new CreditLimitResponse();
        // Arrange
        creditLimitResponse.setAvailableAmount(new BigDecimal(10000));
        // Act
        Response response = tckjCreditLimitConvertor.convertToDto(creditLimitResponse);

    }
}