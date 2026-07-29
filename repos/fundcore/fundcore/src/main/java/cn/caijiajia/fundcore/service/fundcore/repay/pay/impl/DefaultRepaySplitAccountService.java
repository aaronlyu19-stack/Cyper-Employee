package cn.caijiajia.fundcore.service.fundcore.repay.pay.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayCheckServiceV2;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepaySplitAccountService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@SupportBank(BankEnum.HRBBCF)
@Service
public class DefaultRepaySplitAccountService implements IRepaySplitAccountService {
    @Autowired
    private IRepayCheckServiceV2 repayCheckService;

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public List<Integer> repaySplitAmount(RepayReq repayReq) {
        Map<String, Integer> resultMap = repayCheckService.check(repayReq.getBank(), repayReq.getStagePlans());
        resultMap.put(RepayCheckEnum.SPLIT_ACCOUNT.name(), 1);
        List<Integer> bankAmount = Lists.newArrayList();
        bankAmount.add(getBankAmount(repayReq, resultMap));
        return bankAmount;
    }

    private Integer getBankAmount(RepayReq repayReq, Map<String, Integer> resultMap) {
        RepayTransBo repayTransBo = buildRepayTransBo(repayReq, resultMap);
        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
        if (repayTrialResp != null && repayTrialResp.getStatus() == StatusEnum.SUCCESS) {
            Integer bankAmount = MoneyUtil.yuan2Fen(repayTrialResp.getTrialAmount());
            if (bankAmount <= repayReq.getRepayTotal()) {
                return bankAmount;
            }
            log.warn("资方的分账金额：{}, 用户的还款金额：{}", String.valueOf(bankAmount), String.valueOf(repayReq.getRepayTotal()));
            throw CommonExceptionFactory.bankAmountGtRepayAmountException;
        }
        log.warn("还款试算返回异常, repayTrialResp:{}", JSONObject.toJSONString(repayTrialResp));
        throw CommonExceptionFactory.systemException;
    }

    private RepayTransBo buildRepayTransBo(RepayReq repayReq, Map<String, Integer> resultMap) {
        String orderNo = repayReq.getStagePlans().get(0).getStageOrderNo();
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                .orderNo(orderNo)
                .repayReq(RepayReq.builder().stagePlans(repayReq.getStagePlans()).uid(repayReq.getUid()).orderNo(orderNo).repayTotal(repayReq.getRepayTotal()).build())
                .resultMap(resultMap)
                .dataJson(new JSONObject())
                .build();
        JSONObject obtainData = obtainDataService.obtainDate(repayTransBo.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo);
        repayTransBo.setDataJson(obtainData);
        return repayTransBo;
    }
}
