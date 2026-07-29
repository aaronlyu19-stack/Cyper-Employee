package cn.caijiajia.channelcore.test.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.hello.conver.contract.HelloContractUrlConvert;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloOutDTO;
import cn.caijiajia.channelcore.difference.hello.enums.RespHelloSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class HelloContractUrlConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private HelloContractUrlConvert helloContractUrlConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("serviceData",1);
        LendOrder lendOrder=new LendOrder();
        lendOrder.setUid("aaa");
        when(lendOrderWrapMapper, "queryBySerialAndChannel", any(), any()).thenReturn( lendOrder);
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        helloContractUrlConvert.convertorToRequest(JSONObject.parseObject("{\"openId\": \"PPgelitest00001130974\", \"bizType\": 4, \"applyId\": 4}  "));

        helloContractUrlConvert.convertToDto(ContractUrlResponse.builder().build());

        //公共异常处理
        helloContractUrlConvert.exceptionConvert(new ServiceException());
        helloContractUrlConvert.exceptionConvert(new BizException());
        helloContractUrlConvert.exceptionConvert(new TerminationException(HelloOutDTO.builder()
                .code(RespHelloSysCode.ERROR_1.getCode())
                .msg("error")
                .build()));

    }


}
