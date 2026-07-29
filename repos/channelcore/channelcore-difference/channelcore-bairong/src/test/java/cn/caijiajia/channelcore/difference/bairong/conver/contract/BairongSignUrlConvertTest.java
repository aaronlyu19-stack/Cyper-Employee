package cn.caijiajia.channelcore.difference.bairong.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignUrlResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongSignUrlConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private BaiRongSignUrlConvert bairongSignUrlConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("serviceData","1");
        LendOrder lendOrder=new LendOrder();
        lendOrder.setUid("aaa");
        when(lendOrderWrapMapper, "queryBySerialAndChannel", any(), any()).thenReturn( lendOrder);
        bairongSignUrlConvert.convertorToRequest(JSONObject.parseObject("{\"optType\":1} "));

        bairongSignUrlConvert.convertToDto(SignUrlResponse.builder().build());

        //公共异常处理
        bairongSignUrlConvert.exceptionConvert(new ServiceException());
        bairongSignUrlConvert.exceptionConvert(new BizException());
        bairongSignUrlConvert.exceptionConvert(new TerminationException(BairongOutDTO.builder()
                .code(RespBairongSysCode.ERROR_API.getCode())
                .msg("error")
                .build()));

    }


}
