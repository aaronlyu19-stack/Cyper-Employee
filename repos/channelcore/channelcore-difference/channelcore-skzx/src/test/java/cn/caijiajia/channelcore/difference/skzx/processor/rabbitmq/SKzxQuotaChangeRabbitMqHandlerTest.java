package cn.caijiajia.channelcore.difference.skzx.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxQueryCreditService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SKzxQuotaChangeRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    private SKzxQuotaChangeRabbitMqHandler handler;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private BizFlowExeService bizFlowExeService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private CommonService commonService;
    @Mock
    private SkzxQueryCreditService queryCreditService;

    @Test
    public void test() throws Exception {
        AvailableQuotaChangeRabbitMqRequest request = JSONObject.parseObject("{\"limitInvalidTime\":1672416000000,\"routingCustomer\":\"AF_AFAD\",\"adjustmentType\":\"2\",\"adjustLimitList\":{\"temporaryExpiredAt\":1672416000000,\"adjustLimitType\":\"TEMP_LIMIT_ADD\",\"changeType\":\"CHANGE_LIMIT_UP\",\"limit\":300000,\"adjustCode\":\"bl_adj_bth_com_h\",\"sendMessage\":true,\"adjustReason\":\"27调价调额20220826\",\"businessType\":\"BUSINESS_LOAN\",\"scene\":\"AFAD\"},\"limitType\":\"临时额度\",\"adjustPriceList\":{\"marketing\":0.0,\"userLevel\":\"260000\",\"msgType\":\"UP\",\"channel\":\"HNB\",\"adjustReason\":\"27调价调额20220826\",\"productCd\":\"BUSINESS_LOAN\",\"preFeeValue\":3.0},\"scene\":\"AFAD\",\"beforeLimit\":3690000,\"uid\":\"06b69a51-3061-48f8-9ac9-8f4fc8986bbd\",\"bizSerialNo\":\"9ae5173a-b5de-4144-b9e0-660263e3c5c7\",\"accountNo\":\"016385288618\",\"excLimit\":300000,\"businessType\":\"BUSINESS_LOAN\",\"status\":\"SUCCESS\"}",
                AvailableQuotaChangeRabbitMqRequest.class);
        final ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setChannel("SKZX");
        when(configsUtil, "fetchChannelConfig", any()).thenReturn(channelConfig);
        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        queryCreditResponse.setLimit(10000);
        queryCreditResponse.setLoanRate(Lists.newArrayList(2.6f));
        when(creditQueryService, "creditQuery", any(), any()).thenReturn(queryCreditResponse);
        UserApply applyLocalData = new UserApply();
        applyLocalData.setCreditLimit(10000);
        when(userApplyWrapMapper, "getUserApply", any(), any()).thenReturn(applyLocalData);
        SkzxQueryCreditResponse skzxQueryCreditResponse = JSONUtil.toBean("{\n" +
                "\t\"creditInfo\": {\n" +
                "\t\t\"beginDate\": \"20221227\",\n" +
                "\t\t\"creditAmt\": \"100000\",\n" +
                "\t\t\"creditTime\": \"20221227175210\",\n" +
                "\t\t\"creditType\": \"C\",\n" +
                "\t\t\"endDate\": \"20991231\",\n" +
                "\t\t\"status\": \"NR\",\n" +
                "\t\t\"usedAmt\": \"0\"\n" +
                "\t},\n" +
                "\t\"productInfoList\": [{\n" +
                "\t\t\"earlyRepay\": \"N\",\n" +
                "\t\t\"feeRate\": 0.0,\n" +
                "\t\t\"intRate\": 4.0E-4,\n" +
                "\t\t\"maxLoanAmt\": \"50000\",\n" +
                "\t\t\"minLoanAmt\": \"500\",\n" +
                "\t\t\"ointRate\": 0.0,\n" +
                "\t\t\"rateType\": \"0\",\n" +
                "\t\t\"repayMethod\": \"01\",\n" +
                "\t\t\"stepAmt\": \"500\",\n" +
                "\t\t\"term\": \"3\",\n" +
                "\t\t\"yearRate\": 0.2199\n" +
                "\t}, {\n" +
                "\t\t\"earlyRepay\": \"N\",\n" +
                "\t\t\"feeRate\": 0.0,\n" +
                "\t\t\"intRate\": 5.0E-4,\n" +
                "\t\t\"maxLoanAmt\": \"50000\",\n" +
                "\t\t\"minLoanAmt\": \"500\",\n" +
                "\t\t\"ointRate\": 0.0,\n" +
                "\t\t\"rateType\": \"0\",\n" +
                "\t\t\"repayMethod\": \"01\",\n" +
                "\t\t\"stepAmt\": \"500\",\n" +
                "\t\t\"term\": \"6\",\n" +
                "\t\t\"yearRate\": 0.3599\n" +
                "\t}, {\n" +
                "\t\t\"earlyRepay\": \"N\",\n" +
                "\t\t\"feeRate\": 0.0,\n" +
                "\t\t\"intRate\": 4.0E-4,\n" +
                "\t\t\"maxLoanAmt\": \"50000\",\n" +
                "\t\t\"minLoanAmt\": \"500\",\n" +
                "\t\t\"ointRate\": 0.0,\n" +
                "\t\t\"rateType\": \"0\",\n" +
                "\t\t\"repayMethod\": \"01\",\n" +
                "\t\t\"stepAmt\": \"500\",\n" +
                "\t\t\"term\": \"12\",\n" +
                "\t\t\"yearRate\": 0.2699\n" +
                "\t}],\n" +
                "\t\"status\": \"S\"\n" +
                "}", SkzxQueryCreditResponse.class);
        when(queryCreditService, "handle", any()).thenReturn(skzxQueryCreditResponse);
        handler.verifyParameter(request);
        handler.handle(request);
        handler.convertToDo(request);
        handler.convertToDto(request);
    }
}