package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.liantong.conver.lend.LiantongLendQueryConvert;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class LiantongLendQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private LiantongLendQueryConvert liantongLendQueryConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ILendBasicService lendBasicService;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(new LendOrder() {
        });
        liantongLendQueryConvert.convertorToRequest(JSONObject.parseObject("{\"loanNo\":\"26737220512183615268\"} "));
        HttpReqContextLocal.getArgs().put("serviceDataOrder",new LendOrder());
        LendQueryResponse lendQueryResponse=new LendQueryResponse();
        lendQueryResponse.setResult("P");
        liantongLendQueryConvert.convertToDto(lendQueryResponse);

        //公共异常处理
        ServiceException serviceException=new ServiceException();
        serviceException.setErrorCode("aaa");
        liantongLendQueryConvert.exceptionConvert(serviceException);
        liantongLendQueryConvert.exceptionConvert(new BizException());
        liantongLendQueryConvert.exceptionConvert(new TerminationException(LiantongOutDTO.builder()
                .code(RespLiantongSysCode.FAIL.getCode())
                .msg("error")
                .build()));

    }


}
