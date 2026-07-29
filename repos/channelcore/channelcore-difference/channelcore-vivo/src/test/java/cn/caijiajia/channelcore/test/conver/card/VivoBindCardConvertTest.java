package cn.caijiajia.channelcore.test.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.vivo.conver.card.VivoBindCardConvert;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoOutDTO;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class VivoBindCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private VivoBindCardConvert vivoBindCardConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private IVcodeService vcodeService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        when(vcodeService, "getLastSeqNo", any(), any()).thenReturn(null);
        when(userApplyWrapMapper, "getUserApplyPassByCuidNoStatus", any(), any()).thenReturn(new UserApply());
        when(lendTrailLogWrapMapper, "getLendTrailLogByCuidAndChannelLatest", any(), any()).thenReturn(new LendTrailLog());
        vivoBindCardConvert.convertorToRequest(JSONObject.parseObject("{\"orgName\":\"中国邮政储蓄银行\",\"bankCardNo\":\"6221***68\",\"openId\":\"test9991321319002\",\"orgCode\":\"PSBC\",\"bankMobile\":\"1525***16\",\"userName\":\"孙云涛\",\"idNo\":\"3412***89X\"} "));
        vivoBindCardConvert.convertToDto(JSONObject.parseObject(
                "{\"bizContent\":\"{\\\"data\\\":{\\\"isBankSendDynamic\\\":true},\\\"errorMsg\\\":\\\"成功\\\",\\\"resultCode\\\":\\\"000000\\\"}\",\"encryptType\":\"AES\",\"errorMsg\":\"提交成功\",\"respCode\":\"0000\",\"respDateTime\":\"20220322 143143\"}"
                , BindCardResponse.class));

        //公共异常处理
        vivoBindCardConvert.exceptionConvert(new ServiceException());
        vivoBindCardConvert.exceptionConvert(new BizException());
        vivoBindCardConvert.exceptionConvert(new TerminationException(VivoOutDTO.builder()
                .respCode(RespVivoSysCode.ERROR_400.getCode())
                .errorMsg("error").respDateTime(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .encryptType("AES")
                .build()));

    }


}
