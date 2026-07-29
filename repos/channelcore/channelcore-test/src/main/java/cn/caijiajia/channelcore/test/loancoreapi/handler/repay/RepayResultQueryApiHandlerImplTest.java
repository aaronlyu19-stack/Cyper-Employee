package cn.caijiajia.channelcore.test.loancoreapi.handler.repay;

import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcoreapi.api.ChannelCoreMainApi;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayQueryReq;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.integration.repay.impl.HbRepayEngineDelegator;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 还款结果查询集测
 *
 * @author: wuqingwu
 * @create: 2025/02/21 14:22
 */
public class RepayResultQueryApiHandlerImplTest extends BaseIntegrationTest {

    @Autowired
    private ChannelCoreMainApi channelCoreMainApi;
    @Autowired
    private HbRepayEngineDelegator hbRepayEngineDelegator;


    /**
     * 查询成功的结果
     */
    @Test
    public void repaySuccessResultQuery(){

        final RepayQueryReq repayQueryReq = super.parseObject("repay/repay_result_query_param.json", RepayQueryReq.class);
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(repayQueryReq));

        // mock repayengine结果查询
        final RepayFeignClient repayFeignClient = mock(RepayFeignClient.class);
        ReflectionTestUtils.setField(hbRepayEngineDelegator, "repayFeignClient", repayFeignClient);
        when(repayFeignClient.queryApplyResult(any())).thenReturn(super.parseObject("repay/resp_repayengine_repay_result.json", RepayApplyResultResp.class));

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());
    }

    /**
     * 查询失败的结果
     */
    @Test
    public void repayFailedResultQuery(){

        final RepayQueryReq repayQueryReq = super.parseObject("repay/repay_result_query_param.json", RepayQueryReq.class);
        repayQueryReq.setChannelRepaySerial("36229585-bc96-4e75-936a-4ee06e0e3080");
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(repayQueryReq));

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());
    }
}
