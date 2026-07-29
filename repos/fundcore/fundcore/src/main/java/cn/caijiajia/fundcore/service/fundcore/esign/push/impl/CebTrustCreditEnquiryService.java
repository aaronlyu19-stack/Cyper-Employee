package cn.caijiajia.fundcore.service.fundcore.esign.push.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * 光大信托个人征信查询授权书信息
 *
 * @Author wangjingyuan
 * @Date 2019-06-20 11:44
 * @Version 1.0
 **/
@Slf4j
@Service
public class CebTrustCreditEnquiryService implements IESignMsgSendService {

    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 生成ESign消息
     *
     * @param bankESignInfo
     * @param lendTransBo
     * @return
     */
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        Map<String, Object> params = Maps.newHashMap();
        Date bizDate = order.getBizDate() == null ? new Date() : order.getBizDate();
        params.put("signDate", DateUtils.dateToString(bizDate, DateStyle.YYYY_MM_DD_CN));
        return EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order.getUid())
                .param(params)
                .templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
    }
}
