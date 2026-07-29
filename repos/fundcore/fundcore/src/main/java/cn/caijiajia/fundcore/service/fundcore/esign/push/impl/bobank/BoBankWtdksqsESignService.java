package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.bobank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 委托代扣授权书
 */
@Slf4j
@Service
public class BoBankWtdksqsESignService implements IESignMsgSendService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private ObtainCardService obtainCardService;

    /**
     * 封装ESign消息
     *
     * @param bankESignInfo
     * @return
     */
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());

        // 模版参数
        Map<String, Object> params = Maps.newHashMap();

        // 借款人姓名
        params.put("userName", userInfo.getName());
        // 二代身份证号
        params.put("userIdNo", userInfo.getIdentificationNo());
        // 借款人手机号
        params.put("userMobile", userInfo.getMobile());
        // 借款日
        String now = new SimpleDateFormat("yyyy年MM月dd日").format(new Date());
        params.put("signDay", now);
        // 对应的借款合同编号
        params.put("contractNoNew", StringUtils.replaceAll(lendForm.getBizSerial(), "-", ""));
        // 还款卡
        CardVo creditCardVo = obtainCardService.getCardInfo(lendForm.getDebitCardNo());
        // 还款卡账号
        params.put("lendCardNo", creditCardVo.getCardNo());
        // 还款卡开户银行名称
        params.put("bankName", creditCardVo.getBankName());

        eSignMsg.setParam(params);

        return eSignMsg;
    }

}
