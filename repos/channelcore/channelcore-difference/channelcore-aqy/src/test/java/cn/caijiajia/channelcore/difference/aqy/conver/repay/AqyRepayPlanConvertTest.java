package cn.caijiajia.channelcore.difference.aqy.conver.repay;

import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @author wuxiaoxing
 * @date 2023/2/9 15:45
 */
@RunWith(PowerMockRunner.class)
public class AqyRepayPlanConvertTest {

    @InjectMocks
    private AqyRepayPlanConvert aqyRepayPlanConvert;

    @Test
    public void test() {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());
        RepayPlanRequest repayPlanRequest = (RepayPlanRequest) aqyRepayPlanConvert.convertorToRequest(JSONObject.parseObject("{\n" +
                "\t\"userId\": \"111123222222\",\n" +
                "\t\"thirdOrderNo\": \"2020121233223223\"\n" +
                "}"));
        System.out.println(JSON.toJSONString(repayPlanRequest));

        RepayPlanResponse repayPlanResponse = JSON.parseObject("{\"canPrepay\":1,\"canPrepayTime\":1676532727000,\"cardNo\":\"6214850120603639\",\"repayPlans\":[{\"actAmount\":0,\"actFee\":0,\"actInterest\":0,\"actLateFee\":0,\"actPrepaymentFee\":0,\"actPrincipal\":0,\"actWarrantyFee\":0,\"amount\":34501,\"billStatus\":1,\"dueTime\":1676476800000,\"fee\":1772,\"interest\":0,\"lateFee\":0,\"periodNo\":1,\"prepaymentFee\":0,\"principal\":32729,\"remark\":\"含本金327.29元，手续费17.72元\",\"startTime\":1673884800000,\"warrantyFee\":0},{\"actAmount\":0,\"actFee\":0,\"actInterest\":0,\"actLateFee\":0,\"actPrepaymentFee\":0,\"actPrincipal\":0,\"actWarrantyFee\":0,\"amount\":34562,\"billStatus\":1,\"dueTime\":1681574400000,\"fee\":1233,\"interest\":0,\"lateFee\":0,\"periodNo\":2,\"prepaymentFee\":0,\"principal\":33329,\"remark\":\"含本金333.29元，手续费12.33元\",\"startTime\":1678982400000,\"warrantyFee\":0},{\"actAmount\":0,\"actFee\":0,\"actInterest\":0,\"actLateFee\":0,\"actPrepaymentFee\":0,\"actPrincipal\":0,\"actWarrantyFee\":0,\"amount\":34564,\"billStatus\":1,\"dueTime\":1684166400000,\"fee\":622,\"interest\":0,\"lateFee\":0,\"periodNo\":3,\"prepaymentFee\":0,\"principal\":33942,\"remark\":\"含本金339.42元，手续费6.22元\",\"startTime\":1681660800000,\"warrantyFee\":0}],\"result\":\"S\",\"thirdOrderNo\":\"123456789555666\",\"userId\":\"2211327134266081285555112144\"}",RepayPlanResponse.class);
        Response response = aqyRepayPlanConvert.convertToDto(repayPlanResponse);
        System.out.println(JSON.toJSONString(response));

        //公共异常处理
        response = aqyRepayPlanConvert.exceptionConvert(new ServiceException());
        System.out.println(JSON.toJSONString(response));

        response = aqyRepayPlanConvert.exceptionConvert(new BizException());
        System.out.println(JSON.toJSONString(response));

    }
}