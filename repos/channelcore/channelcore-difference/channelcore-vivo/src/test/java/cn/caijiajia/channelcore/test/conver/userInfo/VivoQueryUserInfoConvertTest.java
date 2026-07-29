package cn.caijiajia.channelcore.test.conver.userInfo;

import cn.caijiajia.channelcore.difference.vivo.conver.userinfo.VivoQueryUserInfoConvert;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class VivoQueryUserInfoConvertTest  extends PowerMockBaseTest {

    @InjectMocks
    private VivoQueryUserInfoConvert vivoQueryUserInfoConvert;

    @Mock
    private ILendBasicService lendBasicService;



    @Test
    public void convertorToRequestTest01() throws Exception {
        HttpReqContextLocal.creation();
        vivoQueryUserInfoConvert.convertorToRequest(JSONObject.parseObject("{\"openId\":\"1001007919219753323591688\",\"transRefNoList\":[\"LT6336183551262720\"],\"creditRefNo\":\"2\"}"));
    }

    @Test
    public void convertToDtoTest() throws Exception {
        HttpReqContextLocal.creation();

        QueryUserInfoResponse queryUserInfoResponse=new QueryUserInfoResponse();
        QueryCreditResponse creditResponse=new QueryCreditResponse();
        queryUserInfoResponse.setCreditResponse(creditResponse);
        creditResponse.setApprovalTime(DateUtil.getTimeNowMilli());
        vivoQueryUserInfoConvert.convertToDto(queryUserInfoResponse);
    }

    @Test
    public void exceptionConvertTest01() {
        try {
            vivoQueryUserInfoConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest02() {
        try {
            vivoQueryUserInfoConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest03() {
        try {
            vivoQueryUserInfoConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest04() {
        try {
            vivoQueryUserInfoConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest05() {
        try {
            vivoQueryUserInfoConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest06() {
        try {
            vivoQueryUserInfoConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.REPEAT_REPAY));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest07() {
        try {
            vivoQueryUserInfoConvert.exceptionConvert(new BizException());
        } catch (Exception e) {
        }
    }

}
