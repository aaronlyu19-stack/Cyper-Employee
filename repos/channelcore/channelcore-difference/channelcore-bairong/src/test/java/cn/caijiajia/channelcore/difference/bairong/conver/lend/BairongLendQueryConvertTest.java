package cn.caijiajia.channelcore.difference.bairong.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongLendQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private BairongLendQueryConvert bairongLendQueryConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ILendBasicService lendBasicService;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        OrdersInfo ordersInfo = new OrdersInfo();
        ordersInfo.setAnnualFeeRate(new BigDecimal(0.36));
        ordersInfo.setOrderAmount(100000);
        HttpReqContextLocal.getArgs().put("serviceData", ordersInfo);
        LendOrder lendOrder = new LendOrder();
        lendOrder.setAmount(100000L);
        lendOrder.setLentTime(new Date());
        lendOrder.setLendDate(new Date());
        HttpReqContextLocal.getArgs().put("serviceDataOrder", lendOrder);

        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(new LendOrder() {
        });
        bairongLendQueryConvert.convertorToRequest(JSONObject.parseObject("{\"loanId\":2006016427}  "));
        LendQueryResponse lendQueryResponse = new LendQueryResponse();
        lendQueryResponse.setResult("F");
        bairongLendQueryConvert.convertToDto(lendQueryResponse);

        lendQueryResponse.setResult("S");
        bairongLendQueryConvert.convertToDto(lendQueryResponse);

        //公共异常处理
        ServiceException serviceException = new ServiceException();
        serviceException.setErrorCode("aaa");
        bairongLendQueryConvert.exceptionConvert(serviceException);
        bairongLendQueryConvert.exceptionConvert(new BizException());
        bairongLendQueryConvert.exceptionConvert(new TerminationException(BairongOutDTO.builder()
                .code(RespBairongSysCode.ERROR_API.getCode())
                .msg("error")
                .build()));

    }


}
