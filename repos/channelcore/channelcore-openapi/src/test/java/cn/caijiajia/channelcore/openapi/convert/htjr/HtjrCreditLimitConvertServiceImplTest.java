package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2024/8/13 16:53
 */
public class HtjrCreditLimitConvertServiceImplTest {

    @InjectMocks
    private HtjrCreditLimitConvertServiceImpl htjrCreditLimitConvertService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ILendBasicService lendBasicService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);


    }

    @Test
    public void convertToDto() {

        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String str = "{\"assetAccountExpireDate\":1723305600000,\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":0,\"channel\":\"HTJR\",\"createdAt\":1720751074000,\"creditLimit\":10000000,\"cuid\":\"F24eDaCF-4a41-3a44-BbD2-dfaB6b9CBA04\",\"firstBusType\":\"API_ASSET\",\"id\":41169,\"lawid\":\"52e93db7-e81b-444c-9f98-bfae7b7a57f3\",\"lightLimit\":0,\"outerRiskCode\":\"shuhe_api\",\"serial\":\"cDd3bfbe-0ddA-AaAe-daef-Df563fbcC7EDEE\",\"status\":\"ACCEPTED\",\"uid\":\"a13cc4be-2677-4d8a-bc30-701b2be5d397\",\"updatedAt\":1720755599000}";
                    return JSON.parseObject(str,UserApply.class);
                });
        Mockito.when(creditQueryService.creditQuery(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String str = "{\"accountStatus\":\"INACTIVE\",\"applyNo\":\"cDd3bfbe-0ddA-AaAe-daef-Df563fbcC7EDEE\",\"applyTime\":1720751074000,\"approvalTime\":1720755599000,\"expiryTime\":1723305600000,\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"dayFeeRate\":4.0E-4,\"feeRate\":0.0134,\"stage\":3},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0118,\"stage\":6},{\"annualFeeRate\":0.3599,\"dayFeeRate\":5.0E-4,\"feeRate\":0.0171,\"stage\":12}],\"identificationNo\":\"420101197609242344\",\"lawId\":\"52e93db7-e81b-444c-9f98-bfae7b7a57f3\",\"limit\":0,\"loanDayRate\":[3.0E-4,5.0E-4],\"loanRate\":[0.2399,0.3599],\"loanTerm\":[6,12],\"loanUnit\":2,\"maxAmount\":0,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"uid\":\"a13cc4be-2677-4d8a-bc30-701b2be5d397\",\"userApplyPrimaryId\":41169,\"userId\":\"F24eDaCF-4a41-3a44-BbD2-dfaB6b9CBA04\"}";
                    return JSON.parseObject(str, QueryCreditResponse.class);
                });
        Mockito.when(lendBasicService.findProcessingOrder(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<LendOrder> lendOrderList = Lists.newArrayList();
                    lendOrderList.add(new LendOrder());
                    return lendOrderList;
                }).thenAnswer(invocationOnMock -> {
                    return Lists.newArrayList();
                });
        String str = "{\"applyNo\":\"cDd3bfbe-0ddA-AaAe-daef-Df563fbcC7EDEE\",\"userId\":\"F24eDaCF-4a41-3a44-BbD2-dfaB6b9CBA04\"}";
        String str1 = "{\"accoCreatedDate\":1720750971000,\"accoExpireDate\":1723305600000,\"accountStatus\":\"INACTIVE\",\"applyNo\":\"cDd3bfbe-0ddA-AaAe-daef-Df563fbcC7EDEE\",\"availableAmount\":0.00,\"creditAmount\":0.00,\"effectiveDate\":\"2024-07-12\",\"expireDate\":\"2024-08-11\",\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"cooperateFeeRate\":0.0,\"cooperateLateFeeRate\":0.0,\"discountRate\":0.0,\"feeRate\":0.0134,\"interestRate\":0.0,\"lateFeeRate\":0.0,\"stage\":3},{\"annualFeeRate\":0.2399,\"cooperateFeeRate\":0.0,\"cooperateLateFeeRate\":0.0,\"discountRate\":0.0,\"feeRate\":0.0118,\"interestRate\":0.0,\"lateFeeRate\":0.0,\"stage\":6},{\"annualFeeRate\":0.3599,\"cooperateFeeRate\":0.0,\"cooperateLateFeeRate\":0.0,\"discountRate\":0.0,\"feeRate\":0.0171,\"interestRate\":0.0,\"lateFeeRate\":0.0,\"stage\":12}],\"frozenAmount\":0.0,\"lawId\":\"52e93db7-e81b-444c-9f98-bfae7b7a57f3\",\"maxLoanPeriods\":12,\"startLoanAmount\":500.00,\"status\":0,\"supportPeriods\":[12,6],\"uid\":\"a13cc4be-2677-4d8a-bc30-701b2be5d397\",\"usedAmount\":919.97,\"userId\":\"F24eDaCF-4a41-3a44-BbD2-dfaB6b9CBA04\"}";
        String str2 = "{\"code\":0,\"data\":{\"remainLimit\":0,\"creditLimit\":0,\"limitType\":\"CIRCLE\",\"productInfo\":{\"repayMethod\":\"FIXED_INSTALLMENT\",\"earlyRepay\":\"N\"},\"status\":\"EXPIRED\"},\"success\":\"true\",\"desc\":\"success\",\"timestamp\":1723540599760}";

        CreditLimitRequest creditLimitRequest = JSON.parseObject(str,CreditLimitRequest.class);
        CreditLimitResponse creditLimitResponse = JSON.parseObject(str1,CreditLimitResponse.class);

        htjrCreditLimitConvertService.convertToDto(creditLimitResponse,JSON.parseObject(str2),creditLimitRequest);

        htjrCreditLimitConvertService.convertToDto(creditLimitResponse,JSON.parseObject(str2),creditLimitRequest);
    }
}