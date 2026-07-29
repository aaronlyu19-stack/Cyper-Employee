package cn.caijiajia.fundcore.service.fundcore.esign.push.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 众邦借款服务协议
 *
 * @Author wangjingyuan
 * @Date 2019-07-31 14:08
 * @Version 1.0
 **/
@Slf4j
@Service
public class DefaultBlankEsignService implements IESignMsgSendService {

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        EsignMsg esignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order == null ? lendForm.getUid() : order.getUid())
                .templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        esignMsg.setParam(buildEsignParam(lendTransBo));
        return esignMsg;
    }

    protected Map<String, Object> buildEsignParam(LendTransBo lendTransBo) {
        return new HashMap<>();
    }
}
