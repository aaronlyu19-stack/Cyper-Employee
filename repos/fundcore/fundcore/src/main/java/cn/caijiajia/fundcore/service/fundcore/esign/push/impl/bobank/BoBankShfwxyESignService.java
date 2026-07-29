package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.bobank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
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
 * 数禾服务协议
 */
@Slf4j
@Service
public class BoBankShfwxyESignService implements IESignMsgSendService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendForm.getStageOrderNo());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());

        Map<String, Object> params = Maps.newHashMap();
        // 合同编号
        params.put("contractNoNew", StringUtils.replaceAll(lendForm.getBizSerial(), "-", ""));
        // 订单编号
        params.put("userName", userInfo.getName());
        // 订单编号
        params.put("userIdNo", userInfo.getIdentificationNo());
        // 订单编号
        params.put("userEmail", userInfo.getEmail());
        // 订单编号
        params.put("userMobile", userInfo.getMobile());
        // 合同签订时间
        params.put("signDay", new SimpleDateFormat("yyyy年MM月dd日").format(new Date()));
        eSignMsg.setParam(params);
        
        return eSignMsg;
    }

}
