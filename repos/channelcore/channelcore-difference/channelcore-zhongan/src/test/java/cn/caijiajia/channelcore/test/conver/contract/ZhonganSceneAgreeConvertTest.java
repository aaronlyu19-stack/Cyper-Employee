package cn.caijiajia.channelcore.test.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.zhongan.conver.contract.ZhonganSceneAgreeConvert;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ZhonganSceneAgreeConvertTest extends PowerMockBaseTest {
    @InjectMocks
    private ZhonganSceneAgreeConvert zhonganSceneAgreeConvert;

    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private IUserService userService;

    @Test
    public void convertorToRequest() {
        zhonganSceneAgreeConvert.convertorToRequest(JSONObject.parseObject("{\"apiName\":\"sceneAgree\",\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 17:21:28\",\"outerCreditApplyNo\":\"HB202205261605510470046965\",\"reqNo\":\"70996ea0-fcc4-49b4-aa83-004e4d632a07\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_210877571\",\"scene\":\"credit\"}"));
    }

    @Test
    public void convertorToRequest01() throws Exception{

        LendOrder lendOrder = new LendOrder();
        when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);

        zhonganSceneAgreeConvert.convertorToRequest(JSONObject.parseObject("{\"apiName\":\"sceneAgree\",\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 17:21:28\",\"outerCreditApplyNo\":\"HB202205261605510470046965\",\"reqNo\":\"70996ea0-fcc4-49b4-aa83-004e4d632a07\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_210877571\",\"scene\":\"loanSuccess\"}"));

    }

    @Test
    public void convertToDto() {
        zhonganSceneAgreeConvert.convertToDto(JSONObject.parseObject("{\"sceneAgreementDtos\":[{\"sceneAgreement\":{\"isDefaultSelect\":0,\"isShowSelect\":0,\"agreementList\":[{\"forcePopup\":0,\"code\":\"XISHANG.rlxxcjsqs\",\"title\":\"无锡锡商银行人脸信息采集授权书\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/3097?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\"},{\"forcePopup\":0,\"code\":\"API_HBJKXXJSFWXY\",\"title\":\"还呗借款信息及技术服务协议\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/2428?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\"},{\"forcePopup\":1,\"code\":\"htyh_grxfdkht\",\"title\":\"华通银行个人消费贷款合同\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/2460?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\",\"popupTime\":5},{\"forcePopup\":1,\"code\":\"htyh_gezxsqs\",\"title\":\"华通银行个人征信授权书\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/2161?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\",\"popupTime\":5},{\"forcePopup\":1,\"code\":\"htyh_grwtdbht\",\"title\":\"华通银行委托担保合同\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/3188?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\",\"popupTime\":5},{\"forcePopup\":1,\"code\":\"htyh_grxxcxsysqs\",\"title\":\"华通银行个人信息查询及使用授权书\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/1984?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\",\"popupTime\":5},{\"forcePopup\":0,\"code\":\"XISHANG.wtdbht\",\"title\":\"锡商银行个人委托担保合同\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/3065?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\"},{\"forcePopup\":0,\"code\":\"XISHANG.grjkht\",\"title\":\"锡商银行个人借款合同\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/2995?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\"},{\"forcePopup\":0,\"code\":\"XISHANG.grxxsysqs\",\"title\":\"锡商银行个人信息使用授权书\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/2933?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\"},{\"forcePopup\":0,\"code\":\"XISHANG.grzxsqs\",\"title\":\"锡商银行个人征信授权书\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/2932?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\"},{\"forcePopup\":0,\"code\":\"XISHANG.kjzfxy\",\"title\":\"锡商银行快捷支付协议\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/2931?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\"},{\"forcePopup\":0,\"code\":\"XISHANG.wtkkxy\",\"title\":\"锡商银行委托扣款协议\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/2930?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\"},{\"forcePopup\":0,\"code\":\"XISHANG.ydydbh\",\"title\":\"锡商银行一对一担保函\",\"url\":\"https://c.lattebank.com/channelcore/contract/ZAXD/content/2926?userId=DLJD_DL-ZAXD001_210675445&orderNo=&r_c=api\"}],\"scene\":\"LEND\"}}]}",SceneAgreeResponse.class));
    }

    @Test
    public void exceptionConvert() {
        zhonganSceneAgreeConvert.exceptionConvert(new Exception());
    }
}