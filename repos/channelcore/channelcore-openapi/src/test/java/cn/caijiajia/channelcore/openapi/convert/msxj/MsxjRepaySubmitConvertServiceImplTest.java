package cn.caijiajia.channelcore.openapi.convert.msxj;

import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/9/18 10:00
 */
public class MsxjRepaySubmitConvertServiceImplTest {

    @InjectMocks
    private MsxjRepaySubmitConvertServiceImpl msxjRepaySubmitConvertService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void exceptionConvertV2() {
        JSONObject req = new JSONObject();
        req.put("requestId","1111");
        ConfigRespVo.ConfigExceptionResp configExceptionResp = new ConfigRespVo.ConfigExceptionResp();
        configExceptionResp.setCode(ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getCode());
        configExceptionResp.setMessage(ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getMsg());
        ConfigRespVo configRespVo = ConfigRespVo.builder()
                .req(req)
                .exceptionResp(configExceptionResp)
                .build();
        RepaySubmitRequest repaySubmitRequest = new RepaySubmitRequest();

        msxjRepaySubmitConvertService.exceptionConvertV2(configRespVo,repaySubmitRequest);

    }
}