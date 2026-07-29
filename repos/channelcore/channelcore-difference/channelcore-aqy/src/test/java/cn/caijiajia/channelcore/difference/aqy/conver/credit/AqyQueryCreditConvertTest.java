package cn.caijiajia.channelcore.difference.aqy.conver.credit;
import cn.caijiajia.channelcore.service.bo.account.FeeRateOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import com.google.common.collect.Lists;
import java.util.Date;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.aqy.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @description: 查询授信审核结果-参数转换
 */
public class AqyQueryCreditConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private AqyQueryCreditConvert queryCreditConvert;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    ;

    @SneakyThrows
    @Test
    public void test() {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());

        String str = "{\n" +
                "  \"serialVersionUID\": 20,\n" +
                "  \"userId\": \"fake_data\",\n" +
                "  \"applyNo\": \"fake_data\"\n" +
                "}";
        Request request = queryCreditConvert.convertorToRequest(JSONObject.parseObject(str));

        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setUserId("");
        queryCreditResponse.setApplyNo("");
        queryCreditResponse.setLawId("");
        queryCreditResponse.setMaxAmount(0);
        queryCreditResponse.setLimit(0);
        queryCreditResponse.setMinAmount(0);
        queryCreditResponse.setRangeAmount(0);
        queryCreditResponse.setLoanUnit(0);
        queryCreditResponse.setLoanTerm(Lists.newArrayList(1));
        queryCreditResponse.setLoanRate(Lists.newArrayList());
        queryCreditResponse.setLoanDayRate(Lists.newArrayList());
        queryCreditResponse.setApprovalTime(0L);
        queryCreditResponse.setUserApplyPrimaryId(0L);
        queryCreditResponse.setAccountStatus("");
        queryCreditResponse.setExpiryTime(new Date());
        queryCreditResponse.setResult("S");
        queryCreditResponse.setReasonCode("");
        queryCreditResponse.setReasonMsg("");


        UserApiAccountOutBo userApiAccountOutBo = new UserApiAccountOutBo();
        userApiAccountOutBo.setUid("");
        userApiAccountOutBo.setAclLimit(0);
        userApiAccountOutBo.setAclAvailableLimit(0);
        userApiAccountOutBo.setBusinessType("");
        userApiAccountOutBo.setAccoExpireDate(new Date());
        userApiAccountOutBo.setAccoCreatedDate(new Date());
        userApiAccountOutBo.setAccounts(Lists.newArrayList());
        userApiAccountOutBo.setCustomerNo("");
        userApiAccountOutBo.setLightLimit(0);
        userApiAccountOutBo.setAssetLimit(0);
        userApiAccountOutBo.setAclFeeRates(Lists.newArrayList( new FeeRateOutBo(1,2f,3f,4f)));
        userApiAccountOutBo.setAccountStatus("");
        userApiAccountOutBo.setLastNodeBusinessType("");
        userApiAccountOutBo.setMobile("");
        userApiAccountOutBo.setIdentificationNo("");
        userApiAccountOutBo.setName("");
        userApiAccountOutBo.setUsedLimit(0);

        HttpReqContextLocal.getArgs().put("userApiAccountOutBo", userApiAccountOutBo);
        queryCreditConvert.convertToDto(queryCreditResponse);
        queryCreditConvert.exceptionConvert(new Exception("test"));

    }
}
