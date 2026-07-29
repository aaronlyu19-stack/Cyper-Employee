package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.common.repay.RepayFailMessageLimitConst;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayChannelCustom;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Created by zhanghao on 2019/8/7.
 */
@Component
public class XwyhRepayChannelCustom implements IRepayChannelCustom {
    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private CommonService commonService;

    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {
        RepayChannelEnum checkRepayCard = checkRepayCard(preRepayReq);
        if (checkRepayCard != null) {
            return checkRepayCard;
        }
        RepayChannelEnum checkRepayFailTimes = checkRepayFailureTimesByCardNo(preRepayReq);
        if (checkRepayFailTimes != null) {
            return checkRepayFailTimes;
        }
        RepayChannelEnum checkOverdueButNotMark = checkOverdueButNotMark(preRepayReq, resultMap);
        if (checkOverdueButNotMark != null) {
            return checkOverdueButNotMark;
        }
        return checkInSpecificDarkPeriod();
    }

    public RepayChannelEnum checkRepayCard(PreRepayReq preRepayReq) {
        ValidationLog validationLog = validationLogService.queryValidationLog(preRepayReq.getUid(), preRepayReq.getCardNo());
        List<String> repayCardLimits = Optional.ofNullable(repayConfigs.getRepayCardLimit()).map(repayCardMap -> repayCardMap.get(BankEnum.XWYH.toString())).orElse(null);
        if (CollectionUtils.isEmpty(repayCardLimits)) {
            return null;
        }
        if (validationLog != null) {
            return repayConfigs.getRepayCardLimit().get(BankEnum.XWYH.toString()).contains(validationLog.getBankName()) ? RepayChannelEnum.PAYMENT : null;
        } else {
            return RepayChannelEnum.PAYMENT;
        }
    }

    public RepayChannelEnum checkRepayFailureTimesByCardNo(PreRepayReq preRepayReq) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(preRepayReq.getStagePlans().get(0).getStageOrderNo())
                .andCreatedAtGreaterThan(DateUtils.getStartTimeOfDay(new Date()))
                .andTransTypeEqualTo(TransType.REPAY.name())
                .andCardNoEqualTo(preRepayReq.getCardNo()).andResultEqualTo(TransResultStatus.FAILED.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            List<String> failMessageList = Optional.ofNullable(RepayFailMessageLimitConst.getRepayFailMessageLimitMap().get(BankEnum.XWYH.name())).orElse(Lists.emptyList());
            long count = transLogs.stream().filter(transLog -> failMessageList.contains(transLog.getMessage())).count();
            // 如果当天存在还款失败的数据，但是没有因该失败原因, 直接转为payment代扣, 或者失败超过3次，也转为payment代扣
            if (count == 0 && transLogs.size() > 0 || transLogs.size() > 2) {
                return RepayChannelEnum.PAYMENT;
            }
        }
        return null;
    }

    public RepayChannelEnum checkOverdueButNotMark(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(preRepayReq.getStagePlans());
        if (resultMap.containsKey(RepayCheckEnum.OVERDUE.toString())) {
            stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
            StagePlan stagePlan = stagePlans.get(0);
            // 逾期3天后的订单由payment代扣
            if (new DateTime(stagePlan.getRepayDate()).plusDays(4).isBeforeNow()) {
                return RepayChannelEnum.PAYMENT;
            }
        }
        // 如果资方的状态都是PAY_OFF,则走payment扣款
        long count = stagePlans.stream().filter(stagePlan -> StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getFundStatus())).count();
        if (stagePlans.size() == count) {
            return RepayChannelEnum.PAYMENT;
        }
        return null;
    }

    public RepayChannelEnum checkInSpecificDarkPeriod() {
        if (commonService.inSpecificDarkPeriod(BankEnum.XWYH.toString(), BizSupportEnum.REPAY.toString())) {
            return RepayChannelEnum.PAYMENT;
        }
        return null;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.XWYH;
    }
}
