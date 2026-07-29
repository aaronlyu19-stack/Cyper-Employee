package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.yzf.conver.lend.YzfLendQueryConvert;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class YzfLendQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private YzfLendQueryConvert yzfLendQueryConvert;

    @Mock
    private ILendBasicService lendBasicServiceImpl;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        LendOrderExt lendOrderExt=new LendOrderExt();
        when(lendBasicServiceImpl, "queryExtBySerialAndChannel", any(),any()).thenReturn(lendOrderExt);

        yzfLendQueryConvert.convertorToRequest(JSONObject.parseObject("{\"userId\":\"22051116302234888779\",\"thirdOrderNo\":\"22051116302234888779\"}"));

        yzfLendQueryConvert.convertToDto(LendQueryResponse.builder().build());

        //公共异常处理
        yzfLendQueryConvert.exceptionConvert(new ServiceException());
        yzfLendQueryConvert.exceptionConvert(new BizException());

    }


}
