package cn.caijiajia.channelcore.test.conver.productinfo;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.vivo.conver.productinfo.VivoQueryProductInfoConvert;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class VivoQueryProductInfoConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private VivoQueryProductInfoConvert vivoQueryProductInfoConvert;

    @Mock
    private ICreditQueryService creditQueryService;



    @Test
    public void convertorToRequestTest01() throws Exception {
        HttpReqContextLocal.creation();
        vivoQueryProductInfoConvert.convertorToRequest(JSONObject.parseObject("{\"openId\":\"1001007919219753323591688\",\"transRefNoList\":[\"LT6336183551262720\"],\"creditRefNo\":\"2\"}"));
    }

    @Test
    public void convertToDtoTest() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("userApply",new UserApply());
        LendCheckResponse lendCheckResponse=new LendCheckResponse();
        lendCheckResponse.setCanLoan(true);
        lendCheckResponse.setPeriods(Lists.newArrayList(3,6,12));
        QueryCreditResponse queryCreditResponse=new QueryCreditResponse();
        queryCreditResponse.setLoanRate(Lists.newArrayList(35.99f,35.99f,35.99f));
        when(creditQueryService, "creditQuery", any(),any()).thenReturn(queryCreditResponse);

        vivoQueryProductInfoConvert.convertToDto(lendCheckResponse);
    }

    @Test
    public void exceptionConvertTest01() {
        try {
            vivoQueryProductInfoConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest02() {
        try {
            vivoQueryProductInfoConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest03() {
        try {
            vivoQueryProductInfoConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest04() {
        try {
            vivoQueryProductInfoConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest05() {
        try {
            vivoQueryProductInfoConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest06() {
        try {
            vivoQueryProductInfoConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.REPEAT_REPAY));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest07() {
        try {
            vivoQueryProductInfoConvert.exceptionConvert(new BizException());
        } catch (Exception e) {
        }
    }

}
