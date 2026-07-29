package cn.caijiajia.channelcore.difference.ppd.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdInDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.difference.ppd.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class PPdBindCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private PPdBindCardConvert ppdBindCardConvert;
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
        HttpReqContextLocal.get().refreshRequest(PPdInDTO.builder().build());
        when(vcodeService, "getLastSeqNo", any(), any()).thenReturn(null);
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        UserInfo userInfo=new UserInfo();
        userInfo.setName("zhangsan");
        when(userInfoWrapMapper, "queryByUidAndChannel", any(), any()).thenReturn(userInfo);
        UserApplyLog userApplyLog=new UserApplyLog();
        userApplyLog.setApplyInfo("{}");
        when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(),any()).thenReturn(userApplyLog);
        when(lendTrailLogWrapMapper, "getLendTrailLogByCuidAndChannelLatest", any(), any()).thenReturn(new LendTrailLog());
        ppdBindCardConvert.convertorToRequest(JSONObject.parseObject("{\"bankCardType\":0,\"bank_card\":\"6217***70\",\"bind_card_src\":1,\"extra_info\":[\"\"],\"id_number\":\"3208***11\",\"open_bank\":\"CCB\",\"order_no\":\"PP051503599173411278848795\",\"user_mobile\":\"1811***42\",\"user_name\":\"俞凯\"} "));
        ppdBindCardConvert.convertToDto(JSONObject.parseObject(
                "{\"bizContent\":\"{\\\"data\\\":{\\\"isBankSendDynamic\\\":true},\\\"errorMsg\\\":\\\"成功\\\",\\\"resultCode\\\":\\\"000000\\\"}\",\"encryptType\":\"AES\",\"errorMsg\":\"提交成功\",\"respCode\":\"0000\",\"respDateTime\":\"20220322 143143\"}"
                , BindCardResponse.class));

        //公共异常处理
        ppdBindCardConvert.exceptionConvert(new ServiceException());
        ppdBindCardConvert.exceptionConvert(new BizException());
        ppdBindCardConvert.exceptionConvert(new TerminationException(PPdOutDTO.builder()
                .code(RespPPdSysCode.ERROR_400.getCode())
                .msg("error")
                .build()));

    }


}
