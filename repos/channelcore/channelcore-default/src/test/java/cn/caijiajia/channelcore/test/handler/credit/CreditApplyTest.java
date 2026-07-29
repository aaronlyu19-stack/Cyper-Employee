package cn.caijiajia.channelcore.test.handler.credit;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.difference.defaults.handle.credit.CreditApplyHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditApplyService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 11:45:38
 */
@Ignore
public class CreditApplyTest extends PowerMockBaseTest {
    @InjectMocks
    private CreditApplyHandlerService creditApplyHandlerService;

    @Mock
    private ICreditApplyService iCreditApplyService;
    @Test
    public void handle() throws Exception {
        HttpReqContextLocal.creation();
        when(iCreditApplyService, "creditApply" ,any(),any(),any()).thenReturn(new ApplyResp());
        when(iCreditApplyService, "startCreditApplyBizFlow" ,any(),any(),any()).thenReturn(new BizflowResp());
        when(iCreditApplyService, "hasApiCredit" ,any()).thenReturn(true);
        creditApplyHandlerService.handle(new CreditApplyRequest());
    }

    @Test
    public void verifyParameter() throws Exception {
        HttpReqContextLocal.creation();
        String request = "{\"applyNo\":\"dxmtest202309151518001\",\"channel\":\"DXM\",\"contactInfoBO\":{\"closeMobile\":\"13765135688\",\"closeName\":\"张三\",\"commonMobile\":\"13765135687\",\"commonName\":\"张四\",\"contactMobileList\":[\"13765135688\",\"13765135687\"],\"contactNameFst\":\"张三\",\"contactNameList\":[\"张三\",\"张四\"],\"contactNameSec\":\"张四\",\"contactNbrFst\":\"13765135688\",\"contactNbrSec\":\"13765135687\",\"contactRelFst\":\"配偶\",\"contactRelSec\":\"01\"},\"cuid\":\"202309151518001\",\"deviceInfoBO\":{\"clientIp\":\"10.185.67.54\",\"imei\":\"789229043557578\",\"imsi\":\"863218053544983\",\"osType\":\"ANDROID\"},\"extendData\":{\"originRequest\":{\"data\":{\"bizMsg\":{\"expanding\":{\"livingPhoto\":\"A211428A01EE05E33F9A01105B2E6933\",\"nationalityF\":\"CHN\",\"customerCompanyName\":\"度小满科技有限公司\",\"walletUserAgent\":\"BaiduWallet-10.2.3.1-Android-walletapppro_1080_2264_PBCM30-PBCM30_29_10_7.9.0_790\",\"currWifiFinger\":\"{\\\"mac\\\":\\\"00:11:22:33:44:55\\\",\\\"rssi\\\":\\\"\\\",\\\"ssid\\\":\\\"TP-LINK_111\\\"}\",\"userOcrSignDateNew\":\"20110405\",\"latitude\":\"30.019109\",\"userOcrAddressNew\":\"江苏省宿迁市***花园南（身份证）\",\"userOcrSignOrgNew\":\"南京市公安局江宁分局（身份证）\",\"imsi\":\"863218053544983\",\"ocrExpdate\":\"长期\",\"dcOCREthnicity\":\"汉\",\"unionLoanUsed\":\"01\",\"sexF\":\"1\",\"certTypeF\":\"身份证\",\"wifiFinger\":\"[{\\\"mac\\\":\\\"00:11:22:33:44:55\\\",\\\"rssi\\\":\\\"\\\",\\\"ssid\\\":\\\"TP-LINK_111deviceId\\\"},{\\\"mac\\\":\\\"11:22:33:44:55:66\\\",\\\"rssi\\\":\\\"\\\",\\\"ssid\\\":\\\"TP-LINK_112\\\"}]\",\"idpicture1\":\"BAC9BC0D10CEFA709339953A0D4C2189\",\"companyDetailAddress\":\"湖南省-长沙市-雨花区时代阳***09（公司）\",\"localIp\":\"10.185.67.54\",\"userSecondContactName\":\"张四\",\"idpicture0\":\"4A4C0FB91E3CFD550FC421642F302FDD\",\"longitude\":\"121.087764\",\"userHomeAddress\":\"江苏省宿迁市***花园南（现居住）\",\"contactName\":\"张三\",\"ifInLangQiao\":\"1\",\"userSecondContactRelation\":\"01\",\"contactRalation\":\"配偶\",\"userSecondContactPhone\":\"13765135687\",\"isBreak\":\"01\",\"imei\":\"789229043557578\",\"contactPhone\":\"13765135688\"},\"sessionId\":\"7fa974a3-1e3e-40ce-9925-90cbf9ff00fb\",\"transactionId\":\"dxmtest202309151518001\",\"basicInfo\":{\"prcid\":\"420323200510302016\",\"phone\":\"18763135692\",\"customerId\":\"202309151518001\",\"name\":\"赵昆\",\"bankcard\":\"622***69\"}},\"reqSn\":\"11111\",\"timestamp\":\"22222\"},\"profile\":\"test\"}},\"faceInfoBO\":{\"facePhoto\":{\"filePath\":\"A211428A01EE05E33F9A01105B2E6933\"},\"supplier\":\"TC\"},\"identificationInfoBO\":{\"idCardBack\":{\"filePath\":\"BAC9BC0D10CEFA709339953A0D4C2189\"},\"idCardFront\":{\"filePath\":\"4A4C0FB91E3CFD550FC421642F302FDD\"},\"identificationAddress\":\"江苏省宿迁市***花园南（身份证）\",\"identificationNo\":\"420323200510302016\",\"issueGroup\":\"南京市公安局江宁分局（身份证）\",\"name\":\"赵昆\",\"nation\":\"汉\",\"validDate\":\"2011.04.05 - 2099.12.31\"},\"lawId\":\"f644e213-caad-450c-b2e5-8e07e39bba91\",\"lbsInfoBO\":{\"detailAddress\":\"江苏省宿迁市***花园南（现居住）\",\"ip\":\"10.185.67.54\",\"meridian\":\"121.087764\",\"parallel\":\"30.019109\"},\"userBaseInfoBO\":{\"auditMobile\":\"18763135692\",\"companyName\":\"度小满科技有限公司\",\"identificationNo\":\"420323200510302016\",\"mobile\":\"18763135692\",\"name\":\"赵昆\",\"sex\":\"男\"},\"userId\":\"202309151518001\"}";
        CreditApplyRequest creditRequest = JSON.parseObject(request, CreditApplyRequest.class);
        creditApplyHandlerService.verifyParameter(creditRequest);
    }
}

