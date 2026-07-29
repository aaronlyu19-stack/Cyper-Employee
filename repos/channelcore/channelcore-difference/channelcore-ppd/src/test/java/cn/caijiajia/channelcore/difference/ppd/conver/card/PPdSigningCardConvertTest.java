package cn.caijiajia.channelcore.difference.ppd.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdInDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.difference.ppd.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class PPdSigningCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private PPdSigningCardConvert ppdSigningCardConvert;
    @Mock
    private IVcodeService vcodeService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(PPdInDTO.builder().build());
        when(vcodeService, "getLastSeqNo", any(), any()).thenReturn(new Vcode());
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        ppdSigningCardConvert.convertorToRequest(JSONObject.parseObject("{\"bankCardType\":0,\"bank_card\":\"6228***71\",\"id_number\":\"4401***26\",\"open_bank\":\"ABC\",\"order_no\":\"PP041427451184580464640568\",\"user_mobile\":\"1361***47\",\"user_name\":\"陈爱婷\",\"verify_code\":\"574557\"} "));

        ppdSigningCardConvert.convertToDto(new DefaultResponseBody());

        //公共异常处理
        ppdSigningCardConvert.exceptionConvert(new ServiceException());
        ppdSigningCardConvert.exceptionConvert(new BizException());
        ppdSigningCardConvert.exceptionConvert(new TerminationException(PPdOutDTO.builder()
                .code(RespPPdSysCode.ERROR_400.getCode())
                .msg("error")
                .build()));

    }


}
