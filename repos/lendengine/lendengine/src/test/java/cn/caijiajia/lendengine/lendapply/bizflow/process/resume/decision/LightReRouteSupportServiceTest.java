package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision;

import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.coupon.feignclient.CouponFeignClient;
import cn.caijiajia.lendengine.common.bo.BankInfoBo;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.req.LightTradeStrategyInfo;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.featurehub.FeatureHubService;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteService;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.payment.common.req.QueryChannelContractStatusReq;
import cn.caijiajia.payment.common.resp.ChannelContractInfoResp;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LightReRouteSupportServiceTest {

    @Mock
    private CouponFeignClient mockCouponFeignClient;
    @Mock
    private ValidationFeignClient mockValidationFeignClient;
    @Mock
    private LendBizCacheProxyService mockLendBizCacheProxyService;
    @Mock
    private LightLendRouteService mockLightLendRouteService;
    @Mock
    private FeatureHubService mockFeatureHubService;

    @InjectMocks
    private LightReRouteSupportService lightReRouteSupportServiceUnderTest;

    @Test
    void testBuildTradeStrategyInfo() {
        // Setup
        final Map<String, Object> facts = new HashMap<>();
        final LendApplyCommitInput input = new LendApplyCommitInput();
        input.setUid("uid");
        input.setBizSerial("bizSerial");
        input.setBizType(BizTypeCode.BALANCE_TRANSFER);
        input.setBank("bank");
        input.setAssetId("assetId");
        input.setLendAmount(0);
        input.setStage(0);
        input.setLendCardId("cardId");
        input.setRepayCardId("cardId");
        input.setCouponId("couponId");
        input.setLendSource(LendSourceCode.H5.name());
        input.setBizTypeTag("bizTypeTag");

        final LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setParentBizSerial("parentBizSerial");
        final LendApplyBo.LendRecordDataBo lendRecordDataBo = new LendApplyBo.LendRecordDataBo();
        lendRecordDataBo.setAnnualFeeRate("annualFeeRate");
        lendRecordDataBo.setActualAnnualFeeRate("actualAnnualFeeRate");
        lendApplyBo.setLendRecordDataBo(lendRecordDataBo);
        lendApplyBo.setStage(0);

        final LightTradeStrategyInfo expectedResult = new LightTradeStrategyInfo();
        expectedResult.setLendRouteWay("lendRouteWay");
        expectedResult.setDecisionLendStage(0);
        expectedResult.setDecisionLendAmount(0);
        expectedResult.setDecisionReqBeforeFeeRate("decisionReqBeforeFeeRate");
        expectedResult.setDecisionReqAfterFeeRate("decisionReqAfterFeeRate");
        expectedResult.setRepayNo(Collections.singletonList("value"));
        expectedResult.setRepayCardNoSignChannels(Collections.singletonList("value"));
        expectedResult.setCardBank("bankName");
        expectedResult.setBizType("assetType");
        expectedResult.setBizTypeTag(Collections.singletonList("value"));
        expectedResult.setCouponType("couponType");
        expectedResult.setHeavyFailReason("assetType");
        expectedResult.setExtInputField(new HashMap<>());

        // Configure CouponFeignClient.getCouponDetails(...).
        final CouponVo couponVo = new CouponVo();
        couponVo.setCouponId("couponId");
        couponVo.setReqId("reqId");
        couponVo.setCampaignCode("campaignCode");
        couponVo.setTemplateCode("templateCode");
        couponVo.setType("couponType");
        when(mockCouponFeignClient.getCouponDetails("couponId")).thenReturn(couponVo);

        // Configure ValidationFeignClient.querySignContractInfo(...).
        final ChannelContractInfoResp.ContractInfo contractInfo = new ChannelContractInfoResp.ContractInfo();
        contractInfo.setCardNo("cardNo");
        contractInfo.setThirdPartyChannel("thirdPartyChannel");
        contractInfo.setSignAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        contractInfo.setContractNo("contractNo");
        final ChannelContractInfoResp channelContractInfoResp = new ChannelContractInfoResp("uid",
                Collections.singletonList(contractInfo));
        when(mockValidationFeignClient.querySignContractInfo(
                new QueryChannelContractStatusReq("uid", "cardNo", "cardId"))).thenReturn(channelContractInfoResp);

        // Configure LendBizCacheProxyService.safetyLendCard(...).
        final CardBo cardBo = new CardBo();
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardId("cardId");
        cardBo.setCardType("cardType");
        when(mockLendBizCacheProxyService.safetyLendCard("bizSerial", "cardId",
                LendBizCacheFetchStrategyEnum.DEFAULT)).thenReturn(cardBo);

        // Run the test
        final LightTradeStrategyInfo result = lightReRouteSupportServiceUnderTest.buildTradeStrategyInfo(facts, input,
                lendApplyBo, "lendRouteWay");

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testBuildTradeStrategyInfo_CouponFeignClientReturnsNull() {
        // Setup
        final Map<String, Object> facts = new HashMap<>();
        final LendApplyCommitInput input = new LendApplyCommitInput();
        input.setUid("uid");
        input.setBizSerial("bizSerial");
        input.setBizType(BizTypeCode.BALANCE_TRANSFER);
        input.setBank("bank");
        input.setAssetId("assetId");
        input.setLendAmount(0);
        input.setStage(0);
        input.setLendCardId("cardId");
        input.setRepayCardId("cardId");
        input.setCouponId("couponId");
        input.setLendSource(LendSourceCode.H5.name());
        input.setBizTypeTag("bizTypeTag");

        final LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setParentBizSerial("parentBizSerial");
        final LendApplyBo.LendRecordDataBo lendRecordDataBo = new LendApplyBo.LendRecordDataBo();
        lendRecordDataBo.setAnnualFeeRate("annualFeeRate");
        lendRecordDataBo.setActualAnnualFeeRate("actualAnnualFeeRate");
        lendApplyBo.setLendRecordDataBo(lendRecordDataBo);
        lendApplyBo.setStage(0);

        final LightTradeStrategyInfo expectedResult = new LightTradeStrategyInfo();
        expectedResult.setLendRouteWay("lendRouteWay");
        expectedResult.setDecisionLendStage(0);
        expectedResult.setDecisionLendAmount(0);
        expectedResult.setDecisionReqBeforeFeeRate("decisionReqBeforeFeeRate");
        expectedResult.setDecisionReqAfterFeeRate("decisionReqAfterFeeRate");
        expectedResult.setRepayNo(Collections.singletonList("value"));
        expectedResult.setRepayCardNoSignChannels(Collections.singletonList("value"));
        expectedResult.setCardBank("bankName");
        expectedResult.setBizType("assetType");
        expectedResult.setBizTypeTag(Collections.singletonList("value"));
        expectedResult.setCouponType("couponType");
        expectedResult.setHeavyFailReason("assetType");
        expectedResult.setExtInputField(new HashMap<>());

        when(mockCouponFeignClient.getCouponDetails("couponId")).thenReturn(null);

        // Configure ValidationFeignClient.querySignContractInfo(...).
        final ChannelContractInfoResp.ContractInfo contractInfo = new ChannelContractInfoResp.ContractInfo();
        contractInfo.setCardNo("cardNo");
        contractInfo.setThirdPartyChannel("thirdPartyChannel");
        contractInfo.setSignAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        contractInfo.setContractNo("contractNo");
        final ChannelContractInfoResp channelContractInfoResp = new ChannelContractInfoResp("uid",
                Collections.singletonList(contractInfo));
        when(mockValidationFeignClient.querySignContractInfo(
                new QueryChannelContractStatusReq("uid", "cardNo", "cardId"))).thenReturn(channelContractInfoResp);

        // Configure LendBizCacheProxyService.safetyLendCard(...).
        final CardBo cardBo = new CardBo();
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardId("cardId");
        cardBo.setCardType("cardType");
        when(mockLendBizCacheProxyService.safetyLendCard("bizSerial", "cardId",
                LendBizCacheFetchStrategyEnum.DEFAULT)).thenReturn(cardBo);

        // Run the test
        final LightTradeStrategyInfo result = lightReRouteSupportServiceUnderTest.buildTradeStrategyInfo(facts, input,
                lendApplyBo, "lendRouteWay");

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testBuildTradeStrategyInfo_ValidationFeignClientReturnsNull() {
        // Setup
        final Map<String, Object> facts = new HashMap<>();
        final LendApplyCommitInput input = new LendApplyCommitInput();
        input.setUid("uid");
        input.setBizSerial("bizSerial");
        input.setBizType(BizTypeCode.BALANCE_TRANSFER);
        input.setBank("bank");
        input.setAssetId("assetId");
        input.setLendAmount(0);
        input.setStage(0);
        input.setLendCardId("cardId");
        input.setRepayCardId("cardId");
        input.setCouponId("couponId");
        input.setLendSource(LendSourceCode.H5.name());
        input.setBizTypeTag("bizTypeTag");

        final LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setParentBizSerial("parentBizSerial");
        final LendApplyBo.LendRecordDataBo lendRecordDataBo = new LendApplyBo.LendRecordDataBo();
        lendRecordDataBo.setAnnualFeeRate("annualFeeRate");
        lendRecordDataBo.setActualAnnualFeeRate("actualAnnualFeeRate");
        lendApplyBo.setLendRecordDataBo(lendRecordDataBo);
        lendApplyBo.setStage(0);

        final LightTradeStrategyInfo expectedResult = new LightTradeStrategyInfo();
        expectedResult.setLendRouteWay("lendRouteWay");
        expectedResult.setDecisionLendStage(0);
        expectedResult.setDecisionLendAmount(0);
        expectedResult.setDecisionReqBeforeFeeRate("decisionReqBeforeFeeRate");
        expectedResult.setDecisionReqAfterFeeRate("decisionReqAfterFeeRate");
        expectedResult.setRepayNo(Collections.singletonList("value"));
        expectedResult.setRepayCardNoSignChannels(Collections.singletonList("value"));
        expectedResult.setCardBank("bankName");
        expectedResult.setBizType("assetType");
        expectedResult.setBizTypeTag(Collections.singletonList("value"));
        expectedResult.setCouponType("couponType");
        expectedResult.setHeavyFailReason("assetType");
        expectedResult.setExtInputField(new HashMap<>());

        // Configure CouponFeignClient.getCouponDetails(...).
        final CouponVo couponVo = new CouponVo();
        couponVo.setCouponId("couponId");
        couponVo.setReqId("reqId");
        couponVo.setCampaignCode("campaignCode");
        couponVo.setTemplateCode("templateCode");
        couponVo.setType("couponType");
        when(mockCouponFeignClient.getCouponDetails("couponId")).thenReturn(couponVo);

        when(mockValidationFeignClient.querySignContractInfo(
                new QueryChannelContractStatusReq("uid", "cardNo", "cardId"))).thenReturn(null);

        // Configure LendBizCacheProxyService.safetyLendCard(...).
        final CardBo cardBo = new CardBo();
        cardBo.setBankName("bankName");
        cardBo.setRepaymentDay("repaymentDay");
        cardBo.setDefault(false);
        cardBo.setCardId("cardId");
        cardBo.setCardType("cardType");
        when(mockLendBizCacheProxyService.safetyLendCard("bizSerial", "cardId",
                LendBizCacheFetchStrategyEnum.DEFAULT)).thenReturn(cardBo);

        // Run the test
        final LightTradeStrategyInfo result = lightReRouteSupportServiceUnderTest.buildTradeStrategyInfo(facts, input,
                lendApplyBo, "lendRouteWay");

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testGetChannelContractInfoResp() {
        // Setup
        final ChannelContractInfoResp.ContractInfo contractInfo = new ChannelContractInfoResp.ContractInfo();
        contractInfo.setCardNo("cardNo");
        contractInfo.setThirdPartyChannel("thirdPartyChannel");
        contractInfo.setSignAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        contractInfo.setContractNo("contractNo");
        final ChannelContractInfoResp expectedResult = new ChannelContractInfoResp("uid", Collections.singletonList(contractInfo));

        // Configure ValidationFeignClient.querySignContractInfo(...).
        final ChannelContractInfoResp.ContractInfo contractInfo1 = new ChannelContractInfoResp.ContractInfo();
        contractInfo1.setCardNo("cardNo");
        contractInfo1.setThirdPartyChannel("thirdPartyChannel");
        contractInfo1.setSignAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        contractInfo1.setContractNo("contractNo");
        final ChannelContractInfoResp channelContractInfoResp = new ChannelContractInfoResp("uid",
                Collections.singletonList(contractInfo1));
        when(mockValidationFeignClient.querySignContractInfo(
                new QueryChannelContractStatusReq("uid", "cardNo", "cardId"))).thenReturn(channelContractInfoResp);

        // Run the test
        final ChannelContractInfoResp result = lightReRouteSupportServiceUnderTest.getChannelContractInfoResp("uid",
                "cardId");

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testGetChannelContractInfoResp_ValidationFeignClientReturnsNull() {
        // Setup
        when(mockValidationFeignClient.querySignContractInfo(
                new QueryChannelContractStatusReq("uid", "cardNo", "cardId"))).thenReturn(null);

        // Run the test
        final ChannelContractInfoResp result = lightReRouteSupportServiceUnderTest.getChannelContractInfoResp("uid",
                "cardId");

        // Verify the results
        assertThat(result).isNull();
    }

    @Test
    void testBuildLightLendRouteReq() {
        // Setup
        final LendApplyCommitInput input = new LendApplyCommitInput();
        input.setUid("uid");
        input.setBizSerial("bizSerial");
        input.setBizType(BizTypeCode.BALANCE_TRANSFER);
        input.setBank("bank");
        input.setAssetId("assetId");
        input.setLendAmount(0);
        input.setStage(0);
        input.setLendCardId("cardId");
        input.setRepayCardId("cardId");
        input.setCouponId("couponId");
        input.setLendSource(LendSourceCode.H5.name());
        input.setBizTypeTag("bizTypeTag");

        final LightTradeStrategyInfo strategyInfo = new LightTradeStrategyInfo();
        strategyInfo.setLendRouteWay("lendRouteWay");
        strategyInfo.setDecisionLendStage(0);
        strategyInfo.setDecisionLendAmount(0);
        strategyInfo.setDecisionReqBeforeFeeRate("decisionReqBeforeFeeRate");
        strategyInfo.setDecisionReqAfterFeeRate("decisionReqAfterFeeRate");
        strategyInfo.setRepayNo(Collections.singletonList("value"));
        strategyInfo.setRepayCardNoSignChannels(Collections.singletonList("value"));
        strategyInfo.setCardBank("bankName");
        strategyInfo.setBizType("assetType");
        strategyInfo.setBizTypeTag(Collections.singletonList("value"));
        strategyInfo.setCouponType("couponType");
        strategyInfo.setHeavyFailReason("assetType");
        strategyInfo.setExtInputField(new HashMap<>());

        final LightLendRouteReq expectedResult = new LightLendRouteReq();
        expectedResult.setUid("uid");
        expectedResult.setBizType("assetType");
        expectedResult.setLendSource("assetType");
        expectedResult.setBizSerial("bizSerial");
        expectedResult.setAssetType("assetType");
        expectedResult.setBank("bank");
        expectedResult.setAssetId("assetId");
        expectedResult.setRejectLightPreLoan(false);
        final LightTradeStrategyInfo tradeStrategyInfo = new LightTradeStrategyInfo();
        tradeStrategyInfo.setLendRouteWay("lendRouteWay");
        tradeStrategyInfo.setDecisionLendStage(0);
        tradeStrategyInfo.setDecisionLendAmount(0);
        tradeStrategyInfo.setDecisionReqBeforeFeeRate("decisionReqBeforeFeeRate");
        tradeStrategyInfo.setDecisionReqAfterFeeRate("decisionReqAfterFeeRate");
        tradeStrategyInfo.setRepayNo(Collections.singletonList("value"));
        tradeStrategyInfo.setRepayCardNoSignChannels(Collections.singletonList("value"));
        tradeStrategyInfo.setCardBank("bankName");
        tradeStrategyInfo.setBizType("assetType");
        tradeStrategyInfo.setBizTypeTag(Collections.singletonList("value"));
        tradeStrategyInfo.setCouponType("couponType");
        tradeStrategyInfo.setHeavyFailReason("assetType");
        tradeStrategyInfo.setExtInputField(new HashMap<>());
        expectedResult.setTradeStrategyInfo(tradeStrategyInfo);

        // Run the test
        final LightLendRouteReq result = lightReRouteSupportServiceUnderTest.buildLightLendRouteReq(input,
                strategyInfo);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testDoLightRoute() {
        // Setup
        final LightLendRouteReq lightLendRouteReq = new LightLendRouteReq();
        lightLendRouteReq.setUid("uid");
        lightLendRouteReq.setBizType("assetType");
        lightLendRouteReq.setLendSource("assetType");
        lightLendRouteReq.setBizSerial("bizSerial");
        lightLendRouteReq.setAssetType("assetType");
        lightLendRouteReq.setBank("bank");
        lightLendRouteReq.setAssetId("assetId");
        lightLendRouteReq.setRejectLightPreLoan(false);
        final LightTradeStrategyInfo tradeStrategyInfo = new LightTradeStrategyInfo();
        tradeStrategyInfo.setLendRouteWay("lendRouteWay");
        tradeStrategyInfo.setDecisionLendStage(0);
        tradeStrategyInfo.setDecisionLendAmount(0);
        tradeStrategyInfo.setDecisionReqBeforeFeeRate("decisionReqBeforeFeeRate");
        tradeStrategyInfo.setDecisionReqAfterFeeRate("decisionReqAfterFeeRate");
        tradeStrategyInfo.setRepayNo(Collections.singletonList("value"));
        tradeStrategyInfo.setRepayCardNoSignChannels(Collections.singletonList("value"));
        tradeStrategyInfo.setCardBank("bankName");
        tradeStrategyInfo.setBizType("assetType");
        tradeStrategyInfo.setBizTypeTag(Collections.singletonList("value"));
        tradeStrategyInfo.setCouponType("couponType");
        tradeStrategyInfo.setHeavyFailReason("assetType");
        tradeStrategyInfo.setExtInputField(new HashMap<>());
        lightLendRouteReq.setTradeStrategyInfo(tradeStrategyInfo);

        final LendRouteV3Resp expectedResult = LendRouteV3Resp.builder()
                .banksInfo(Collections.singletonList(BankInfoBo.builder()
                        .bank("bank")
                        .assetId("assetId")
                        .enable(false)
                        .annualFeeRate(new BigDecimal("0.00"))
                        .build()))
                .build();

        // Configure LightLendRouteService.lendRoute(...).
        final LendRouteV3Resp lendRouteV3Resp = LendRouteV3Resp.builder()
                .banksInfo(Collections.singletonList(BankInfoBo.builder()
                        .bank("bank")
                        .assetId("assetId")
                        .enable(false)
                        .annualFeeRate(new BigDecimal("0.00"))
                        .build()))
                .build();
        final LightLendRouteReq req = new LightLendRouteReq();
        req.setUid("uid");
        req.setBizType("assetType");
        req.setLendSource("assetType");
        req.setBizSerial("bizSerial");
        req.setAssetType("assetType");
        req.setBank("bank");
        req.setAssetId("assetId");
        req.setRejectLightPreLoan(false);
        final LightTradeStrategyInfo tradeStrategyInfo1 = new LightTradeStrategyInfo();
        tradeStrategyInfo1.setLendRouteWay("lendRouteWay");
        tradeStrategyInfo1.setDecisionLendStage(0);
        tradeStrategyInfo1.setDecisionLendAmount(0);
        tradeStrategyInfo1.setDecisionReqBeforeFeeRate("decisionReqBeforeFeeRate");
        tradeStrategyInfo1.setDecisionReqAfterFeeRate("decisionReqAfterFeeRate");
        tradeStrategyInfo1.setRepayNo(Collections.singletonList("value"));
        tradeStrategyInfo1.setRepayCardNoSignChannels(Collections.singletonList("value"));
        tradeStrategyInfo1.setCardBank("bankName");
        tradeStrategyInfo1.setBizType("assetType");
        tradeStrategyInfo1.setBizTypeTag(Collections.singletonList("value"));
        tradeStrategyInfo1.setCouponType("couponType");
        tradeStrategyInfo1.setHeavyFailReason("assetType");
        tradeStrategyInfo1.setExtInputField(new HashMap<>());
        req.setTradeStrategyInfo(tradeStrategyInfo1);
        when(mockLightLendRouteService.lendRoute(req)).thenReturn(lendRouteV3Resp);

        // Run the test
        final LendRouteV3Resp result = lightReRouteSupportServiceUnderTest.doLightRoute(lightLendRouteReq);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testFetchBankInfo() {
        // Setup
        final LendRouteV3Resp lendRouteV3Resp = LendRouteV3Resp.builder()
                .banksInfo(Collections.singletonList(BankInfoBo.builder()
                        .bank("bank")
                        .assetId("assetId")
                        .enable(false)
                        .annualFeeRate(new BigDecimal("0.00"))
                        .build()))
                .build();
        final BankInfoBo expectedResult = BankInfoBo.builder()
                .bank("bank")
                .assetId("assetId")
                .enable(false)
                .annualFeeRate(new BigDecimal("0.00"))
                .build();

        // Run the test
        final BankInfoBo result = lightReRouteSupportServiceUnderTest.fetchBankInfo(lendRouteV3Resp, null, null);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testRebuildBankInfo() {
        // Setup
        final LendApplyCommitContext context = new LendApplyCommitContext();
        final LendApplyBo lendApplyBo = new LendApplyBo();
        final LendApplyBo.LendRecordDataBo lendRecordDataBo = new LendApplyBo.LendRecordDataBo();
        lendRecordDataBo.setAnnualFeeRate("annualFeeRate");
        lendRecordDataBo.setActualAnnualFeeRate("actualAnnualFeeRate");
        lendApplyBo.setLendRecordDataBo(lendRecordDataBo);
        lendApplyBo.setStage(0);
        context.setLendApplyBo(lendApplyBo);

        final BankInfoBo bankInfoBo = BankInfoBo.builder()
                .bank("bank")
                .assetId("assetId")
                .enable(false)
                .annualFeeRate(new BigDecimal("0.00"))
                .build();

        // Run the test
        lightReRouteSupportServiceUnderTest.rebuildBankInfo(context, bankInfoBo, null);

        // Verify the results
    }

    @Test
    void jsonParse() {
        String result = "{\"HXHFUND\": \"1\", \"QMQB\": \"1\"}";

        if (result instanceof String) {
            Map<String, String> resultMap = JSON.parseObject(result.toString(), Map.class);
            assert (resultMap != null);
        }

    }
}
