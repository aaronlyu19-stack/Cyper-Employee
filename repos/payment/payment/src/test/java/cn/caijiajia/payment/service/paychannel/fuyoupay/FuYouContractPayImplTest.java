package cn.caijiajia.payment.service.paychannel.fuyoupay;

import cn.caijiajia.payment.base.PaymentBaseMockTest;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoBo;
import cn.caijiajia.payment.service.paychannel.fuyoupay.contractpay.FuYouContractPayImpl;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

public class FuYouContractPayImplTest extends PaymentBaseMockTest {

    @InjectMocks
    private FuYouContractPayImpl fuYouContractPayImpl;

    @Mock
    private ISignContractService signContractService;

    private UserPayForm buildUserPayForm() {
        String jsonString = toJsonString("mockData/userpay/UserPayForm.json");
        return JSONObject.parseObject(jsonString, UserPayForm.class);
    }

    @Test
    public void testIsSupportV2True() {
        UserPayForm userPayForm = buildUserPayForm();

        SignContractInfoBo signContractInfoBo = new SignContractInfoBo();
        Mockito.when(signContractService.getUidCardNoChannelStatus(userPayForm.getEntityTypeEnum(), Mockito.anyString(), Mockito.anyString(), Mockito.any(ThirdPartyChannel.class), Mockito.any(TransResultStatus.class))).thenReturn(signContractInfoBo);

        boolean supportContract = fuYouContractPayImpl.isSupportV2(userPayForm);

        Assert.assertTrue(supportContract);
    }

    @Test
    public void testIsSupportV2False() {
        UserPayForm userPayForm = buildUserPayForm();

        Mockito.when(signContractService.getUidCardNoChannelStatus(userPayForm.getEntityTypeEnum(), Mockito.anyString(), Mockito.anyString(), Mockito.any(ThirdPartyChannel.class), Mockito.any(TransResultStatus.class))).thenReturn(null);

        boolean supportContract = fuYouContractPayImpl.isSupportV2(userPayForm);

        Assert.assertFalse(supportContract);
    }
}
