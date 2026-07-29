package cn.caijiajia.channelcore.test.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.liantong.conver.card.LiantongBindCardConvert;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongInDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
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

public class LiantongBindCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private LiantongBindCardConvert liantongBindCardConvert;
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
        HttpReqContextLocal.get().refreshRequest(LiantongInDTO.builder().build());
        when(vcodeService, "getLastSeqNo", any(), any()).thenReturn(null);
        when(userApplyWrapMapper, "getUserApplyPassByCuid", any(), any()).thenReturn(new UserApply());
        UserInfo userInfo=new UserInfo();
        userInfo.setName("zhangsan");
        when(userInfoWrapMapper, "queryByUidAndChannel", any(), any()).thenReturn(userInfo);
        UserApplyLog userApplyLog=new UserApplyLog();
        userApplyLog.setApplyInfo("{}");
        when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(),any()).thenReturn(userApplyLog);
        when(lendTrailLogWrapMapper, "getLendTrailLogByCuidAndChannelLatest", any(), any()).thenReturn(new LendTrailLog());
        liantongBindCardConvert.convertorToRequest(JSONObject.parseObject("{\"bankCode\":\"PSBC\",\"bankCard\":\"6217***56\",\"bankMobile\":\"1763***78\",\"bankName\":\"邮储银行\",\"type\":\"2\"} "));
        liantongBindCardConvert.convertToDto(JSONObject.parseObject(
                "{\"bizContent\":\"{\\\"data\\\":{\\\"isBankSendDynamic\\\":true},\\\"errorMsg\\\":\\\"成功\\\",\\\"resultCode\\\":\\\"000000\\\"}\",\"encryptType\":\"AES\",\"errorMsg\":\"提交成功\",\"respCode\":\"0000\",\"respDateTime\":\"20220322 143143\"}"
                , BindCardResponse.class));

        //公共异常处理
        liantongBindCardConvert.exceptionConvert(new ServiceException());
        liantongBindCardConvert.exceptionConvert(new BizException());
        liantongBindCardConvert.exceptionConvert(new TerminationException(LiantongOutDTO.builder()
                .code(RespLiantongSysCode.FAIL.getCode())
                .msg("error")
                .build()));

    }


}
