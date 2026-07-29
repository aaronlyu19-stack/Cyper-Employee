package cn.caijiajia.channelcore.difference.fql.conver.loan;

import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlRepayPlanV2Response;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/10 23:40
 */
public class FqlRepayPlanV2ConvertTest {

    @InjectMocks
    private FqlRepayPlanV2Convert fqlRepayPlanV2Convert;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
    }

    @Test
    public void convertToDto() {
    }

    @Test
    public void testExceptionConvert() {
        // given
        Throwable throwable = new BizException("biz-error", "Business exception");

        // when
        FqlRepayPlanV2Response response = (FqlRepayPlanV2Response) fqlRepayPlanV2Convert.exceptionConvert(throwable);

    }

    @Test
    public void testExceptionConvertServiceException() {
        // given
        Throwable throwable = new ServiceException("service-error", "Service exception");

        // when
        FqlRepayPlanV2Response response = (FqlRepayPlanV2Response) fqlRepayPlanV2Convert.exceptionConvert(throwable);

    }

}