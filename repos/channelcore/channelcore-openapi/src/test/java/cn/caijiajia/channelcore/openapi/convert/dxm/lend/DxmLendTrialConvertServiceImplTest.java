package cn.caijiajia.channelcore.openapi.convert.dxm.lend;

import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.assertNotNull;

/**
 * @author wuxiaoxing
 * @date 2023/12/5 19:02
 */
public class DxmLendTrialConvertServiceImplTest {

    @InjectMocks
    private DxmLendTrialConvertServiceImpl dxmLendTrialConvertService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
        DxmLendTrialConvertServiceImpl dxmLendTrialConvertService = new DxmLendTrialConvertServiceImpl();

        String req = "{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"customerId\":\"123456654214\",\"transactionId\":\"0f814130c62b0f8e2e1dd26a8f060233\",\"prcid\":\"42010119810218205X\",\"principalAmount\":500000,\"loanTrialSheets\":[{\"repaymentMethod\":22,\"periods\":12}]}}}";

        Request result = dxmLendTrialConvertService.convertorToRequest(req,new LendTrialRequest());

        // assert statements
        assertNotNull(result);

        System.out.println(JSON.toJSONString(result));
    }

    @Test
    public void convertToDto() {
    }

    @Test
    public void exceptionConvert() {
        Throwable throwable = new ServiceException(ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getCode(), "ErrorMessage");
        LendTrialRequest request = new LendTrialRequest();

        Response response = dxmLendTrialConvertService.exceptionConvert(throwable, request);

        System.out.println(JSON.toJSONString(response));
    }
}