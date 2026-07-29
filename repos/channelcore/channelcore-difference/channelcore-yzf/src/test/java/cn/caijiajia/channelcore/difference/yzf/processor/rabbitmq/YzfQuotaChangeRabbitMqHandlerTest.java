package cn.caijiajia.channelcore.difference.yzf.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.yzf.entity.mqdto.YzfNotifOutDTO;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/10/23 14:24
 */
public class YzfQuotaChangeRabbitMqHandlerTest {

    @InjectMocks
    private YzfQuotaChangeRabbitMqHandler handler;
    @Mock
    private CommonService commonService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(creditQueryService.creditQuery(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"TC0000202307181605001\",\"applyTime\":1724064517000,\"approvalTime\":1727250686000,\"expiryTime\":1729180800000,\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"dayFeeRate\":4.0E-4,\"feeRate\":0.0134,\"stage\":3},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0118,\"stage\":6},{\"annualFeeRate\":0.3599,\"dayFeeRate\":5.0E-4,\"feeRate\":0.0171,\"stage\":12}],\"identificationNo\":\"42010119820625381X\",\"lawId\":\"f303e8cb-7f96-464d-87ca-c18f65aff83e\",\"limit\":10000000,\"loanDayRate\":[4.0E-4,3.0E-4,5.0E-4],\"loanRate\":[0.2399,0.2399,0.3599],\"loanTerm\":[3,6,12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"uid\":\"c054f7e4-0be3-401c-9d68-2b87f31a00af\",\"userApplyPrimaryId\":41380,\"userId\":\"tcjr202307181538\"}";
                    return JSON.parseObject(result, QueryCreditResponse.class);
                });

        Mockito.when(userApplyWrapMapper.getUserApply(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"assetAccountExpireDate\":1729180800000,\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":10000000,\"channel\":\"TCJR\",\"createdAt\":1724064517000,\"creditLimit\":10000000,\"cuid\":\"tcjr202307181538\",\"firstBusType\":\"API_ASSET\",\"id\":41380,\"lawid\":\"f303e8cb-7f96-464d-87ca-c18f65aff83e\",\"lightLimit\":0,\"outerRiskCode\":\"shuhe_api\",\"serial\":\"TC0000202307181605001\",\"status\":\"ACCEPTED\",\"uid\":\"c054f7e4-0be3-401c-9d68-2b87f31a00af\",\"updatedAt\":1727250686000}";
                    UserApply userApply = JSON.parseObject(result, UserApply.class);
                    userApply.setCreditLimit(10000);
                    return userApply;
                });

        Mockito.when(commonService.egressPost(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    YzfNotifOutDTO outDto = new YzfNotifOutDTO();
                    outDto.setSuccess(true);
                    return outDto;
                });
    }

    @Test
    public void handle() {
        String request = "{\"adjustLimitList\":{\"adjustCode\":\"10/23/2024 00:00:00\",\"adjustReason\":\"API_ASSET_TCJR_exp_adj\",\"businessType\":\"API_ASSET_TCJR\",\"changeType\":\"CHANGE_LIMIT_UP\",\"expireDate\":32503564800000,\"limit\":880000},\"channel\":\"TCJR\",\"mq_request_id\":\"cde310a2-5348-4269-8dd8-927d9091bd8a\",\"uid\":\"7131cf71-e57d-4ea3-86e2-0bcbaa94b83a\"}";
        handler.handle(JSON.parseObject(request, AvailableQuotaChangeRabbitMqRequest.class));
    }
}