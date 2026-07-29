package cn.caijiajia.channelcore.difference.didi.conver.repay;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepaySubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.annotation.Resource;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class DidiRepaySubmitConvertTest  extends PowerMockBaseTest {

    @InjectMocks
    DidiRepaySubmitConvert didiRepaySubmitConvert;

    @Mock
    private IRepayBasicService repayBasicService;

    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private ICardBasicService cardBasicService;


    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        DidiRepaySubmitRequest didiRepaySubmitRequest=new DidiRepaySubmitRequest();
        didiRepaySubmitConvert.convertorToRequest(JSONObject.toJSONString(didiRepaySubmitRequest));
    }


    @Test
    public void convertorToRequest01() {
        HttpReqContextLocal.creation();
        DidiRepaySubmitRequest didiRepaySubmitRequest=new DidiRepaySubmitRequest();
        didiRepaySubmitRequest.setRepayOrderId("00001");
        didiRepaySubmitRequest.setLoanOrderId("0000002");
        didiRepaySubmitRequest.setPayType(1);
        didiRepaySubmitRequest.setRepayType(2);
        LendOrder lendOrder = new LendOrder();
        try {
            when(lendBasicService,"queryBySerialAndChannel",any(),any()).thenReturn(lendOrder);
        } catch (Exception e) {
            e.printStackTrace();
        }
        didiRepaySubmitConvert.convertorToRequest(JSONObject.toJSONString(didiRepaySubmitRequest));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("repayOrderId","332211");
        DefaultResponseBody responseBody=new DefaultResponseBody();
        responseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());
        didiRepaySubmitConvert.convertToDto(responseBody);
    }


    @Test
    public void convertToDto01() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("repayOrderId","332211");
        DefaultResponseBody responseBody=new DefaultResponseBody();
//        responseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());
        didiRepaySubmitConvert.convertToDto(responseBody);
    }

    @Test
    public void exceptionConvert01() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("repayOrderId","332211");
        didiRepaySubmitConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.REPEAT_REPAY));
    }

    @Test
    public void exceptionConvert02() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("repayOrderId","332211");
        didiRepaySubmitConvert.exceptionConvert(new ServiceException());
    }

    @Test
    public void exceptionConvert03() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("repayOrderId","332211");
        didiRepaySubmitConvert.exceptionConvert(new Exception());
    }
}