package cn.caijiajia.channelcore.test.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.liantong.conver.contract.LiantongSignDownloadConvert;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignDownloadResponse;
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

public class LiantongSignDownloadConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private LiantongSignDownloadConvert liantongSignDownloadConvert;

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
        when(userApplyWrapMapper, "getUserApplyPassByCuid", any(), any()).thenReturn(new UserApply());
        liantongSignDownloadConvert.convertorToRequest(JSONObject.parseObject("{\"loanNo\":\"39764211213189743231\",\"contractNo\":\"API-HBZXJGRXXSYSQS\",\"creditNo\":\"2021121070579086\"}  "));

        liantongSignDownloadConvert.convertToDto(SignDownloadResponse.builder().build());

        //公共异常处理
        liantongSignDownloadConvert.exceptionConvert(new ServiceException());
        liantongSignDownloadConvert.exceptionConvert(new BizException());
        liantongSignDownloadConvert.exceptionConvert(new TerminationException(LiantongOutDTO.builder()
                .code(RespLiantongSysCode.FAIL.getCode())
                .msg("error")
                .build()));

    }


}
