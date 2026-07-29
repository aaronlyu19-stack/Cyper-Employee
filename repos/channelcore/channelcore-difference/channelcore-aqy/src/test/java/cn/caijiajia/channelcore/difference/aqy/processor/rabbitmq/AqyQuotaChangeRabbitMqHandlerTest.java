package cn.caijiajia.channelcore.difference.aqy.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.aqy.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 * 调额通知
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class AqyQuotaChangeRabbitMqHandlerTest {

    @InjectMocks
    private AqyQuotaChangeRabbitMqHandler handler;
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

    @Test
    public void test() throws Exception {
        AvailableQuotaChangeRabbitMqRequest request = JSONObject.parseObject("{\"limitInvalidTime\":1672416000000,\"routingCustomer\":\"AF_AFAD\",\"adjustmentType\":\"2\",\"adjustLimitList\":{\"temporaryExpiredAt\":1672416000000,\"adjustLimitType\":\"TEMP_LIMIT_ADD\",\"changeType\":\"CHANGE_LIMIT_UP\",\"limit\":300000,\"adjustCode\":\"bl_adj_bth_com_h\",\"sendMessage\":true,\"adjustReason\":\"27调价调额20220826\",\"businessType\":\"BUSINESS_LOAN\",\"scene\":\"AFAD\"},\"limitType\":\"临时额度\",\"adjustPriceList\":{\"marketing\":0.0,\"userLevel\":\"260000\",\"msgType\":\"UP\",\"channel\":\"HNB\",\"adjustReason\":\"27调价调额20220826\",\"productCd\":\"BUSINESS_LOAN\",\"preFeeValue\":3.0},\"scene\":\"AFAD\",\"beforeLimit\":3690000,\"uid\":\"06b69a51-3061-48f8-9ac9-8f4fc8986bbd\",\"bizSerialNo\":\"9ae5173a-b5de-4144-b9e0-660263e3c5c7\",\"accountNo\":\"016385288618\",\"excLimit\":300000,\"businessType\":\"BUSINESS_LOAN\",\"status\":\"SUCCESS\"}",
                AvailableQuotaChangeRabbitMqRequest.class);
        final ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setChannel("TCFQ");
        ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
        channelConfig.setChannelBaseConfig(channelBaseConfig);

        Mockito.when(configsUtil.fetchChannelConfig(Mockito.anyString(),Mockito.anyString(),Mockito.any()))
                .thenReturn(channelConfig);

        Mockito.when(configsUtil.fetchChannelConfigV1(Mockito.anyString()))
                .thenReturn(channelConfig);

        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        queryCreditResponse.setLimit(10000);
        queryCreditResponse.setLoanRate(Lists.newArrayList(2.6f));

        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(),Mockito.anyString()))
                .thenReturn(queryCreditResponse);

        UserApply applyLocalData = new UserApply();
        applyLocalData.setCreditLimit(10000);
        when(userApplyWrapMapper, "getUserApply", any(), any()).thenReturn(applyLocalData);
        handler.verifyParameter(request);
        handler.handle(request);
        handler.convertToDo(request);
        handler.convertToDto(request);
    }
}