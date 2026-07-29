package cn.caijiajia.hbloandeal.service.sign.rpc;

import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReqV2;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.cardengine.common.req.ResumeBindDebitCardReq;
import cn.caijiajia.cardengine.common.req.SignStatusReq;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.cardengine.common.resp.ResumeBindDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.UserApplyInfo;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeShenCe;
import cn.caijiajia.hbloandeal.common.enums.VCodeScene;
import cn.caijiajia.hbloandeal.delegator.CardEngineFeignClient;
import cn.caijiajia.hbloandeal.lend.req.VcodeVerifyReq;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.card.impl.CardService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @Auther: zhaoyakun
 * @Date: 2019-05-17
 * @Description: RPC服务包装
 */
@Service("rpcServiceWrapper")
@Slf4j
public class RpcServiceWrapper {

    /**
     * 描述信息 来源信息
     */
    private static final String DESCRIBE = "hbloandeal_presign";

    /**
     * 应用名称（用于设置requestSource字段）
     */
    private static final String REQUEST_SOURCE = "hbloandeal";

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private CardEngineFeignClient cardEngineFeignClient;

    @Autowired
    private CardService cardService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Resource
    private CustomerSdkSupportService customerSdk;

    /**
     * 获取默认卡
     *
     * @param uid
     * @return
     */
    public DefaultDebitCardResp getDefaultCard(String uid) {
        DefaultDebitCardQueryReq req = DefaultDebitCardQueryReq.builder()
                .systemNo(SystemNoCode.HB)
                .bizType(BizTypeCode.BALANCE_TRANSFER)
                .assetBank(BankEnum.SELF)
                .build();
        req.setUid(uid);
        req.setRequestSource(REQUEST_SOURCE);
        DefaultDebitCardResp resp = null;
        try {
            if (switchConfigService.cardenegineOfflineSwitch()) {
                Map params = JSON.parseObject(JSON.toJSONString(req), Map.class);
                resp = signDebitCardFeignClient.fetchDefaultDebitCard(params);
            } else {
                resp = cardEngineFeignClient.fetchDefaultDebitCard(req);
            }
        } catch (Exception e) {
            log.warn("获取默认卡RPC接口异常", e);
        }
        return resp;
    }

    /**
     * 是否支持签约
     *
     * @param cardBankName 银行名称
     * @param cardNo       卡号
     * @param bank         资方
     * @return
     */
    public boolean isSupportSign(String cardBankName, String cardNo, String bank) {
        boolean support = false;
        try {
            CardBo cardBo = CardBo.builder().cardType(CardType.DEBIT).bankName(cardBankName).cardNo(cardNo).build();
            QuerySupportBankReqV2 querySupportBankReq = QuerySupportBankReqV2.builder()
                    .cardBos(Lists.newArrayList(cardBo))
                    .bankEnum(bank)
                    .build();
            QuerySupportBankResp querySupportBankResp = bankGatewayProxyService.querySupportBankV2(querySupportBankReq);
            if (querySupportBankResp != null && CollectionUtils.isNotEmpty(querySupportBankResp.getSupportBanks())) {
                support = querySupportBankResp.getSupportBanks().get(0).getIsSupport();
            }
        } catch (Exception e) {
            log.warn("检测是否支持签约接口异常", e);
        }
        return support;
    }

    /**
     * 是否签约
     *
     * @param uid    用户id
     * @param bank   资方
     * @param cardNo 卡号
     * @return
     */
    public boolean getSignStatus(String uid, String bank, String cardNo) {
        boolean signStatus = false;
        try {
            SignStatusReq req = new SignStatusReq(uid, bank, cardNo);
            if (switchConfigService.cardenegineOfflineSwitch()) {
                Map params = JSON.parseObject(JSON.toJSONString(req), Map.class);
                signStatus = signDebitCardFeignClient.signStatus(params);
            } else {
                signStatus = cardEngineFeignClient.signStatus(req);
            }
        } catch (Exception e) {
            log.warn("检测签约状态接口异常", e);
        }
        return signStatus;
    }

    /**
     * 获取卡信息
     *
     * @param cardId
     * @return
     */
    public CardWrapper getCardInfo(String cardId) {
        CardWrapper cardWrapper = null;
        try {
            // 客户中心sdk迁移
            cardWrapper = customerSdk.getCard(ParameterThreadLocal.getUid(), cardId);
        } catch (Exception e) {
            log.warn("获取卡信息异常", e);
        }
        return cardWrapper;
    }

    /**
     * 发送动码
     *
     * @param assetBank 资方
     * @param cardInfo  卡信息
     * @param userResp  用户信息
     * @return
     */
    public PreBindDebitCardResp sendCode(String assetBank, CardWrapper cardInfo, UserApplyInfo userResp, VCodeScene vCodeScene) {
        if (cardInfo == null || userResp == null) {
            return null;
        }
        CardVo card = cardInfo.getCard();
        PreBindDebitCardReq req = PreBindDebitCardReq.builder()
                .cardNo(card.getCardNo())
                .idNo(userResp.getIdentificationNo())
                .mobile(card.getMobile())
                .userName(userResp.getName())
                .assetBank(assetBank)
                .systemNo(SystemNoCode.HB)
//                .mustSendVCode(true)
                .describe(DESCRIBE)
                .build();
        req.setUid(userResp.getUid());
        req.setRequestSource(REQUEST_SOURCE);
        Map<String, Object> extend = Maps.newHashMap();
        if (vCodeScene != null) {
            extend.put("scene", vCodeScene.name());
        }
        req.setExtend(extend);

        PreBindDebitCardResp resp = null;
        try {
            resp = cardEngineFeignClient.preBindDebitCard(req);
        } catch (Exception e) {
            log.warn("发送动码异常", e);
        }
        return resp;
    }

    /**
     * 动码验证
     *
     * @param seqNo 动码编号
     * @param vcode 动码
     * @param uid   用户id
     * @return
     */
    public ResumeBindDebitCardResp verifyCode(String seqNo, String vcode, String uid) {
        ResumeBindDebitCardReq req = ResumeBindDebitCardReq.builder()
                .seqNo(seqNo)
                .vcode(vcode)
                .describe(DESCRIBE)
                .build();
        req.setUid(uid);
        req.setRequestSource(REQUEST_SOURCE);
        ResumeBindDebitCardResp resp = null;
        VcodeVerifyReq vcodeVerifyReq = new VcodeVerifyReq();
        BeanUtils.copyProperties(req, vcodeVerifyReq);
        try {
            resp = cardEngineFeignClient.resumeBindDebitCard(req);
            if (resp != null && resp.getStatus() == SignCardResultCode.FAILED) {
                log.warn("验证动码失败，响应为：{}", JSON.toJSONString(resp));
            }
        } catch (Exception e) {
            //神策埋点
            cardService.buildCodeVerifyShenCe(vcodeVerifyReq, true, e, null, VCodeShenCe.VCodeScene.VERIFIED);
            log.warn("验证动码请求异常", e);
        }
        return resp;
    }

}
