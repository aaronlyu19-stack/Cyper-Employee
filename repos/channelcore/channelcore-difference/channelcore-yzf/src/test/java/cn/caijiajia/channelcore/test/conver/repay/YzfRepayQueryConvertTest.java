package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.difference.yzf.conver.repay.YzfRepayPlanConvert;
import cn.caijiajia.channelcore.difference.yzf.conver.repay.YzfRepayQueryConvert;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;

public class YzfRepayQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private YzfRepayQueryConvert yzfRepayQueryConvert;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();

        yzfRepayQueryConvert.convertorToRequest(JSONObject.parseObject("{\"amount\":100000,\"repaymentId\":\"165234100985121864815\",\"stage\":12,\"userId\":\"73dc6a50fc237b0f045bae0ad74e985e\"}"));
        yzfRepayQueryConvert.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        yzfRepayQueryConvert.exceptionConvert(new ServiceException());
        yzfRepayQueryConvert.exceptionConvert(new BizException());

    }

    @Test
    public void test1() throws Exception {
        HttpReqContextLocal.creation();

        RepayQueryResponse repayQueryResponse=new RepayQueryResponse();
        yzfRepayQueryConvert.convertToDto(repayQueryResponse);

    }


}
