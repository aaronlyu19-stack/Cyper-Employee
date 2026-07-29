package cn.caijiajia.channelcore.test.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.yzf.conver.credit.YzfQueryCreditConvert;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class YzfCreditQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private YzfQueryCreditConvert yzfQueryCreditConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject());
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        yzfQueryCreditConvert.convertorToRequest(JSONObject.parseObject("{\"applyNo\":\"5965034391506944\",\"userId\":\"1001005715202473545512961\"} "));

        yzfQueryCreditConvert.convertToDto(new QueryCreditResponse());

        //公共异常处理
        yzfQueryCreditConvert.exceptionConvert(new ServiceException());
        yzfQueryCreditConvert.exceptionConvert(new BizException());

    }


}
