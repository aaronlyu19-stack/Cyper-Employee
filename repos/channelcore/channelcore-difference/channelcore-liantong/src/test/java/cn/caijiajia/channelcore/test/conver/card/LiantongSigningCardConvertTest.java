package cn.caijiajia.channelcore.test.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.liantong.conver.card.LiantongSigningCardConvert;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongInDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class LiantongSigningCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private LiantongSigningCardConvert liantongSigningCardConvert;
    @Mock
    private IVcodeService vcodeService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(LiantongInDTO.builder().build());
        when(vcodeService, "getLastSeqNo", any(), any()).thenReturn(new Vcode());
        when(userApplyWrapMapper, "getUserApplyPassByCuid", any(), any()).thenReturn(new UserApply());
        liantongSigningCardConvert.convertorToRequest(JSONObject.parseObject("{\"bankCode\":\"PSBC\",\"verifyCode\":\"067501\",\"bankCard\":\"6217***56\",\"bankMobile\":\"1763***78\",\"verifyBizNo\":\"20220512000000201177\",\"bankName\":\"邮储银行\"}  "));

        liantongSigningCardConvert.convertToDto(new DefaultResponseBody());

        //公共异常处理
        liantongSigningCardConvert.exceptionConvert(new ServiceException());
        liantongSigningCardConvert.exceptionConvert(new BizException());
        liantongSigningCardConvert.exceptionConvert(new TerminationException(LiantongOutDTO.builder()
                .code(RespLiantongSysCode.FAIL.getCode())
                .msg("error")
                .build()));

    }


}
