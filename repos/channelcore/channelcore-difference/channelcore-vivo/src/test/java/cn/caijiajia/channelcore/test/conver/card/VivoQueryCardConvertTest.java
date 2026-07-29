package cn.caijiajia.channelcore.test.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.difference.vivo.conver.card.VivoQueryCardConvert;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoOutDTO;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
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

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class VivoQueryCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private VivoQueryCardConvert vivoQueryCardConvert;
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
        when(lendTrailLogWrapMapper, "getLendTrailLogByCuidAndChannelLatest", any(), any()).thenReturn(new LendTrailLog());
        vivoQueryCardConvert.convertorToRequest(JSONObject.parseObject("{\"openId\":\"1001008620459243845457927\",\"cardNo\":\"6216***28\"} "));
        List<QueryCardResponse.CardResponse> cards = new ArrayList<>();
        QueryCardResponse.CardResponse c = new QueryCardResponse.CardResponse();
        c.setBankNo("ICBC");
        c.setBankName("工商银行");
        c.setCardType("CREDIT");
        c.setIsDefaultCard(1);
        c.setSignStatus(1);
        c.setCardNo("6225885421252263");
        c.setMobile("13322255222");
        c.setCardId("XXXXXXX");
        c.setUserName("张三");
        c.setAssetBank("HTBANK");
        cards.add(c);
        QueryCardResponse cardsResponse = new QueryCardResponse();
        cardsResponse.setUserId("123");
        cardsResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        cardsResponse.setBankCardList(cards);
        vivoQueryCardConvert.convertToDto(cardsResponse);

        //公共异常处理
        vivoQueryCardConvert.exceptionConvert(new ServiceException());
        vivoQueryCardConvert.exceptionConvert(new BizException());
        vivoQueryCardConvert.exceptionConvert(new TerminationException(VivoOutDTO.builder()
                .respCode(RespVivoSysCode.ERROR_400.getCode())
                .errorMsg("error").respDateTime(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .encryptType("AES")
                .build()));

    }


}
