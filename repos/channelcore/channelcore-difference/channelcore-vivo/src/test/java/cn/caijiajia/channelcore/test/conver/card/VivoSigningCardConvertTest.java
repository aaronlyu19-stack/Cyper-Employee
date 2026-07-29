package cn.caijiajia.channelcore.test.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.vivo.conver.card.VivoSigningCardConvert;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoOutDTO;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class VivoSigningCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private VivoSigningCardConvert vivoSigningCardConvert;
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
        when(userApplyWrapMapper, "getUserApplyPassByCuidNoStatus", any(), any()).thenReturn(new UserApply());
        vivoSigningCardConvert.convertorToRequest(JSONObject.parseObject("{\"dynamicCode\":\"366057\",\"orgName\":\"中国建设银行\",\"bankCardNo\":\"6236***68\",\"openId\":\"1001006866959100628971526\",\"orgCode\":\"105\",\"bankMobile\":\"1563***57\",\"userName\":\"王颜举\",\"idNo\":\"4104***37\",\"bindCardTime\":\"20220322 170534\"} "));

        vivoSigningCardConvert.convertToDto(new DefaultResponseBody());

        //公共异常处理
        vivoSigningCardConvert.exceptionConvert(new ServiceException());
        vivoSigningCardConvert.exceptionConvert(new BizException());
        vivoSigningCardConvert.exceptionConvert(new TerminationException(VivoOutDTO.builder()
                .respCode(RespVivoSysCode.ERROR_400.getCode())
                .errorMsg("error").respDateTime(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .encryptType("AES")
                .build()));

    }


}
