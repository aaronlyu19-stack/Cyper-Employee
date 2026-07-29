package cn.caijiajia.channelcore.test.loancoreapi.handler.lend;

import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcoreapi.api.ChannelCoreMainApi;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendResultQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendResultQueryResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.integration.lend.impl.HbLendDelegator;
import cn.caijiajia.channelcoreapi.integration.loan.impl.HbLoanDelegator;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.LendRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 借款结果查询接口集成测试
 *
 * @author liuchenglong
 * @date 2025-02-27 10:42
 */
class LendResultQueryApiHandlerImplTest extends BaseIntegrationTest {

    @Autowired
    private LendRecordRepository lendRecordRepository;
    @Autowired
    private HbLendDelegator lendDelegator;
    @Autowired
    private HbLoanDelegator hbLoanDelegator;
    @Autowired
    private ChannelCoreMainApi channelCoreMainApi;

    @Test
    void testQueryLendResultSuccess() {
        // mock LendRecord 存在
        mockLendRecordExist();
        // mock lendengine 放款结果：放款中
        mockLeLendResultIsLending();
        GateWayMessageRequest gateWayMessageRequest = loadRequest("lend/lend_result_query_param.json");
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendResultQueryResp lendResultQueryResp = JSON.parseObject(responseBody, LendResultQueryResp.class);
        Assertions.assertNotNull(lendResultQueryResp);
        Assertions.assertNotNull(lendResultQueryResp.getCode());
        Assertions.assertEquals(ResponseEnum.SUCCESS.getCode(), lendResultQueryResp.getCode());
        Assertions.assertEquals(LendStatus.PROCESSING.getStatus(), lendResultQueryResp.getLendStatus());
    }

    @Test
    void testLendRecordNotExist() {
        // 重置Mock，避免同时依次执行其他测试用例时，其他测试用例Mock对象，影响当前用例执行结果
        Object lendRecordMapper = ReflectionTestUtils.getField(lendRecordRepository, "lendRecordMapper");
        if (lendRecordMapper != null && Mockito.mockingDetails(lendRecordMapper).isMock()) {
            Mockito.reset(lendRecordMapper);
        }


        GateWayMessageRequest gateWayMessageRequest = loadRequest("lend/lend_result_query_param.json");
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendResultQueryResp lendResultQueryResp = JSON.parseObject(responseBody, LendResultQueryResp.class);
        Assertions.assertNotNull(lendResultQueryResp);
        Assertions.assertNotNull(lendResultQueryResp.getCode());
        Assertions.assertEquals(ResponseEnum.LEND_RECORD_NOT_EXIST.getCode(), lendResultQueryResp.getCode());
    }

    @Test
    void testLendEngineResultError() {
        // mock LendRecord 存在
        mockLendRecordExist();

        final LendFeignClient lendFeignClient = mock(LendFeignClient.class);
        ReflectionTestUtils.setField(lendDelegator, "lendFeignClient", lendFeignClient);
        when(lendFeignClient.getLendResultV2(any())).thenReturn(super.parseObject("lend/lendengine_result_error.json", GetLendResultV2Resp.class));

        GateWayMessageRequest gateWayMessageRequest = loadRequest("lend/lend_result_query_param.json");
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendResultQueryResp lendResultQueryResp = JSON.parseObject(responseBody, LendResultQueryResp.class);
        Assertions.assertNotNull(lendResultQueryResp);
        Assertions.assertNotNull(lendResultQueryResp.getCode());
        Assertions.assertEquals(ResponseEnum.SYS_ERROR.getCode(), lendResultQueryResp.getCode());
        Assertions.assertEquals("借款结果返回异常", lendResultQueryResp.getMsg());
    }

    void mockLendRecordExist() {
        final LendRecordMapper lendRecordMapper = mock(LendRecordMapper.class);
        ReflectionTestUtils.setField(lendRecordRepository, "lendRecordMapper", lendRecordMapper);
        when(lendRecordMapper.findOne(any())).thenReturn(super.parseObject("lend/lend_record.json", LendRecord.class));
        when(lendRecordMapper.findAllByConditionHints(any(), any())).thenReturn(Lists.newArrayList(super.parseObject("lend/lend_record.json", LendRecord.class)));
    }

    void mockLeLendResultIsLending() {
        final LendFeignClient lendFeignClient = mock(LendFeignClient.class);
        ReflectionTestUtils.setField(lendDelegator, "lendFeignClient", lendFeignClient);
        when(lendFeignClient.getLendResultV2(any())).thenReturn(super.parseObject("lend/lendengine_lending_result.json", GetLendResultV2Resp.class));
    }

    void mockStageOrder() {
        final LoanFeignClientProxy loanFeignClientProxy = mock(LoanFeignClientProxy.class);
        ReflectionTestUtils.setField(hbLoanDelegator, "loanFeignClientProxy", loanFeignClientProxy);
        when(loanFeignClientProxy.getOrdersInfo(any(), any(), any(), any(), any(), any()))
                .thenReturn(super.parseObject("repay/resp_loan_order_pass.json", StageOrdersResp.class));
    }

    GateWayMessageRequest loadRequest(String path) {
        // Setup
        final LendResultQueryReq lendResultQuery = super.parseObject(path, LendResultQueryReq.class);
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        String lendResultQueryJson = JSON.toJSONString(lendResultQuery).replace("{% mock 'guid' %}", UUID.randomUUID().toString());
        gateWayMessageRequest.setMessageBody(lendResultQueryJson);
        return gateWayMessageRequest;
    }
}
