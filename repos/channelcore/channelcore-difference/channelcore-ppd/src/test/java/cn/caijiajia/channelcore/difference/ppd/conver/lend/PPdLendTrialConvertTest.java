package cn.caijiajia.channelcore.difference.ppd.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/11 10:25
 */
public class PPdLendTrialConvertTest {

    @InjectMocks
    private PPdLendTrialConvert ppdLendTrialConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(PPdSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, PPdSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, PPdSystemConstant.RouteName_Code);

        UserApply userApply = new UserApply();
        userApply.setSerial(String.valueOf(123));
        userApply.setStatus(CreditStatusEnum.ACCEPTED.name());

        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApply);

        // Mock configsUtil
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("productId", "123");

        jsonObject.put("fundBankCodeMap",new JSONObject());

        Mockito.when(configsUtil.getChannelParam(Mockito.anyString()))
                .thenReturn(jsonObject);

    }

    @Test
    public void convertorToRequest() {
        // Mock data
        Object obj = new Gson().toJson(new PPdLendTrialRequest());
        String orderNo = "123456";
        String channelId = "channel1";

        // Mock userApply
        UserApply userApply = new UserApply();
        userApply.setCuid("user1");
        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(orderNo, channelId)).thenReturn(userApply);

        PPdLendTrialRequest ppdLendTrialRequest = new PPdLendTrialRequest();
        ppdLendTrialRequest.setOrderNo(orderNo);
        ppdLendTrialRequest.setAmount(1000);
        ppdLendTrialRequest.setLoanType(1);
        ppdLendTrialRequest.setPeroidNo(3);
        ppdLendTrialRequest.setTermUnit(1);
        ppdLendTrialRequest.setTerm(3);

        // Execute the function
        Request result = ppdLendTrialConvert.convertorToRequest(JSON.toJSONString(ppdLendTrialRequest));


    }

    @Test
    public void convertToDto() {
        LendTrialResponse lendTrialResponse = JSON.parseObject("{\"actualAmount\":100000,\"assetBank\":\"HTBANK\",\"bank\":\"HTBANK\",\"bankAreas\":[\"福建省/厦门市\",\"福建省/福州市\",\"福建市/泉州市\",\"福建其他城市\",\"以上都不是\"],\"rateDesc\":\"您的核批月利率为1.21%，每月等额本息还款。\",\"remark\":\"本金1000.0元，利息36.27元\",\"repayAmount\":103627,\"repayPlans\":[{\"amount\":34501,\"dueTime\":1678809600000,\"fee\":1772,\"periodNo\":1,\"principal\":32729,\"warrantyFee\":0},{\"amount\":34562,\"dueTime\":1681488000000,\"fee\":1233,\"periodNo\":2,\"principal\":33329,\"warrantyFee\":0},{\"amount\":34564,\"dueTime\":1684080000000,\"fee\":622,\"periodNo\":3,\"principal\":33942,\"warrantyFee\":0}],\"requestNo\":\"123456789555666\",\"result\":\"S\",\"userId\":\"2211327134266081285555112144\"}", LendTrialResponse.class);
        HttpReqContextLocal.get().getArguments().put("serviceData", JSON.parseObject("{\"actualAnnualFeeRate\":0.2199,\"assetBank\":\"HTBANK\",\"customerIRR\":21.99000,\"fee\":3627,\"feeRate\":0.0121,\"feeType\":\"MonthRate\",\"planResps\":[{\"amount\":34501,\"fee\":1772,\"period\":1,\"principal\":32729,\"repaymentDate\":1678809600000,\"warrantyFee\":0},{\"amount\":34562,\"fee\":1233,\"period\":2,\"principal\":33329,\"repaymentDate\":1681488000000,\"warrantyFee\":0},{\"amount\":34564,\"fee\":622,\"period\":3,\"principal\":33942,\"repaymentDate\":1684080000000,\"warrantyFee\":0}],\"realAnnualFeeRate\":0.2163,\"totalLendAmount\":100000,\"totalRepayAmount\":103627}", LendTrialResp.class));

        // 调用被测试方法
        Response result = ppdLendTrialConvert.convertToDto(lendTrialResponse);
    }
}