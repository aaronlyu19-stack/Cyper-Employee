package cn.caijiajia.channelcore.difference.ppd.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.difference.ppd.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class PPdContractUrlConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private PPdContractUrlConvert ppdContractUrlConvert;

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
        ppdContractUrlConvert.convertorToRequest(JSONObject.parseObject("{\"order_no\": \"PPgelitest00001130974\", \"contract_page\": 4}  "));

        ppdContractUrlConvert.convertToDto(ContractUrlResponse.builder().build());

        //公共异常处理
        ppdContractUrlConvert.exceptionConvert(new ServiceException());
        ppdContractUrlConvert.exceptionConvert(new BizException());
        ppdContractUrlConvert.exceptionConvert(new TerminationException(PPdOutDTO.builder()
                .code(RespPPdSysCode.ERROR_400.getCode())
                .msg("error")
                .build()));

    }


}
