package cn.caijiajia.channelcore.difference.bairong.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongSigningCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private BaiRongSigningCardConvert bairongSigningCardConvert;
    @Mock
    private IVcodeService vcodeService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        when(vcodeService, "getLastSeqNo", any(), any()).thenReturn(new Vcode());
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        bairongSigningCardConvert.convertorToRequest(JSONObject.parseObject("{\"applyId\":2011665470,\"phone\":\"1388552255555\",\"captcha\":\"554787\",\"bankCardNum\":\"6217552211445566\",\"name\":\"罗全福\",\"cid\":\"520222218\"} "));

        bairongSigningCardConvert.convertToDto(new DefaultResponseBody());

        //公共异常处理
        bairongSigningCardConvert.exceptionConvert(new ServiceException());
        bairongSigningCardConvert.exceptionConvert(new BizException());
        bairongSigningCardConvert.exceptionConvert(new TerminationException(BairongOutDTO.builder()
                .code(RespBairongSysCode.ERROR_API.getCode())
                .msg("error")
                .build()));

    }


}
