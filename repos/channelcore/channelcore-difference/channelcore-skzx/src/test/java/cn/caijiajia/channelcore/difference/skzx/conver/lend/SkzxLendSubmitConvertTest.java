package cn.caijiajia.channelcore.difference.skzx.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.mockito.stubbing.Answer;

/**
 * @author wuxiaoxing
 * @date 2023/1/5 17:36
 */
public class SkzxLendSubmitConvertTest{

    @InjectMocks
    private SkzxLendSubmitConvert skzxLendSubmitConvert;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private UserServiceImpl userService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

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

        Mockito.when(userService.queryByCuidAndChannel(Mockito.anyString(),Mockito.anyString()))
                .thenAnswer((Answer<UserInfo>) invocationOnMock -> {
                    String result = "{\"channel\":\"SKZX\",\"createdAt\":1672811068000,\"cuid\":\"PUR6329076739687579650\",\"defaultLendCard\":\"6236691671002049878\",\"defaultRepayCard\":\"6236691671002049878\",\"id\":4536,\"md5\":\"1e6142707ac9be3c959bb4892ecb5c95\",\"mobile\":\"17866661903\",\"name\":\"金融\",\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\",\"updatedAt\":1672820807000}";
                    return JSON.parseObject(result,UserInfo.class);
                });

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.SKZX.getChannel());
    }

    @Test
    public void testConvertor() {
        String skzxLendSubmitRequest = "{\"agreementTime\":\"2023-01-05T09:46:28.000+0800\",\"bankCardInfo\":{\"bankCardNo\":\"6236691671002049878\",\"bankCode\":\"0004\",\"idCardNo\":\"450300198410113654\",\"userMobile\":\"17866661903\",\"userName\":\"金融\"},\"geoInfo\":{\"latitude\":\"22.535648\",\"longitude\":\"114.029214\"},\"idCardOcrInfo\":{\"addressOCR\":\"广东省*******************68室\",\"beginTimeOCR\":\"20150220\",\"duetimeOCR\":\"20400101\",\"ethnicOCR\":\"汉\",\"idCardNoOCR\":\"4503**********3654\",\"issueOrgOCR\":\"昌吉市公安局\",\"nameOCR\":\"金*\",\"negative\":\"4eba3776e1fc615bfeb419999ab14fe9\",\"positive\":\"3f31aad51043a2bf83d5a34e36c5e5eb\",\"sexOCR\":\"M\"},\"loanAmt\":\"1000.00\",\"loanApplyNo\":\"LR6329736946088411111\",\"loanPurpose\":\"06\",\"loanTime\":\"2023-01-05T09:46:28.000+0800\",\"partner\":\"ICE_HUANBEI_36\",\"partnerCreditNo\":\"449083d5-8312-42ae-80ec-813aa63e5981\",\"productCode\":\"3099\",\"repayMethod\":\"01\",\"term\":\"12\",\"userId\":\"PUR6329076739687579650\"}";
        Request request = skzxLendSubmitConvert.convertorToRequest(skzxLendSubmitRequest);
        System.out.println(JSON.toJSONString(request));

        Response response = skzxLendSubmitConvert.convertToDto(null);
        System.out.println(JSON.toJSONString(response));

    }



}