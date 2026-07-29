package cn.caijiajia.channelcore.test.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.hello.conver.card.HelloBindCardConvert;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloInDTO;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloOutDTO;
import cn.caijiajia.channelcore.difference.hello.enums.RespHelloSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class HelloBindCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private HelloBindCardConvert helloBindCardConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private IVcodeService vcodeService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(HelloInDTO.builder().build());
        when(vcodeService, "getLastSeqNo", any(), any()).thenReturn(null);
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        UserInfo userInfo=new UserInfo();
        userInfo.setName("zhangsan");
        when(userInfoWrapMapper, "queryByUidAndChannel", any(), any()).thenReturn(userInfo);
        UserApplyLog userApplyLog=new UserApplyLog();
        userApplyLog.setApplyInfo("{}");
        when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(),any()).thenReturn(userApplyLog);
        when(lendTrailLogWrapMapper, "getLendTrailLogByCuidAndChannelLatest", any(), any()).thenReturn(new LendTrailLog());
        helloBindCardConvert.convertorToRequest(JSONObject.parseObject("{\"openId\":0,\"cardApplyId\":\"6217***70\",\"custName\":1,\"extra_info\":[\"\"],\"idno\":\"3208***11\",\"open_bank\":\"CCB\",\"bankCardNo\":\"PP051503599173411278848795\",\"mobileNo\":\"1811***42\",\"user_name\":\"俞凯\"} "));
        helloBindCardConvert.convertToDto(JSONObject.parseObject(
                "{\"bizContent\":\"{\\\"data\\\":{\\\"isBankSendDynamic\\\":true},\\\"errorMsg\\\":\\\"成功\\\",\\\"resultCode\\\":\\\"000000\\\"}\",\"encryptType\":\"AES\",\"errorMsg\":\"提交成功\",\"respCode\":\"0000\",\"respDateTime\":\"20220322 143143\"}"
                , BindCardResponse.class));

        //公共异常处理
        helloBindCardConvert.exceptionConvert(new ServiceException());
        helloBindCardConvert.exceptionConvert(new BizException());
        helloBindCardConvert.exceptionConvert(new TerminationException(HelloOutDTO.builder()
                .code(RespHelloSysCode.ERROR_1.getCode())
                .msg("error")
                .build()));

    }


}
