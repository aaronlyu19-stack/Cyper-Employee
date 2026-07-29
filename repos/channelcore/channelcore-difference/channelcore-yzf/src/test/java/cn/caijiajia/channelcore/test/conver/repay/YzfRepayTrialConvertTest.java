package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.difference.yzf.conver.repay.YzfRepaySubmitConvert;
import cn.caijiajia.channelcore.difference.yzf.conver.repay.YzfRepayTrialConvert;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;

public class YzfRepayTrialConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private YzfRepayTrialConvert yzfRepayTrialConvert;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();

        yzfRepayTrialConvert.convertorToRequest(JSONObject.parseObject("{\"orGenerateLogId\":\"dd223ef6-871f-4750-864a-6f14747d9554\",\"periodNos\":\"6\",\"thirdOrderNo\":\"2021110916123817298263815\",\"traceLogId\":\"dd223ef6-871f-4750-864a-6f14747d9554\",\"userId\":\"c1f0a02540291490e75ab888d90366e5\"}"));
        yzfRepayTrialConvert.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        yzfRepayTrialConvert.exceptionConvert(new ServiceException());
        yzfRepayTrialConvert.exceptionConvert(new BizException());

    }


    @Test
    public void test1() throws Exception {
        HttpReqContextLocal.creation();

        yzfRepayTrialConvert.convertToDto(new  RepayTrialResponse());

    }
}
