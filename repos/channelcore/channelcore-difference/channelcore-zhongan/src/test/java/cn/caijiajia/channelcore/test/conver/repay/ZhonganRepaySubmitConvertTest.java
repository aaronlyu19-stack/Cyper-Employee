package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.zhongan.conver.repay.ZhonganRepaySubmitConvert;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepaySubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ZhonganRepaySubmitConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganRepaySubmitConvert zhonganRepaySubmitConvert;

    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock
    private IRepayBasicService repayBasicService;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        ZhonganRepaySubmitRequest zhonganRepaySubmitRequest=new ZhonganRepaySubmitRequest();
        zhonganRepaySubmitRequest.setLoanOuterNo("2112");
        zhonganRepaySubmitRequest.setOuterRepayNo("w3323");
        zhonganRepaySubmitRequest.setRepayTime("2022-05-21");
        zhonganRepaySubmitRequest.setInstallmentNos(Arrays.asList(1,2));
        zhonganRepaySubmitRequest.setRepayAmount("2122");
        zhonganRepaySubmitRequest.setRepayType("2");
        zhonganRepaySubmitConvert.convertorToRequest(JSONObject.toJSONString(zhonganRepaySubmitRequest));
    }


    @Test
    public void convertorToRequest01() throws Exception{
        HttpReqContextLocal.creation();
        ZhonganRepaySubmitRequest zhonganRepaySubmitRequest=new ZhonganRepaySubmitRequest();
        zhonganRepaySubmitRequest.setLoanOuterNo("2112");
        zhonganRepaySubmitRequest.setOuterRepayNo("w3323");
        zhonganRepaySubmitRequest.setRepayTime("2022-05-21");
        zhonganRepaySubmitRequest.setInstallmentNos(Arrays.asList(1,2));
        zhonganRepaySubmitRequest.setRepayAmount("2122");
        zhonganRepaySubmitRequest.setRepayType("2");

        LendOrder lendOrder = new LendOrder();

        when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);

        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setStatus("LEND_SUCCESS");
        when(repayBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(repayOrder);
        zhonganRepaySubmitConvert.convertorToRequest(JSONObject.toJSONString(zhonganRepaySubmitRequest));
    }

    @Test
    public void convertorToRequest02() throws Exception{
        HttpReqContextLocal.creation();
        ZhonganRepaySubmitRequest zhonganRepaySubmitRequest=new ZhonganRepaySubmitRequest();
        zhonganRepaySubmitRequest.setLoanOuterNo("2112");
        zhonganRepaySubmitRequest.setOuterRepayNo("w3323");
        zhonganRepaySubmitRequest.setRepayTime("2022-05-21");
        zhonganRepaySubmitRequest.setInstallmentNos(Arrays.asList(1,2));
        zhonganRepaySubmitRequest.setRepayAmount("2122");
        zhonganRepaySubmitRequest.setRepayType("2");

        LendOrder lendOrder = new LendOrder();

        when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);

        zhonganRepaySubmitConvert.convertorToRequest(JSONObject.toJSONString(zhonganRepaySubmitRequest));
    }


    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("outerRepayNo","212");
        zhonganRepaySubmitConvert.convertToDto(new DefaultResponseBody());
    }
}