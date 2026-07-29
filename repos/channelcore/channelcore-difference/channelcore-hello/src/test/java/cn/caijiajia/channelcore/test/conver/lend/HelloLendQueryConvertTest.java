package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.hello.conver.lend.HelloLendQueryConvert;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloOutDTO;
import cn.caijiajia.channelcore.difference.hello.enums.RespHelloSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class HelloLendQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private HelloLendQueryConvert helloLendQueryConvert;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ILendBasicService lendBasicService;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(new LendOrder() {
        });
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        helloLendQueryConvert.convertorToRequest(JSONObject.parseObject("{\"loanApplyId\":\"PP01SUB1460052683807330304226\",\"openId\":\"PP011417423742861119488360\"} "));
        HttpReqContextLocal.getArgs().put("serviceDataOrder",new LendOrder());
        LendQueryResponse lendQueryResponse=new LendQueryResponse();
        lendQueryResponse.setResult("P");
        helloLendQueryConvert.convertToDto(lendQueryResponse);

        //公共异常处理
        ServiceException serviceException=new ServiceException();
        serviceException.setErrorCode("aaa");
        helloLendQueryConvert.exceptionConvert(serviceException);
        helloLendQueryConvert.exceptionConvert(new BizException());
        helloLendQueryConvert.exceptionConvert(new TerminationException(HelloOutDTO.builder()
                .code(RespHelloSysCode.ERROR_1.getCode())
                .msg("error")
                .build()));

    }


}
