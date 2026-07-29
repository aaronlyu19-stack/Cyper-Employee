package cn.caijiajia.channelcore.difference.aqy.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.lend.AqyLendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.compress.utils.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @author wuxiaoxing
 * @date 2023/2/9 15:44
 */
@RunWith(PowerMockRunner.class)
public class AqyLendTrialConvertTest {
    @InjectMocks
    private AqyLendTrialConvert convertor;

    @Mock
    private UserInfoLocalService userInfoLocalService;

    @Mock
    private ICreditQueryService creditQueryService;

    @Test
    public void test() {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());

        Mockito.when(userInfoLocalService.getUserByCuidAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(JSON.parseObject("{\"channel\":\"AQY\",\"createdAt\":1676445585000,\"cuid\":\"2211327134266081285555112144\",\"id\":4699,\"md5\":\"0ba11474e42deefd98a8501707831a5a\",\"mobile\":\"15879595017\",\"name\":\"廉佳毅\",\"uid\":\"a09f9d99-9e3e-4aaf-bbad-2397fe6da76a\",\"updatedAt\":1676445585000}", UserInfo.class));

        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(JSON.parseObject("{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"4d703bb8-ad01-11ed-bfe0-0c42a1a34398\",\"approvalTime\":1676445673000,\"expiryTime\":4832119202000,\"lawId\":\"9bfbfdcb-4a39-44c5-ba65-e5e1db47f7ec\",\"limit\":10000000,\"loanDayRate\":[4.0E-4,3.0E-4,4.0E-4],\"loanRate\":[0.2199,0.2399,0.2699],\"loanTerm\":[3,6,12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"userApplyPrimaryId\":39310,\"userId\":\"2211327134266081285555112144\"}", QueryCreditResponse.class));

        LendTrialRequest lendTrialRequest = (LendTrialRequest) convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "    \"userId\": \"2211327134266081285555112144\",\n" +
                "    \"requestNo\": \"123456789555666\",\n" +
                "    \"productId\": \"2333232\",\n" +
                "    \"amount\": 100000,\n" +
                "    \"stage\": 3,\n" +
                "    \"termUnit\": 2\n" +
                "}"));
        System.out.println(JSON.toJSONString(lendTrialRequest));

        LendTrialResponse lendTrialResponse = JSON.parseObject("{\"actualAmount\":100000,\"assetBank\":\"HTBANK\",\"bank\":\"HTBANK\",\"bankAreas\":[\"福建省/厦门市\",\"福建省/福州市\",\"福建市/泉州市\",\"福建其他城市\",\"以上都不是\"],\"rateDesc\":\"您的核批月利率为1.21%，每月等额本息还款。\",\"remark\":\"本金1000.0元，利息36.27元\",\"repayAmount\":103627,\"repayPlans\":[{\"amount\":34501,\"dueTime\":1678809600000,\"fee\":1772,\"periodNo\":1,\"principal\":32729,\"warrantyFee\":0},{\"amount\":34562,\"dueTime\":1681488000000,\"fee\":1233,\"periodNo\":2,\"principal\":33329,\"warrantyFee\":0},{\"amount\":34564,\"dueTime\":1684080000000,\"fee\":622,\"periodNo\":3,\"principal\":33942,\"warrantyFee\":0}],\"requestNo\":\"123456789555666\",\"result\":\"S\",\"userId\":\"2211327134266081285555112144\"}", LendTrialResponse.class);

        HttpReqContextLocal.get().getArguments().put("serviceData", JSON.parseObject("{\"actualAnnualFeeRate\":0.2199,\"assetBank\":\"HTBANK\",\"customerIRR\":21.99000,\"fee\":3627,\"feeRate\":0.0121,\"feeType\":\"MonthRate\",\"planResps\":[{\"amount\":34501,\"fee\":1772,\"period\":1,\"principal\":32729,\"repaymentDate\":1678809600000,\"warrantyFee\":0},{\"amount\":34562,\"fee\":1233,\"period\":2,\"principal\":33329,\"repaymentDate\":1681488000000,\"warrantyFee\":0},{\"amount\":34564,\"fee\":622,\"period\":3,\"principal\":33942,\"repaymentDate\":1684080000000,\"warrantyFee\":0}],\"realAnnualFeeRate\":0.2163,\"totalLendAmount\":100000,\"totalRepayAmount\":103627}", LendTrialResp.class));

        Response response = convertor.convertToDto(lendTrialResponse);
        System.out.println(JSON.toJSONString(response));

        //公共异常处理
        response = convertor.exceptionConvert(new ServiceException());
        System.out.println(JSON.toJSONString(response));

        response = convertor.exceptionConvert(new BizException());
        System.out.println(JSON.toJSONString(response));

    }
}