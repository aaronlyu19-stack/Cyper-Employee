package cn.caijiajia.channelcore.difference.skzx.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.defaults.handle.contract.ContractUrlHandlerService;
import cn.caijiajia.channelcore.difference.skzx.service.lend.SkzxAgreementService;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import junit.framework.TestCase;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.mockito.stubbing.Answer;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * @author wuxiaoxing
 * @date 2023/1/5 18:02
 */
public class SkzxLendTrialConvertTest {

    @InjectMocks
    private SkzxLendTrialConvert skzxLendTrialConvert;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Spy
    private SkzxAgreementService skzxAgreementService;

    @Mock
    private ContractUrlHandlerService contractUrlHandlerService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(skzxAgreementService, "contractUrlHandlerService", contractUrlHandlerService);

        Mockito.when(contractUrlHandlerService.handle(Mockito.any()))
                .thenAnswer((Answer<ContractUrlResponse>) invocationOnMock -> {
                    String result = "{\"contractPage\":4,\"contractUrl\":\"https://c.sit.lattebank.com/channelcore/contract/SKZX/list?r_c=api&userId=PUR6329076739687579650&contractPage=4\",\"result\":\"S\",\"title\":\"相关协议\"}";
                    return JSON.parseObject(result,ContractUrlResponse.class);
                });

        Mockito.when(configsUtil.getChannelParam(Mockito.anyString()))
                .thenAnswer((Answer<JSONObject>) invocationOnMock -> {
                    String result = "{\"signUrlPrefix\":\"https://c.sit.lattebank.com\",\"appOrderinfoShow\":false,\"appContractShow\":false,\"stageList\":[3,6,12],\"signedAndSendCode\":true,\"checkAccessReject\":false,\"creditLink\":\"https://c.sit.lattebank.com/applyweb/api-info?supplementSource=common&businessScene=360&userId=%s&creditApplyNo=%s&productCode=%s\",\"lendSource\":[\"API_SKZX\"],\"sceneCodes\":[\"APPLY_STEP\",\"LOAN_STEP\",\"BINDCARD_STEP\"],\"creditTemplate\":\"SKZX_APPLY\",\"creditResultNotify\":\"/ice/gw/\",\"contractUrl\":\"https://c.sit.lattebank.com/channelcore\",\"availableQuotaChangeNotify\":\"/ice/gw/\",\"supplier\":\"TC\",\"appId\":\"ICE_HUANBEI_36\",\"accessTypeList\":[\"LOCAL_WHITELIST\",\"AUDIT_CORE\"],\"lendProduct\":\"API_ASSET_SELF\",\"isNewContract\":true,\"cardSystemCode\":\"SKZX\",\"egressAlias\":\"egress_api_skzx\",\"lendAuditResultNotify\":\"/ice/gw/\",\"accessFactor\":\"MD5_TYPE_CERTIFICATENO\",\"productId\":\"ICE_HUANBEI_36\",\"applyChannel\":\"SKZX\",\"canPrepay\":0,\"repayPlanNotify\":\"/ice/gw/\",\"creditSync\":\"/ice/gw/\",\"lendResultNotify\":\"/ice/gw/\",\"repayResultNotify\":\"/ice/gw/\",\"accessTimeOut\":1500,\"appBindCardShow\":false,\"checkAccessRejectDays\":30,\"channelName\":\"360数科智信\",\"businessType\":[\"API_ASSET\"],\"cardFunction\":\"SKZX\",\"creditCoreTokenId\":\"f4a089cf-617e-42de-837e-a0c814e534fe\",\"loanStatusNotify\":\"/ice/gw/\"}";
                    return JSON.parseObject(result);
                });

        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.anyString(),Mockito.anyString()))
                .thenAnswer((Answer<UserApply>) invocationOnMock -> {
                    String result = "{\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":10000000,\"channel\":\"SKZX\",\"createdAt\":1672811103000,\"creditLimit\":10000000,\"cuid\":\"PUR6329076739687579650\",\"firstBusType\":\"API_ASSET\",\"id\":39184,\"lawid\":\"449083d5-8312-42ae-80ec-813aa63e5981\",\"lightLimit\":0,\"serial\":\"ARN6329434274055585793\",\"status\":\"ACCEPTED\",\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\",\"updatedAt\":1672811112000}";
                    return JSON.parseObject(result,UserApply.class);
                });

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.SKZX.getChannel());
    }


    @Test
    public void testConvertor() {
        String skzxLendSubmitRequest = "{\"bankCardInfo\":{\"bankCardNo\":\"6236***78\",\"bankCode\":\"0004\",\"idCardNo\":\"4503***54\",\"userMobile\":\"1786***03\",\"userName\":\"金融\"},\"loanAmt\":\"50000\",\"loanApplyNo\":\"LR6329436934221594624\",\"loanPurpose\":\"06\",\"loanTime\":\"20230104135354\",\"partnerCreditNo\":\"449083d5-8312-42ae-80ec-813aa63e5981\",\"productCode\":\"3099\",\"repayMethod\":\"01\",\"term\":\"12\",\"userId\":\"PUR6329076739687579650\"}";
        Request request = skzxLendTrialConvert.convertorToRequest(skzxLendSubmitRequest);
        System.out.println(JSON.toJSONString(request));

        LendTrialResp trialResp = JSON.parseObject("{\"actualAnnualFeeRate\":0.2699,\"assetBank\":\"FOCUS_LOAN\",\"customerIRR\":26.99000,\"fee\":760750,\"feeRate\":0.0127,\"feeType\":\"MonthRate\",\"planResps\":[{\"amount\":480063,\"fee\":112458,\"period\":1,\"principal\":367605,\"repaymentDate\":1675526400000,\"warrantyFee\":0},{\"amount\":480063,\"fee\":104190,\"period\":2,\"principal\":375873,\"repaymentDate\":1677945600000,\"warrantyFee\":0},{\"amount\":480063,\"fee\":95736,\"period\":3,\"principal\":384327,\"repaymentDate\":1680624000000,\"warrantyFee\":0},{\"amount\":480063,\"fee\":87092,\"period\":4,\"principal\":392971,\"repaymentDate\":1683216000000,\"warrantyFee\":0},{\"amount\":480063,\"fee\":78254,\"period\":5,\"principal\":401809,\"repaymentDate\":1685894400000,\"warrantyFee\":0},{\"amount\":480063,\"fee\":69216,\"period\":6,\"principal\":410847,\"repaymentDate\":1688486400000,\"warrantyFee\":0},{\"amount\":480063,\"fee\":59976,\"period\":7,\"principal\":420087,\"repaymentDate\":1691164800000,\"warrantyFee\":0},{\"amount\":480063,\"fee\":50527,\"period\":8,\"principal\":429536,\"repaymentDate\":1693843200000,\"warrantyFee\":0},{\"amount\":480063,\"fee\":40866,\"period\":9,\"principal\":439197,\"repaymentDate\":1696435200000,\"warrantyFee\":0},{\"amount\":480063,\"fee\":30988,\"period\":10,\"principal\":449075,\"repaymentDate\":1699113600000,\"warrantyFee\":0},{\"amount\":480063,\"fee\":20887,\"period\":11,\"principal\":459176,\"repaymentDate\":1701705600000,\"warrantyFee\":0},{\"amount\":480057,\"fee\":10560,\"period\":12,\"principal\":469497,\"repaymentDate\":1704384000000,\"warrantyFee\":0}],\"realAnnualFeeRate\":0.2699,\"totalLendAmount\":5000000,\"totalRepayAmount\":5760750}",LendTrialResp.class);
        HttpReqContextLocal.get().refreshArgument("serviceData", trialResp);
        Response response = skzxLendTrialConvert.convertToDto(null);
        System.out.println(JSON.toJSONString(response));
    }
}