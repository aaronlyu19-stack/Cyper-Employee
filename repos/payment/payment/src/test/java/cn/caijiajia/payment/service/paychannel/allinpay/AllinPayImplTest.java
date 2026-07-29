package cn.caijiajia.payment.service.paychannel.allinpay;

import cn.caijiajia.payment.common.configuration.entity.PaymentAllinpayTradeStatus;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.service.configuration.Configs;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.doReturn;

/**
 * @author LiLinZhi
 * @date 2018-01-26 上午6:36
 */
@Ignore
@RunWith(MockitoJUnitRunner.class)
public class AllinPayImplTest {

    @Mock
    private Configs configs;

    @InjectMocks
    private AllinPayImpl allinPayImpl = new AllinPayImpl();

    private Map<String, Map<String, PaymentAllinpayTradeStatus>> allinPayResponseStatus = Maps.newHashMap();
    private TransLog transLog = new TransLog();
    private TransResult result = new TransResult();

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        transLog.setCreatedAt(new Date());

        PaymentAllinpayTradeStatus successStatus = new PaymentAllinpayTradeStatus();
        successStatus.setStatus(TransResultStatus.SUCCESS.toString());
        PaymentAllinpayTradeStatus failedStatus = new PaymentAllinpayTradeStatus();
        failedStatus.setStatus(TransResultStatus.FAILED.toString());
        PaymentAllinpayTradeStatus unknownStatus = new PaymentAllinpayTradeStatus();
        unknownStatus.setStatus(TransResultStatus.UNKNOWN.toString());

        Map<String, PaymentAllinpayTradeStatus> infoMap = Maps.newHashMap();
        infoMap.put("0000", successStatus);
        infoMap.put("1000", unknownStatus);
        infoMap.put("1002", failedStatus);
        infoMap.put("2000", unknownStatus);
        infoMap.put("2004", failedStatus);
        infoMap.put("2006", failedStatus);
        Map<String, PaymentAllinpayTradeStatus> transMap = Maps.newHashMap();
        transMap.put("0000", successStatus);
        transMap.put("2004", failedStatus);
        transMap.put("3008", failedStatus);
        transMap.put("3999", failedStatus);

        allinPayResponseStatus.put("INFO", infoMap);
        allinPayResponseStatus.put("TRANS", transMap);
    }

    @Test
    public void convertResultSuccess() throws Exception {
        String infoCode = "0000";
        String transCode = "0000";
        doReturn(allinPayResponseStatus).when(configs).getAllinPayResponseStatus();
        doReturn(null).when(configs).getAllinTradeNotFoundTime();
        result = allinPayImpl.convertResult(infoCode, transCode, result, transLog);

        assertEquals(TransResultStatus.SUCCESS, result.getResult());
    }

    @Test
    public void convertResultUnknown() throws Exception {
        String infoCode = "1000";
        String transCode = null;
        doReturn(allinPayResponseStatus).when(configs).getAllinPayResponseStatus();
        doReturn(null).when(configs).getAllinTradeNotFoundTime();
        result = allinPayImpl.convertResult(infoCode, transCode, result, transLog);

        assertEquals(TransResultStatus.UNKNOWN, result.getResult());
    }

    @Test
    public void convertResultUnknownNotExistCode() throws Exception {
        String infoCode = "3088";
        String transCode = "3088";
        doReturn(allinPayResponseStatus).when(configs).getAllinPayResponseStatus();
        doReturn(null).when(configs).getAllinTradeNotFoundTime();
        result = allinPayImpl.convertResult(infoCode, transCode, result, transLog);

        assertEquals(TransResultStatus.UNKNOWN, result.getResult());
    }

    @Test
    public void convertResultUnknownWithoutCode() throws Exception {
        String infoCode = null;
        String transCode = null;
        doReturn(allinPayResponseStatus).when(configs).getAllinPayResponseStatus();
        doReturn(null).when(configs).getAllinTradeNotFoundTime();
        result = allinPayImpl.convertResult(infoCode, transCode, result, transLog);

        assertEquals(TransResultStatus.UNKNOWN, result.getResult());
    }

    @Test
    public void convertResultFailed1() throws Exception {
        String infoCode = "2004";
        String transCode = "2004";
        doReturn(allinPayResponseStatus).when(configs).getAllinPayResponseStatus();
        doReturn(null).when(configs).getAllinTradeNotFoundTime();
        result = allinPayImpl.convertResult(infoCode, transCode, result, transLog);
        assertEquals(TransResultStatus.FAILED, result.getResult());
    }

    @Test
    public void convertResultFailed2() throws Exception {
        String infoCode = "0000";
        String transCode = "2004";
        doReturn(allinPayResponseStatus).when(configs).getAllinPayResponseStatus();
        doReturn(null).when(configs).getAllinTradeNotFoundTime();
        result = allinPayImpl.convertResult(infoCode, transCode, result, transLog);
        assertEquals(TransResultStatus.FAILED, result.getResult());
    }

    @Test
    public void convertResultFailed3() throws Exception {
        String infoCode = "2006";
        String transCode = null;
        doReturn(allinPayResponseStatus).when(configs).getAllinPayResponseStatus();
        doReturn(null).when(configs).getAllinTradeNotFoundTime();
        result = allinPayImpl.convertResult(infoCode, transCode, result, transLog);
        assertEquals(TransResultStatus.FAILED, result.getResult());
        assertNotEquals(TransResultStatus.SUCCESS, result.getResult());
    }

}
