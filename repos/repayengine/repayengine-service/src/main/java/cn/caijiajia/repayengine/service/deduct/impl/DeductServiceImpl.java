package cn.caijiajia.repayengine.service.deduct.impl;

import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.performer.IRepayPerformer;
import cn.caijiajia.repayengine.service.performer.impl.*;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

/**
 * 用于bizFlow流程
 *
 * @author liMingLiang
 * @date 2018/12/5
 */
@Slf4j
@Service
public class DeductServiceImpl implements DeductService {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private IRepayDataService repayDataService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Autowired
    private BankGateWayRepayPerformerImpl bankGateWayRepayPerformer;
    @Autowired
    private BankGateWayBafflePerformerImpl bankGateWayBafflePerformer;

    @Autowired
    private PaymentRepayPerformerImpl paymentRepayPerformer;

    @Autowired
    private OverPayRepayPerformerImpl overPayRepayPerformer;

    @Autowired
    private AoOfflinePayRepayPerformerImpl aoOfflinePayRepayPerformer;

    @Autowired
    private AOOfflinePaySuccessPerformerImpl aoOfflinePaySuccessPerformer;

    @Autowired
    private WeChatRepayPerformerImpl weChatRepayPerformer;

    @Autowired
    private ThirdPayRepayPerformerImpl thirdPayRepayPerformer;

    @Autowired
    private CouponRepayPerformerImpl couponRepayPerformer;
    @Autowired
    private ZhongYuanRepayPerformer zhongYuanRepayPerformer;
    @Autowired
    private FundOfflinePayRepayPerformer fundOfflinePayRepayPerformer;


    /**
     * 执行扣款任务
     */
    @Override
    public void doDeducting(BaseDeductBill deductBill) {
        RepayQueryResult result = null;
        IRepayPerformer repayPerformer = fetchRepayPerformer(deductBill);
        try {
            result = repayPerformer.doRepay(deductBill);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("还款接口调用出现异常", deductBill));
        } finally {
            deductBill.fetchExtInfo().setStageOrderWrapperList(null);
        }
        deductBill.setDeductStatus(DeductStatus.DEDUCTING);
        deductBillService.updateStatusAndExtInfo(deductBill.getDeductBillNo()
                , DeductStatus.DEDUCTING, deductBill.getDeductBillExtInfo(),
                CommonConst.REPAY_ENGINE);
        dealQueryDeductResult(deductBill, result);
    }

    @Override
    public void doMutilOrderDeduct(BaseDeductBill deductBill, RepaymentBillHandleForDcp repaymentBillHandleForDcp) {
        RepayQueryResult result = null;
        try {
            result = bankGateWayRepayPerformer.doMultiRepay(deductBill,repaymentBillHandleForDcp);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("还款接口调用出现异常", deductBill));
        } finally {
            deductBill.fetchExtInfo().setStageOrderWrapperList(null);
        }
        deductBill.setDeductStatus(DeductStatus.DEDUCTING);
        deductBillService.updateStatusAndExtInfo(deductBill.getDeductBillNo()
                , DeductStatus.DEDUCTING, deductBill.getDeductBillExtInfo(),
                CommonConst.REPAY_ENGINE);
        dealQueryDeductResult(deductBill, result);
    }

    /**
     * 查询扣款结果
     */
    @Override
    public void doQueryDeductResult(BaseDeductBill deductBill) {
        RepayQueryResult result;
        try {
            result = fetchRepayPerformer(deductBill).doQuery(deductBill);
        } finally {
            deductBill.fetchExtInfo().setStageOrderWrapperList(null);
        }
        dealQueryDeductResult(deductBill, result);
    }


    private void dealQueryDeductResult(BaseDeductBill deductBill, RepayQueryResult result) {
        if (result == null) {
            return;
        }
        refreshDeductBill(deductBill, result);
        // 数据库更新成功扣款金额及扣款状态
        if (deductBill.getDeductStatus() == DeductStatus.DEDUCT_FAILED || deductBill.getDeductStatus() == DeductStatus.DEDUCT_SUCCESS) {
            DeductBillExtInfo extInfo = deductBill.fetchExtInfo();
            extInfo.setDeductEndedAt(LocalDateTime.now());
            extInfo.setTransChannelApplyTime(result.getDeductBillExtInfo().getTransChannelApplyTime());
            extInfo.setTransChannelFinalTime(result.getDeductBillExtInfo().getTransChannelFinalTime());
            deductBill.setDeductBillExtInfo(extInfo);
            deductBillService.updateSuccessAmountAndStatusAndExtInfo(deductBill.getDeductBillNo(), deductBill.getDeductAmount(), deductBill.getRealDeductAmount(), deductBill.getDeductStatus(), deductBill.fetchExtInfo());
        }
    }





    private IRepayPerformer fetchRepayPerformer(BaseDeductBill deductBill) {
        PayChannel payChannel = deductBill.getPayChannel();
        if (PayType.isSuccessRecharge(deductBill.getPayType())) {
            return zhongYuanRepayPerformer;
        }
        if (payChannel == PayChannel.DOCKING || payChannel == PayChannel.GUARANTEE) {
            if (deductBill.getPayType() == PayType.FUND_OFFLINE_PAY) {
                return fundOfflinePayRepayPerformer;
            }
            return bankGateWayRepayPerformer;
        }
        if (payChannel == PayChannel.ACCOUNT_BALANCE) {
            return overPayRepayPerformer;
        }
        if (payChannel == PayChannel.COUPON) {
            return couponRepayPerformer;
        }
        if (payChannel == PayChannel.DOCKING_OFFLINE) {
            return bankGateWayBafflePerformer;
        }
        if (payChannel == PayChannel.PARTNER) {
            return paymentRepayPerformer;
        }
        if (payChannel == PayChannel.PAYMENT) {
            if (deductBill.getPayType() == PayType.WECHAT_PAY) {
                return weChatRepayPerformer;
            }
            if (deductBill.getPayType() == PayType.ALIPAY_SDK) {
                return thirdPayRepayPerformer;
            }
            if (deductBill.getPayType() == PayType.OVER_PAY) {
                return overPayRepayPerformer;
            }
            if (deductBill.getPayType() == PayType.COUPON_PAY || deductBill.getPayType() == PayType.DEDUCT_PAY) {
                return couponRepayPerformer;
            }
            if (deductBill.getPayType() == PayType.DEBIT_CARD || deductBill.getPayType() == PayType.ALIPAY_API) {
                return paymentRepayPerformer;
            }
            if (deductBill.getPayType() == PayType.AO_OFFLINE_PAY) {
                if(configFunctions.getAOOfflineRepaySuccessConf()){
                    return aoOfflinePaySuccessPerformer;
                }
                return aoOfflinePayRepayPerformer;
            }
        }
        throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_PERFORMER_NOT_FOUND, deductBill.getDeductBillNo());
    }

    /**
     * 将扣款结果信息均更新至deductBill中
     */
    private void refreshDeductBill(BaseDeductBill deductBill, RepayQueryResult result) {
        consumeExtInfo(deductBill, result);
        RepayQueryResult.RepayResult resultResult = result.getResult();
        if (resultResult == RepayQueryResult.RepayResult.SUCCESS) {
            deductBill.setRealDeductAmount(getSuccessAmt(deductBill.getDeductAmount(),result.getRepaySuccessAmount()));
            deductBill.setDeductStatus(DeductStatus.DEDUCT_SUCCESS);
        }
        if (resultResult == RepayQueryResult.RepayResult.FAILED) {
            deductBill.setRealDeductAmount(0);
            deductBill.setDeductStatus(DeductStatus.DEDUCT_FAILED);
            deductBill.fetchExtInfo().setStandardCode(changeStandardCode(deductBill.fetchExtInfo().getCode()));
        }
    }

    private Integer getSuccessAmt(Integer deductAmount, Integer repaySuccessAmount) {
        if(repaySuccessAmount == null || 0 == repaySuccessAmount){
            return deductAmount;
        }
        return repaySuccessAmount;
    }

    private void consumeExtInfo(BaseDeductBill deductBill, RepayQueryResult result) {
        DeductBillExtInfo source = result.fetchExtInfo();
        DeductBillExtInfo target = deductBill.fetchExtInfo();
        target.setRepayChannel(source.getRepayChannel());
        target.setWeChatSubAppPayChannel(source.getWeChatSubAppPayChannel());
        target.setMerchSerial(source.getMerchSerial());
        target.setMerchId(source.getMerchId());
        target.setTccType(source.getTccType());
        target.setMessage(source.getMessage());
        Set<String> tagSet = Sets.newHashSet(source.fetchTagList());
        tagSet.addAll(target.fetchTagList());
        target.setTagList(Lists.newArrayList(tagSet));
        target.setThirdPartySerial(source.getThirdPartySerial());
        target.setCode(source.getCode());
        target.setDockingIncomeDate(source.getDockingIncomeDate());
        target.setRepayCardNo(source.getRepayCardNo());
        target.setSettlementSerial(source.getSettlementSerial());
        target.setShareMerchSubjectList(source.getShareMerchSubjectList());
    }


    /**
     * 根据渠道方返回code进行转化为标准code
     * @param code 渠道方返回code
     * @return
     */
    private String changeStandardCode(String code) {
        if(StringUtils.isBlank(code)){
            return CommonConst.DEFAULT_STANDART_CODE;
        }
        Map<String, String> standardCodeMap = configFunctions.getStandardCodeMap();
        if(MapUtils.isNotEmpty(standardCodeMap)){
            String stardandCode = standardCodeMap.get(code);
            return StringUtils.isNotBlank(stardandCode) ? stardandCode : CommonConst.DEFAULT_STANDART_CODE;
        }
        return CommonConst.DEFAULT_STANDART_CODE;
    }

}
