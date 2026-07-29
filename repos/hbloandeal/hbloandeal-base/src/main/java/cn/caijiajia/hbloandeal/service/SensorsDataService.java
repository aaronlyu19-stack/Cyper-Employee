package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.common.msg.LendExceptionMsg;
import cn.caijiajia.hbloandeal.lend.req.LendExitReq;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.VipLendTrialSchemeReq;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.ConfirmLendV3Req;
import cn.caijiajia.hbloandeal.lend.v3.SecurityLendReq;
import cn.caijiajia.hbloandeal.lend.v4.LendT0Req;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 神策监控服务
 *
 * @author gyk
 * @date 2021/07/07
 */
@Service
@Slf4j
public class SensorsDataService {

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private CacheService originalCacheService;

    @Autowired
    private LogMonitorService logMonitorService;


    public void sendVcodeMsg(String jsonString, LendExceptionMsg lendExceptionMsg, String uid) {
        VcodeSendV2Req vcodeSendV2Req = JSONObject.parseObject(jsonString, VcodeSendV2Req.class);
        String loanLifeToken = vcodeSendV2Req.getLoanLifeToken();
        lendExceptionMsg.setAssetsType(logMonitorService.getAccountType(loanLifeToken, uid));
    }

    public void sendConfirmLendMsg(String jsonString, LendExceptionMsg lendExceptionMsg, String uid) {
        //第四步借款提交会多次调用，在清楚缓存前做了业务类型缓存
        String accountType = cacheService.getConfirmLendCacheAccountType(uid);
        if (StringUtils.isEmpty(accountType)) {
            ConfirmLendV2Req confirmLendV2Req = JSONObject.parseObject(jsonString, ConfirmLendV2Req.class);
            String loanLifeToken = confirmLendV2Req.getLoanLifeToken();
            if(originalCacheService.get(loanLifeToken) == null){
                return;
            }
            lendExceptionMsg.setAssetsType(logMonitorService.getAccountType(loanLifeToken, uid));
        }
        lendExceptionMsg.setAssetsType(accountType);
    }

    public void sendPreLendMsg(String jsonString, LendExceptionMsg lendExceptionMsg, String uid) {
        PreLendV2Req preLendV2Req = JSONObject.parseObject(jsonString, PreLendV2Req.class);
        String loanLifeToken = preLendV2Req.getLoanLifeToken();
        String accountType = logMonitorService.getAccountType(loanLifeToken, uid);
        lendExceptionMsg.setAssetsType(accountType);
    }

    public void sendTrialSchemeMsg(String jsonString, LendExceptionMsg lendExceptionMsg, String uid) {
        TrialSchemeV2Req trialSchemeV2Req = JSONObject.parseObject(jsonString, TrialSchemeV2Req.class);
        String loanLifeToken = trialSchemeV2Req.getLoanLifeToken();
        String accountType = logMonitorService.getAccountType(loanLifeToken, uid);
        lendExceptionMsg.setAssetsType(accountType);
    }

    public void sendTryLendMsg(String jsonString, LendExceptionMsg lendExceptionMsg, String uid) {
        TryLendV2Req tryLendV2Req = JSONObject.parseObject(jsonString, TryLendV2Req.class);
        String accountType = tryLendV2Req.getAccountType();
        if (accountType != null) {
            lendExceptionMsg.setAssetsType(accountType);
        } else {
            //借款第一步被风险阻断时返回值tryLendV2Resp中是没有lendInfo数据的
            accountType = cacheService.getTryLendCacheAccountType(uid);
            lendExceptionMsg.setAssetsType(accountType);
        }
    }

    public void sendSecurityLendMsg(String jsonString, LendExceptionMsg lendExceptionMsg, String uid) {
        SecurityLendReq securityLendReq = JSONObject.parseObject(jsonString, SecurityLendReq.class);
        String loanLifeToken = securityLendReq.getLoanLifeToken();//TODO 预借款不可从缓存中获取
        String accountType = logMonitorService.getAccountType(loanLifeToken, uid);
        lendExceptionMsg.setAssetsType(accountType);
    }

    public void sendConfirmLendV3Msg(String jsonString, LendExceptionMsg lendExceptionMsg, String uid) {
        ConfirmLendV3Req confirmLendV3Req = JSONObject.parseObject(jsonString, ConfirmLendV3Req.class);
        String loanLifeToken = confirmLendV3Req.getLoanLifeToken();
        String accountType = logMonitorService.getAccountType(loanLifeToken, uid);
        lendExceptionMsg.setAssetsType(accountType);
    }

    public void sendExitMsg(String jsonString, LendExceptionMsg lendExceptionMsg, String uid) {
        LendExitReq lendExitReq = JSONObject.parseObject(jsonString, LendExitReq.class);
        String loanLifeToken = lendExitReq.getLoanLifeToken();
        String accountType = logMonitorService.getAccountType(loanLifeToken, uid);
        lendExceptionMsg.setAssetsType(accountType);
    }

    public void sendLendVipTrialSchemeMsg(String jsonString, LendExceptionMsg lendExceptionMsg, String uid) {
        VipLendTrialSchemeReq vipLendTrialSchemeReq = JSONObject.parseObject(jsonString, VipLendTrialSchemeReq.class);
        String loanLifeToken = vipLendTrialSchemeReq.getLoanLifeToken();
        String accountType = logMonitorService.getAccountType(loanLifeToken, uid);
        lendExceptionMsg.setAssetsType(accountType);
    }

    public void sendLendT0Msg(String jsonString, LendExceptionMsg lendExceptionMsg, String uid) {
        LendT0Req lendT0Req = JSONObject.parseObject(jsonString, LendT0Req.class);
        if (StringUtils.isNotEmpty(lendT0Req.getAccountType())){
            lendExceptionMsg.setAssetsType(lendT0Req.getAccountType());
        }else {
            lendExceptionMsg.setAssetsType(cacheService.queryLendToAccountType(uid));
        }
    }
}