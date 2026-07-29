/*
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2019 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.channelcore.components.integration.repayengine;


import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayTrialOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayResultBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayTrialBo;
import cn.caijiajia.channelcore.components.service.repay.RepayResultBoConvert;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.channelcore.vo.DeductBillVo;
import cn.caijiajia.feignclient.api.CardInfoApiFeignclient;
import cn.caijiajia.feignclient.api.RepayApplyApiFeignClient;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.repayengine.common.api.req.CreateCardReq;
import cn.caijiajia.repayengine.common.api.req.RepaySubmitReq;
import cn.caijiajia.repayengine.common.api.req.RepayTrialApiReq;
import cn.caijiajia.repayengine.common.api.resp.CreateCardResp;
import cn.caijiajia.repayengine.common.api.resp.RepayResultResp;
import cn.caijiajia.repayengine.common.api.resp.RepaySubmitResp;
import cn.caijiajia.repayengine.common.api.resp.RepayTrialApiResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 还款引擎代理类
 */
@Service
@Slf4j
public class RepayEngineProxy {

    @Autowired
    private CardInfoApiFeignclient cardInfoApiFeignclient;

    @Autowired
    private RepayEngineConverter repayEngineConverter;

    @Autowired
    private RepayApplyApiFeignClient repayApplyApiFeignClient;

    @Autowired
    private RepayResultBoConvert repayResultBoConvert;

    /**
     * 绑卡
     *
     * @param userCardInfoBo 卡信息
     */
    public void bindCard(UserCardInfoBo userCardInfoBo) {
        try {
            CreateCardReq createCardReq = repayEngineConverter.req2CreateCard(userCardInfoBo);
            CreateCardResp createCardResp = cardInfoApiFeignclient.createCard(createCardReq);
            userCardInfoBo.setCardId(createCardResp.getCardId());
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            throw Checker.newSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, e.getMessage(), e);
        }
    }

    public void repayTrial(RepayTrialBo repayTrialBo) {
        try {
            RepayTrialApiReq repayTrialApiReq = repayEngineConverter.req2RepayTrialApiIgnoreRepayAmount(repayTrialBo);
            RepayTrialApiResp repayTrialApiResp = repayApplyApiFeignClient.repayTrialV3(repayTrialApiReq);
            // 试算结果-订单信息
            List<RepayTrialOrderInfoBo> repayTrialOrderInfoBos = repayEngineConverter.resp2RepayTrialOrderInfoBoList(repayTrialApiResp.getTrialOrderList());
            repayTrialBo.refreshRepayTrialResultInfo(repayTrialOrderInfoBos, repayTrialApiResp.getRepayAmount());
        } catch (Exception e) {
            throw Checker.newSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, "试算异常", e);
        }

    }

    /**
     * 申请还款
     *
     * @param repayApplyBo 申请信息
     * @param repayTrialBo 试算信息
     * @return 还款结果
     */
    public RepayResultBo repayApply(RepayApplyBo repayApplyBo, RepayTrialBo repayTrialBo) {
        // 还款提交请求参数组装
        RepaySubmitReq repaySubmitReq = repayEngineConverter.convertRepaySubmitReq(repayApplyBo, repayTrialBo);

        RepaySubmitResp repaySubmitResp = repayApplyApiFeignClient.repayApplySubmit(repaySubmitReq);

        RepayResultBo repayResultBo = repayResultBoConvert.bo2RepayResultBo(repayApplyBo);
        String errorCode = repaySubmitResp.getCode();
        RepayOrderStatusEnum repayOrderStatusEnum = repayEngineConverter.resp2RepayOrderStatusEnum(repaySubmitResp.getRepayStatus(), errorCode);
        repayResultBo.refreshRepayResult(repayOrderStatusEnum, null, errorCode, repaySubmitResp.getDesc());
        return repayResultBo;
    }

    public void repayResult(RepayResultBo repayResultBo) {
        RepayResultResp repayResultResp = repayApplyApiFeignClient.applyResult(repayResultBo.getBizSerial());

        Integer code = repayResultResp.getCode();
        RepayOrderStatusEnum repayOrderStatusEnum = repayEngineConverter.resp2RepayOrderStatusEnum(repayResultResp.getRepayStatus(), String.valueOf(code));
        repayResultBo.refreshRepayResult(repayOrderStatusEnum, repayResultResp.getSuccessAmount(), String.valueOf(code), repayResultResp.getMessage());
    }

    /**
     * 获取扣款流水号
     *
     * @param bizSerial 流水号
     * @return 扣款信息
     */
    public DeductBillVo getDeductBillNo(String bizSerial) {
        RepayResultResp repayResultResp = repayApplyApiFeignClient.applyResult(bizSerial);
        if (repayResultResp != null && CollectionUtil.isNotEmpty(repayResultResp.getDeductBillList())) {
            RepayResultResp.DeductBillVo deductBillVo = repayResultResp.getDeductBillList().stream().findFirst().orElse(null);
            if(deductBillVo != null) {
                DeductBillVo deductBillInfo = new DeductBillVo();
                deductBillInfo.setDeductBillNo(deductBillVo.getDeductBillNo());
                deductBillInfo.setChannelSerial(deductBillVo.getChannelSerial());
                deductBillInfo.setDedcutChannel(deductBillVo.getDedcutChannel());
                return deductBillInfo;
            }
        }
        return null;
    }

}