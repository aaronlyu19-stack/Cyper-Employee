package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.lend.YzfLendTrialConvert;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import javax.validation.Validator;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class YzfLendTrialConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private YzfLendTrialConvert yzfLendTrialConvert;
    @Mock
    private Validator validator;
    @Mock
    private IAccountService accountServiceImpl;
    @Mock
    private UserInfoLocalService userInfoLocalService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private Configs configs;
    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, YzfSystemConstant.RouteName_Code);


        UserInfo userInfo = new UserInfo();
        userInfo.setUid("uid123456");
        when(userInfoLocalService, "getUserByCuidAndChannel", any(), any()).thenReturn(userInfo);

        AccountsResp account = new AccountsResp();
        account.setAvailableLimit(123);
        when(accountServiceImpl, "getAccount", any(), any()).thenReturn(account);

        Mockito.when(creditQueryService.creditQuery(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return JSON.parseObject("{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"TC0000202307181605001\",\"applyTime\":1724064517000,\"approvalTime\":1727250686000,\"expiryTime\":1729180800000,\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"dayFeeRate\":4.0E-4,\"feeRate\":0.0134,\"stage\":3},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0118,\"stage\":6},{\"annualFeeRate\":0.3599,\"dayFeeRate\":5.0E-4,\"feeRate\":0.0171,\"stage\":12}],\"identificationNo\":\"42010119820625381X\",\"lawId\":\"f303e8cb-7f96-464d-87ca-c18f65aff83e\",\"limit\":10000000,\"loanDayRate\":[4.0E-4,3.0E-4,5.0E-4],\"loanRate\":[0.2399,0.2399,0.3599],\"loanTerm\":[3,6,12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"uid\":\"c054f7e4-0be3-401c-9d68-2b87f31a00af\",\"userApplyPrimaryId\":41380,\"userId\":\"tcjr202307181538\"}", QueryCreditResponse.class);
                });

        Mockito.when(configs.getChannelParams())
                .thenAnswer(invocationOnMock -> {
                    JSONObject jsonObject = JSON.parseObject("{\"appOrderinfoShow\":false,\"appContractShow\":true,\"stageList\":[3,6,12],\"signPassword\":\"88070926\",\"accessBizFlowNo\":\"PF-20210715172333\",\"lendSource\":[\"API_TCJR\"],\"sceneCodes\":[\"APPLY_STEP\",\"LOAN_STEP\"],\"signCertName\":\"YZF-SIGN-SIT.p12\",\"withHoldResult\":\"/mapi/pfEntrance\",\"creditTemplate\":\"TCJR_APPLY\",\"creditResultNotify\":\"/mapi/pfEntrance\",\"contractUrl\":\"https://c.dev.lattebank.com/apiweb\",\"availableQuotaChangeNotify\":\"/mapi/pfEntrance\",\"supplier\":\"TC\",\"accessTypeList\":[\"LOCAL_WHITELIST\",\"AUDIT_CORE\"],\"lendProduct\":\"API_ASSET_SELF\",\"lendBackNotify\":\"/mapi/pfEntrance\",\"isNewContract\":true,\"cardSystemCode\":\"TCJR\",\"egressAlias\":\"egress_API_TCJR\",\"withHoldApply\":\"/mapi/pfEntrance\",\"productId\":\"yzfchannel\",\"applyChannel\":\"TCJR\",\"canPrepay\":1,\"signAlias\":\"conname\",\"downloadImgUri\":\"/mapi/pfEntrance\",\"supportBanks\":[\"A\",\"B\"],\"repayPlanNotify\":\"/mapi/pfEntrance\",\"switchApplyRoute\":\"Y\",\"loanCalcChangeNotify\":\"/mapi/pfEntrance\",\"bindCardBizFlowNo\":\"PF-20200724162134\",\"lendResultNotify\":\"/mapi/pfEntrance\",\"repayResultNotify\":\"/mapi/pfEntrance\",\"creditApplyBizFlowNo\":\"PF-20210628170540\",\"appBindCardShow\":true,\"appid\":\"4040\",\"channelName\":\"甜橙金融\",\"businessType\":[\"API_ASSET\"],\"cardFunction\":\"TCJR\",\"accessBizflowResult\":\"accessBizflowResult\",\"creditCoreTokenId\":\"f4a089cf-617e-42de-837e-a0c814e534fe\",\"merchantNo\":\"3178002070513786\"}");
                    Map<String, JSONObject> channelParams = new HashMap<>();
                    channelParams.put(YzfSystemConstant.RouteName_Code, jsonObject);
                    return channelParams;
                });

        yzfLendTrialConvert.convertorToRequest(JSONObject.parseObject("{\"amount\":100000,\"requestNo\":\"165234100985121864815\",\"stage\":12,\"userId\":\"73dc6a50fc237b0f045bae0ad74e985e\"}"));
        String resp = "{\"actualAmount\":300000,\"assetBank\":\"HTBANK\",\"bank\":\"HTBANK\",\"bankAreas\":[\"福建省/厦门市\",\"福建省/福州市\",\"福建市/泉州市\",\"福建其他城市\",\"以上都不是\"],\"customerIRR\":35.99000,\"rateDesc\":\"您的核批月利率为1.71%，每月等额本息还款。\",\"remark\":\"本金3000.0元，利息144.92元\",\"repayAmount\":361649,\"repayPlans\":[{\"amount\":30137,\"dueTime\":1729699200000,\"fee\":2200,\"periodNo\":1,\"principal\":24008,\"warrantyFee\":3929},{\"amount\":30137,\"dueTime\":1732377600000,\"fee\":2024,\"periodNo\":2,\"principal\":24184,\"warrantyFee\":3929},{\"amount\":30137,\"dueTime\":1734969600000,\"fee\":1847,\"periodNo\":3,\"principal\":24361,\"warrantyFee\":3929},{\"amount\":30137,\"dueTime\":1737648000000,\"fee\":1668,\"periodNo\":4,\"principal\":24540,\"warrantyFee\":3929},{\"amount\":30137,\"dueTime\":1740326400000,\"fee\":1488,\"periodNo\":5,\"principal\":24720,\"warrantyFee\":3929},{\"amount\":30137,\"dueTime\":1742745600000,\"fee\":1307,\"periodNo\":6,\"principal\":24901,\"warrantyFee\":3929},{\"amount\":30137,\"dueTime\":1745424000000,\"fee\":1124,\"periodNo\":7,\"principal\":25084,\"warrantyFee\":3929},{\"amount\":30137,\"dueTime\":1748016000000,\"fee\":940,\"periodNo\":8,\"principal\":25268,\"warrantyFee\":3929},{\"amount\":30137,\"dueTime\":1750694400000,\"fee\":755,\"periodNo\":9,\"principal\":25453,\"warrantyFee\":3929},{\"amount\":30137,\"dueTime\":1753286400000,\"fee\":568,\"periodNo\":10,\"principal\":25640,\"warrantyFee\":3929},{\"amount\":30137,\"dueTime\":1755964800000,\"fee\":380,\"periodNo\":11,\"principal\":25828,\"warrantyFee\":3929},{\"amount\":30142,\"dueTime\":1758643200000,\"fee\":191,\"periodNo\":12,\"principal\":26013,\"warrantyFee\":3938}],\"requestNo\":\"172725053659431847134\",\"result\":\"S\",\"userId\":\"tcjr202307181538\"}";
        LendTrialResp lendTrialResp = JSON.parseObject("{\"actualAnnualFeeRate\":0.3599,\"assetBank\":\"HTBANK\",\"capitalIRRPreposition\":0.0880000000,\"customerIRR\":35.99000,\"fee\":14492,\"feeRate\":0.0171,\"feeType\":\"MonthRate\",\"planResps\":[{\"amount\":30137,\"fee\":2200,\"period\":1,\"preferential\":0,\"principal\":24008,\"repaymentDate\":1729699200000,\"warrantyFee\":3929},{\"amount\":30137,\"fee\":2024,\"period\":2,\"preferential\":0,\"principal\":24184,\"repaymentDate\":1732377600000,\"warrantyFee\":3929},{\"amount\":30137,\"fee\":1847,\"period\":3,\"preferential\":0,\"principal\":24361,\"repaymentDate\":1734969600000,\"warrantyFee\":3929},{\"amount\":30137,\"fee\":1668,\"period\":4,\"preferential\":0,\"principal\":24540,\"repaymentDate\":1737648000000,\"warrantyFee\":3929},{\"amount\":30137,\"fee\":1488,\"period\":5,\"preferential\":0,\"principal\":24720,\"repaymentDate\":1740326400000,\"warrantyFee\":3929},{\"amount\":30137,\"fee\":1307,\"period\":6,\"preferential\":0,\"principal\":24901,\"repaymentDate\":1742745600000,\"warrantyFee\":3929},{\"amount\":30137,\"fee\":1124,\"period\":7,\"preferential\":0,\"principal\":25084,\"repaymentDate\":1745424000000,\"warrantyFee\":3929},{\"amount\":30137,\"fee\":940,\"period\":8,\"preferential\":0,\"principal\":25268,\"repaymentDate\":1748016000000,\"warrantyFee\":3929},{\"amount\":30137,\"fee\":755,\"period\":9,\"preferential\":0,\"principal\":25453,\"repaymentDate\":1750694400000,\"warrantyFee\":3929},{\"amount\":30137,\"fee\":568,\"period\":10,\"preferential\":0,\"principal\":25640,\"repaymentDate\":1753286400000,\"warrantyFee\":3929},{\"amount\":30137,\"fee\":380,\"period\":11,\"preferential\":0,\"principal\":25828,\"repaymentDate\":1755964800000,\"warrantyFee\":3929},{\"amount\":30142,\"fee\":191,\"period\":12,\"preferential\":0,\"principal\":26013,\"repaymentDate\":1758643200000,\"warrantyFee\":3938}],\"realAnnualFeeRate\":0.3599,\"totalFee\":14492,\"totalLendAmount\":300000,\"totalPrincipal\":300000,\"totalRepayAmount\":361649,\"totalStage\":12,\"totalWarrantyFee\":47157}", LendTrialResp.class);
        HttpReqContextLocal.getArgs().put("serviceData", lendTrialResp);
        yzfLendTrialConvert.convertToDto(JSON.parseObject(resp, LendTrialResponse.class));

        //公共异常处理
        yzfLendTrialConvert.exceptionConvert(new ServiceException());
        yzfLendTrialConvert.exceptionConvert(new BizException());

    }

}
