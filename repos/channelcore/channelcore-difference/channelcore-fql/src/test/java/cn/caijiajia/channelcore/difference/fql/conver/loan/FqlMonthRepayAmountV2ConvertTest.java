package cn.caijiajia.channelcore.difference.fql.conver.loan;

import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlMonthRepayAmountV2Response;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Response;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/10 23:37
 */
public class FqlMonthRepayAmountV2ConvertTest {

    @InjectMocks
    private FqlMonthRepayAmountV2Convert convert;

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
    public void exceptionConvert() {
        // Arrange
        BizException bizException = new BizException("error code", "error message");
        ServiceException serviceException = new ServiceException("service error code", "service error message");
        TerminationException terminationException = new TerminationException("termination message");

        // Test with BizException
        Throwable throwable1 = bizException;
        FqlMonthRepayAmountV2Response expected1 = new FqlMonthRepayAmountV2Response();
        expected1.setCode("error code");
        expected1.setMsg("error message");
        Response actual1 = convert.exceptionConvert(throwable1);

        // Test with ServiceException
        Throwable throwable2 = serviceException;
        FqlMonthRepayAmountV2Response expected2 = new FqlMonthRepayAmountV2Response();
        expected2.setCode("service error code");
        expected2.setMsg("service error message");
        Response actual2 = convert.exceptionConvert(throwable2);

        // Test with TerminationException
        Throwable throwable3 = terminationException;
        FqlMonthRepayAmountV2Response expected3 = new FqlMonthRepayAmountV2Response();
        expected3.setCode(null);
        expected3.setMsg("termination message");
        Response actual3 = convert.exceptionConvert(throwable3);
    }
}