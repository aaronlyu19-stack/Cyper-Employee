package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.difference.yzf.conver.repay.YzfRepayQueryConvert;
import cn.caijiajia.channelcore.difference.yzf.conver.repay.YzfRepaySubmitConvert;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;

public class YzfRepaySubmitConvertTest  extends PowerMockBaseTest {

    @InjectMocks
    private YzfRepaySubmitConvert yzfRepaySubmitConvert;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();

        yzfRepaySubmitConvert.convertorToRequest(JSONObject.parseObject("{\"authCode\":\"22051311183652514520364\",\"deductSeqNo\":\"88862161-3c8d-41b4-b1eb-79825bb4fac3\",\"periodNos\":\"5\",\"repayFrom\":\"MANUAL_DEDUCT\",\"repaymentId\":\"2022051311183576237465339\",\"thirdOrderNo\":\"2021121214150508357291262\",\"userId\":\"0fa46ce23d9b0df7a7f5fa8e0c0c1c9f\"}"));
        yzfRepaySubmitConvert.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        yzfRepaySubmitConvert.exceptionConvert(new ServiceException());
        yzfRepaySubmitConvert.exceptionConvert(new BizException());

    }
}
