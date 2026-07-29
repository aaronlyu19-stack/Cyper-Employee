package cn.caijiajia.channelcore.difference.tckj.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 16:27
 */
public class TckjLendTrialConvertTest {

    @Mock
    private ValidateUtil validateUtilMock;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapperMock;

    @InjectMocks
    private TckjLendTrialConvert tckjLendTrialConvert;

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
        // Arrange
        TckjLendTrialRequest tckjLendTrialRequest = new TckjLendTrialRequest();
        tckjLendTrialRequest.setOpenId("testOpenId");
        tckjLendTrialRequest.setAmount(100);
        tckjLendTrialRequest.setOrderId(1L);
        tckjLendTrialRequest.setTerm(3);
        String channel = "testChannel";

        // Mock dependencies
        Mockito.when(userApplyWrapMapperMock.getUserApplyPassByCuid(Mockito.eq("testOpenId"), Mockito.eq(channel))).thenReturn(new UserApply());

        // Act
        Request result = tckjLendTrialConvert.convertorToRequest(JSON.toJSONString(tckjLendTrialRequest));

    }

    @Test
    public void convertToDto() {
        LendTrialResponse lendTrialResponse = new LendTrialResponse();
        LendTrialResp trialResp = new LendTrialResp();
        trialResp.setActualAnnualFeeRate(new BigDecimal(0.35));
        trialResp.setRealAnnualFeeRate(new BigDecimal(0.35));

        List<LendTrialResp.PlanResp> planResps = Lists.newArrayList();
        LendTrialResp.PlanResp planResp = LendTrialResp.PlanResp.builder()
                .principal(100)
                .amount(1000)
                .fee(10)
                .period(1)
                .repaymentDate(new Date().getTime())
                .warrantyFee(10)
                .build();

        planResps.add(planResp);
        trialResp.setPlanResps(planResps);

        HttpReqContextLocal.get().refreshArgument("serviceData", trialResp);


        Response response = tckjLendTrialConvert.convertToDto(lendTrialResponse);

    }
}