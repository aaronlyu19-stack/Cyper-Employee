package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.cardengine.common.resp.ResumeBindDebitCardResp;
import cn.caijiajia.clientface.api.UserBehaviorService;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.lend.req.VcodeVerifyReq;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.behavior.BehaviorService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Mockito.doNothing;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/5/26 4:28 PM
 */
public class BehaviorServiceTest extends BaseMockTest {
    @InjectMocks
    private BehaviorService behaviorService;

    @Mock
    private UserBehaviorService userBehaviorService;

    @Test
    public void saveContractBehavior() {
        VcodeVerifyReq vcodeVerifyReq = new VcodeVerifyReq();
        vcodeVerifyReq.setScene("LEND");
        ResumeBindDebitCardResp resp = new ResumeBindDebitCardResp();
        resp.setStatus(SignCardResultCode.FAILED);
        doNothing().when(userBehaviorService).saveBehavior(Mockito.any());
        behaviorService.saveContractBehavior(vcodeVerifyReq, resp);
    }

    @Test
    public void saveContractBehaviorV2() {
        VcodeVerifyReq vcodeVerifyReq = new VcodeVerifyReq();
        vcodeVerifyReq.setScene("SIGN_DEBIT_CARD");
        ResumeBindDebitCardResp resp = new ResumeBindDebitCardResp();
        resp.setStatus(SignCardResultCode.FAILED);
        doNothing().when(userBehaviorService).saveBehavior(Mockito.any());
        behaviorService.saveContractBehavior(vcodeVerifyReq, resp);
    }

    @Test
    public void saveContractBehaviorV3() {
        VCodeSendInput vCodeSendInput = new VCodeSendInput();
        vCodeSendInput.setScene(VCodeSceneCode.LEND);
        PreBindDebitCardResp resp = new PreBindDebitCardResp();
        resp.setStatus(SignCardResultCode.FAILED);
        resp.setMessage("你好");
        doNothing().when(userBehaviorService).saveBehavior(Mockito.any());
        behaviorService.saveContractBehavior(vCodeSendInput, resp);
    }

    @Test
    public void saveContractBehaviorV4() {
        VCodeSendInput vCodeSendInput = new VCodeSendInput();
        vCodeSendInput.setScene(VCodeSceneCode.SIGN_DEBIT_CARD);
        vCodeSendInput.setCardNo("123");
        PreBindDebitCardResp resp = new PreBindDebitCardResp();
        resp.setStatus(SignCardResultCode.FAILED);
        resp.setMessage("你好");
        doNothing().when(userBehaviorService).saveBehavior(Mockito.any());
        behaviorService.saveContractBehavior(vCodeSendInput, resp);
    }

    @Test
    public void verifyCardPoint() {
        VCodeVerifyInput vCodeVerifyInput = new VCodeVerifyInput();
        vCodeVerifyInput.setCardPointProcess("1");
        vCodeVerifyInput.setCardPointScene("2");
        ResumeBindDebitCardResp resp = new ResumeBindDebitCardResp();
        resp.setStatus(SignCardResultCode.FAILED);
        behaviorService.verifyCardPoint(vCodeVerifyInput, resp);
    }

}
