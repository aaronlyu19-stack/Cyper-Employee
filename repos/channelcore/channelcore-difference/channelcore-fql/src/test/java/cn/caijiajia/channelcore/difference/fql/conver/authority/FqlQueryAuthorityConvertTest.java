package cn.caijiajia.channelcore.difference.fql.conver.authority;

import cn.caijiajia.channelcore.difference.fql.entity.webvo.authority.FqlQueryAuthorityRequest;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 18:14
 */
public class FqlQueryAuthorityConvertTest {

    @InjectMocks
    private FqlQueryAuthorityConvert fqlQueryAuthorityConvert;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
        // 构造测试数据
        FqlQueryAuthorityRequest fqlQueryAuthorityRequest = new FqlQueryAuthorityRequest();
        fqlQueryAuthorityRequest.setOpenId("1111");
        fqlQueryAuthorityRequest.setScene(1);

        FqlQueryAuthorityRequest.ExtTrade extTrade = new FqlQueryAuthorityRequest.ExtTrade();
        extTrade.setFqNum(1);
        extTrade.setCardIndex("11111");

        FqlQueryAuthorityRequest.ExtRepay extRepay = new FqlQueryAuthorityRequest.ExtRepay();
        extRepay.setCardIndex("11111");
        extRepay.setFqlOrderId("11111");
        extRepay.setFqIndex("11111");
        extRepay.setRepayType("0");

        fqlQueryAuthorityRequest.setExTrade(JSON.toJSONString(extTrade));
        fqlQueryAuthorityRequest.setExRepay(JSON.toJSONString(extRepay));

        // 调用被测试的方法
        FqlQueryAuthorityRequest result = (FqlQueryAuthorityRequest) fqlQueryAuthorityConvert.convertorToRequest(JSON.toJSONString(fqlQueryAuthorityRequest));
        System.out.println(JSON.toJSONString(result));

        fqlQueryAuthorityRequest.setScene(2);
        result = (FqlQueryAuthorityRequest) fqlQueryAuthorityConvert.convertorToRequest(JSON.toJSONString(fqlQueryAuthorityRequest));
        System.out.println(JSON.toJSONString(result));
    }

    @Test
    public void convertToDto() {
    }
}