package cn.caijiajia.channelcore.difference.tckj.conver.repay;

import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayPlanDetailRequest;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 17:12
 */
public class TckjRepayPlanDetailConvertTest {

    @InjectMocks
    private TckjRepayPlanDetailConvert tckjRepayPlanDetailConvert;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
        // 创建一个测试用的请求对象
        TckjRepayPlanDetailRequest request = new TckjRepayPlanDetailRequest();
        request.setOpenId("value1");
        request.setOrderId(1111L);
        request.setTerm(String.valueOf(3));

        // 调用转换方法
        TckjRepayPlanDetailRequest result = (TckjRepayPlanDetailRequest) tckjRepayPlanDetailConvert.convertorToRequest(JSON.toJSONString(request));

    }

    @Test
    public void convertToDto() {
    }
}