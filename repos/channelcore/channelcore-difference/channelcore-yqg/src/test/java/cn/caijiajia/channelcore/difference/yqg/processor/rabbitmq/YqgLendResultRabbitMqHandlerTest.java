package cn.caijiajia.channelcore.difference.yqg.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/6/1 10:01
 */
public class YqgLendResultRabbitMqHandlerTest {

    @InjectMocks
    private YqgLendResultRabbitMqHandler yqgLendResultRabbitMqHandler;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Mock
    private BizFlowExeService bizFlowExeService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(Mockito.anyString()))
                .thenAnswer(e->{
                    String param = "{\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"channel\":\"YQG\",\"createdAt\":1685414635000,\"extInfo\":\"{\\\"api_appen_lend_available_limit\\\":9900000}\",\"firstOrderNo\":\"AS202305301000014\",\"id\":1840,\"innerSerial\":\"ddfcfcc2-384b-45da-9f9b-cbede86073c1\",\"message\":\"已放款\",\"orderNo\":\"AS202305301000014\",\"serial\":\"164587660038\",\"status\":\"SUCCESS\",\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685416695000}";
                    return JSON.parseObject(param, LendOrderExt.class);
                });

        Mockito.when(lendOrderExtWrapMapper.queryExtByInnerSerial(Mockito.anyString()))
                .thenAnswer(e->{
                    String param = "{\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"channel\":\"YQG\",\"createdAt\":1685414635000,\"extInfo\":\"{\\\"api_appen_lend_available_limit\\\":9900000}\",\"firstOrderNo\":\"AS202305301000014\",\"id\":1840,\"innerSerial\":\"ddfcfcc2-384b-45da-9f9b-cbede86073c1\",\"message\":\"已放款\",\"orderNo\":\"AS202305301000014\",\"serial\":\"164587660038\",\"status\":\"SUCCESS\",\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685416695000}";
                    return JSON.parseObject(param, LendOrderExt.class);
                });

        Mockito.when(bizFlowExeService.callBackBizFlow(Mockito.anyString(),Mockito.any()))
                .thenAnswer(e-> null);
    }

    @Test
    public void handle() {
        String message = "{\"applyTime\":1685416611454,\"assetBank\":\"HTBANK\",\"assetBankName\":\"华通银行\",\"assetProductId\":\"HTBANK\",\"assetType\":\"HEAVY_ASSET\",\"auditedOvertime\":false,\"availableLimit\":9900000,\"bizType\":\"API_ASSET\",\"customerIRR\":35.99000000,\"dlLend\":false,\"extField\":{\"routeVersion\":\"V3\",\"leFlowBizSerial\":\"dc38eb44-d148-4da1-80b6-3affbac4383a\",\"api_appen_audit_bryc_pid\":\"\",\"leFlowIdentifier\":\"LE_BF_LEND_APPLY-HEAVY_ASSET\",\"applyTime\":\"2023-05-30 11:16:51\",\"lendRecordBizSerial\":\"dc38eb44-d148-4da1-80b6-3affbac4383a\",\"discountedFeeRate\":2.019136580603000},\"firstOrderNo\":\"AS202305301000014\",\"lendAmount\":100000,\"lendAmountByYuan\":\"1000.00\",\"lendCardBankName\":\"工商银行\",\"lendCardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"lendCardTailNo\":\"1907\",\"lendFeeRate\":35.99000000,\"lendOrders\":1,\"lendResultTime\":1685416695349,\"lendSource\":\"API_YQG\",\"lendStatus\":\"lent\",\"lendTime\":1685416611454,\"lendTransId\":\"5e80af94-34f8-41b8-a200-9fe8b175a770\",\"mq_request_id\":\"46c92e99-8752-44e2-92d7-95fcd03fe31b\",\"orderNo\":\"AS202305301000014\",\"orderType\":\"NORMAL\",\"repayAmount\":\"35352\",\"repayAmountByYuan\":\"353.52\",\"repayCardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"repayCardTailNo\":\"1907\",\"repayDate\":\"2023-06-29\",\"stage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\"}";
        yqgLendResultRabbitMqHandler.handle(JSON.parseObject(message, LendResultRabbitMqRequest.class));
    }
}