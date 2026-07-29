package cn.caijiajia.channelcore.test.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.hello.conver.card.HelloSigningCardConvert;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloInDTO;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloOutDTO;
import cn.caijiajia.channelcore.difference.hello.enums.RespHelloSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class HelloSigningCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private HelloSigningCardConvert helloSigningCardConvert;
    @Mock
    private IVcodeService vcodeService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private BindCardLocalService bindCardLocalService;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(HelloInDTO.builder().build());
        when(vcodeService, "getLastSeqNo", any(), any()).thenReturn(new Vcode());
        when(bindCardLocalService, "getCardBySerial",any(), any(), any()).thenReturn(new BindCard());
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        helloSigningCardConvert.convertorToRequest(JSONObject.parseObject("{\"openId\":0,\"memFlowNo\":\"6217***70\",\"cardApplyId\":1,\"extra_info\":[\"\"],\"idno\":\"3208***11\",\"open_bank\":\"CCB\",\"bankCardNo\":\"PP051503599173411278848795\",\"smsCode\":\"1811***42\",\"user_name\":\"俞凯\"} "));

        //公共异常处理
        helloSigningCardConvert.exceptionConvert(new ServiceException());
        helloSigningCardConvert.exceptionConvert(new BizException());
        helloSigningCardConvert.exceptionConvert(new TerminationException(HelloOutDTO.builder()
                .code(RespHelloSysCode.ERROR_1.getCode())
                .msg("error")
                .build()));

    }


}
