package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.channelcore.difference.yzf.conver.lend.YzfLendCheckConvert;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class YzfLendCheckConvertTest  extends PowerMockBaseTest {
    @InjectMocks
    private YzfLendCheckConvert yzfLendCheckConvert;

    @Mock
    private IUserService userServiceImpl;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        yzfLendCheckConvert.convertorToRequest(JSONObject.parseObject("{\"userId\":\"22051116302234888779\"}"));

        yzfLendCheckConvert.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        yzfLendCheckConvert.exceptionConvert(new ServiceException());
        yzfLendCheckConvert.exceptionConvert(new BizException());

    }


}
