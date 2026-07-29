/*
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2019 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.channelcore.components.integration.loancore;


import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayStagePlanInfoBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayTrialBo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.resp.RepayIncomeOrderVo;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.loancore.common.req.RepayIncomeQueryReq;
import cn.caijiajia.loancore.common.req.TnqLoanQueryReq;
import cn.caijiajia.loancore.common.req.TnqLoanTermInfo;
import cn.caijiajia.loancore.common.resp.LoanItem;
import cn.caijiajia.loancore.common.resp.RepayIncomeQueryResp;
import cn.caijiajia.loancore.common.resp.TermItem;
import cn.caijiajia.loancore.common.resp.TnqLoanQueryResp;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.LoanClient;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.RepayClient;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 账务中心代理类
 */
@Service
@Slf4j
public class LoanCoreProxy {

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private RepayClient repayClient;

    @Autowired
    private LoanCoreConverter loanCoreConverter;

    /**
     * 获取订单信息
     *
     * @param repayTrialBo 还款试算业务对象
     */
    public void getOrdersInfo(RepayTrialBo repayTrialBo) {
        TnqLoanQueryResp tnqLoanQueryResp = loanClient.lentLoanQuery(loanCoreConverter.req2TnqLoanQuery(repayTrialBo));

        // 刷新订单信息
        List<RepayOrderInfoBo> repayOrderInfoBoList = loanCoreConverter.resp2RepayOrderInfoBoList(tnqLoanQueryResp.getLoanList());
        repayTrialBo.refreshRepayOrderInfo(repayOrderInfoBoList);
    }

    /**
     * 获取入账明细
     * @param bizSerial 业务流水号
     * @param uid 用户id
     * @return 入账明细
     */
    public List<RepayIncomeOrderVo> repayIncomeQuery(String bizSerial, String uid) {
        RepayIncomeQueryReq repayIncomeQueryReq = new RepayIncomeQueryReq();
        repayIncomeQueryReq.setUid(uid);
        repayIncomeQueryReq.setRepaySerialNo(bizSerial);
        RepayIncomeQueryResp repayIncomeQueryResp = repayClient.repayIncomeQuery(repayIncomeQueryReq);
        Checker.checkTrueThrowSeverException(repayIncomeQueryResp != null, ChannelBusinessErrorEnum.SERVICE_ERROR, "调用loancore查询入账明细错误");
        return  loanCoreConverter.getRepayIncomeLoanDetails(repayIncomeQueryResp.getRepayIncomeLoanDetails());
    }


    /**
     * 填充订单信息
     *
     * @param uid                  用户id
     * @param repayOrderInfoBoList 还款订单业务对象
     */
    public void fillOrdersInfo(String uid, List<RepayOrderInfoBo> repayOrderInfoBoList) {
        if (CollectionUtils.isEmpty(repayOrderInfoBoList)) {
            return;
        }
        // 查询订单信息
        final TnqLoanQueryReq tnqLoanQueryReq = loanCoreConverter.req2TnqLoanQuery(uid, repayOrderInfoBoList);
        TnqLoanQueryResp tnqLoanQueryResp = loanClient.lentLoanQuery(tnqLoanQueryReq);

        // 刷新订单信息
        Map<String, String> billNoMap = Maps.newHashMap();
        final List<LoanItem> loanList = tnqLoanQueryResp.getLoanList();
        for (LoanItem loanItem : loanList) {
            for (TermItem termItem : loanItem.getTermList()) {
                billNoMap.put(loanItem.getBillNo() + termItem.getTermNo(), termItem.getTermId());
            }
        }
        for (RepayOrderInfoBo repayOrderInfoBo : repayOrderInfoBoList) {
            final String orderNo = repayOrderInfoBo.getOrderNo();
            final List<RepayStagePlanInfoBo> stagePlanList = repayOrderInfoBo.getRepayStagePlanInfoBoList();
            if (CollectionUtils.isEmpty(stagePlanList)) {
                continue;
            }
            for (RepayStagePlanInfoBo repayStagePlanInfoBo : stagePlanList) {
                String stagePlanNo = billNoMap.get(orderNo + repayStagePlanInfoBo.getStageNo());
                repayStagePlanInfoBo.setStagePlanNo(stagePlanNo);
            }
        }
    }
}
