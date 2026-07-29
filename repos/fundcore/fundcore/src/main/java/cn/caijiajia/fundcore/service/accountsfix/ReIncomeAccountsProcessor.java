package cn.caijiajia.fundcore.service.accountsfix;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.ReIncomeAccountsReq;
import cn.caijiajia.bankgateway.common.resp.accountsfix.BaseAccountsFixResp;
import cn.caijiajia.fundcore.bo.afterloan.StandRepayDetailLogBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.accountsfix.biz.OldReIncomeAccountsProcessor;
import cn.caijiajia.fundcore.service.accountsfix.biz.StandReIncomeAccountsProcessor;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.FundStandardIncomeNotifyV2Service;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyServiceFactory;
import cn.caijiajia.fundcore.service.standard.afterloan.FundStandRepayDetailLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

/**
 * @desc ：冲销 账务修复
 * @auth ：majc
 * @date ：2024/3/4
 **/
@Slf4j
@Component
public class ReIncomeAccountsProcessor {

    @Autowired
    private OldReIncomeAccountsProcessor oldReIncomeAccountsProcessor;
    @Autowired
    private StandReIncomeAccountsProcessor standReIncomeAccountsProcessor;
    @Autowired
    private StageOrderService stageOrderService;


    @Transactional(rollbackFor = Exception.class)
    public BaseAccountsFixResp process(ReIncomeAccountsReq req) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(req.getStageOrderNo());
        IncomeNotify incomeNotify = new IncomeNotify();
        incomeNotify.setBank(stageOrder.getFund());
        incomeNotify.setUid(stageOrder.getUid());
        boolean ifStand = standReIncomeAccountsProcessor.ifSupport(stageOrder);
        if (ifStand) {
            return standReIncomeAccountsProcessor.reIncome(req, stageOrder);
        }
        return oldReIncomeAccountsProcessor.reIncome(req, stageOrder);


    }




}
