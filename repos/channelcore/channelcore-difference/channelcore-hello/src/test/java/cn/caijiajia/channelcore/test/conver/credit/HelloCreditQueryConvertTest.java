//package cn.caijiajia.channelcore.test.conver.credit;
//
//import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
//import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
//import cn.caijiajia.channelcore.difference.hello.conver.credit.HelloQueryCreditConvert;
//import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloOutDTO;
//import cn.caijiajia.channelcore.difference.hello.enums.RespHelloSysCode;
//import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
//import cn.caijiajia.channelcore.exception.BizException;
//import cn.caijiajia.channelcore.exception.ServiceException;
//import cn.caijiajia.channelcore.exception.TerminationException;
//import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
//import cn.caijiajia.channelcore.service.config.ConfigsUtil;
//import cn.caijiajia.channelcore.test.PowerMockBaseTest;
//import com.alibaba.fastjson.JSONObject;
//import org.junit.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//
//import static org.mockito.Matchers.any;
//import static org.powermock.api.mockito.PowerMockito.when;
//
//public class HelloCreditQueryConvertTest extends PowerMockBaseTest {
//
//    @InjectMocks
//    private HelloQueryCreditConvert helloCreditQueryConvert;
//
//    @Mock
//    private UserApplyWrapMapper userApplyWrapMapper;
//    @Mock
//    private ConfigsUtil configsUtil;
//
//
//    @Test
//    public void test() throws Exception {
//        HttpReqContextLocal.creation();
//        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject());
//        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
//        helloCreditQueryConvert.convertorToRequest(JSONObject.parseObject("{\"openId\": \"PP071397102047018516480730\",\"creditApplyId\": \"PP071397102047018516480730\"}"));
//
//        QueryCreditResponse response=new QueryCreditResponse();
//        response.setResult("F");
//        helloCreditQueryConvert.convertToDto(response);
//
//        //公共异常处理
//        helloCreditQueryConvert.exceptionConvert(new ServiceException());
//        helloCreditQueryConvert.exceptionConvert(new BizException());
//        helloCreditQueryConvert.exceptionConvert(new TerminationException(HelloOutDTO.builder()
//                .code(RespHelloSysCode.ERROR_1.getCode())
//                .msg("error")
//                .build()));
//
//    }
//
//
//}
