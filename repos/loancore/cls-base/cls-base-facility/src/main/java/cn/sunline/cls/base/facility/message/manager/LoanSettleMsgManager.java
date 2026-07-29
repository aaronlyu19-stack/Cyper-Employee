package cn.sunline.cls.base.facility.message.manager;

import cn.sunline.cls.base.facility.event.EventManager;
import cn.sunline.cls.base.facility.message.dto.LoanSettleMsg;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import cn.sunline.cls.param.enums.EventCode;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 订单结清消息管理器
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/10/24
 */
@Slf4j
@Component
public class LoanSettleMsgManager {

    @Autowired
    private EventManager eventManager;
    @Autowired
    private LoanInquirer loanInquirer;

    /**
     * 发送订单结清通知
     * 1. 事件平台
     *
     * @param billNo
     * @param loan
     * @param clsTermList
     * @param clsTermExtList
     */
    public void sendLoanSettleNotice(String billNo, ClsLoan loan, List<ClsTerm> clsTermList, List<ClsTermExt> clsTermExtList) {
        if (StringUtils.isBlank(billNo)) {
            log.warn("billNo {} is blank sendLoanSettleNotice ignore", billNo);
            return;
        }
        if (loan == null) {
            loan = loanInquirer.findLoanByBillNo(billNo);
        }
        if (CollectionUtils.isEmpty(clsTermList)) {
            clsTermList = loanInquirer.findTermByBillNo(billNo);
        }
        if (CollectionUtils.isEmpty(clsTermExtList)) {
            clsTermExtList = loanInquirer.findClsTermExtByBillNo(billNo);
        }
        Map<String, ClsTermExt> clsTermExtMap = clsTermExtList.stream().collect(Collectors.toMap(ClsTermExt::getTermId, clsTermExt -> clsTermExt));
        LoanSettleMsg loanSettleMsg = new LoanSettleMsg();
        loanSettleMsg.setUid(loan.getUid());
        loanSettleMsg.setOrderNo(loan.getBillNo());
        loanSettleMsg.setStage(loan.getLoanTerm());
        loanSettleMsg.setPrincipal(MathUtil.intValue(loan.getLoanPrin()));
        loanSettleMsg.setProductCd(loan.getProductCd());
        loanSettleMsg.setProductGroupCd(loan.getProductGroupCd());
        loanSettleMsg.setBusinessType(loan.getBusinessType());
        loanSettleMsg.setChannel(loan.getChannel());
        loanSettleMsg.setBank(loan.getBank());
        loanSettleMsg.setAssetId(loan.getAssetId());
        loanSettleMsg.setPaidOutTime(DateUtils.format(loan.getPaidOutDate(), DateUtils.YYYY_MM_DD_HH_MM_SS));
        loanSettleMsg.setEarlySettleReduceAmount(MathUtil.intValue(loan.getSettWavAmt()));
        // 优惠利息（coupInt）+优惠担保费（coupGuarFee）+分期已返现总金额（rebatedAmt）
        final Integer reversAbleAmount = clsTermList.stream()
                .map(term -> {
                    final Optional<ClsTermExt> clsTermExtOptional = MapUtil.getOptional(term.getTermId(), clsTermExtMap);
                    final Integer rebatedAmt = clsTermExtOptional.map(ClsTermExt::getRebatedAmt).orElse(0);
                    return MathUtil.add(MathUtil.intValue(term.getCoupInt()), MathUtil.intValue(term.getCoupGuarFee()), rebatedAmt);
                })
                .reduce(Integer::sum)
                .orElse(0);
        loanSettleMsg.setReversAbleAmount(reversAbleAmount);
        eventManager.eventProduce(EventCode.LOAN_REPAY_SUCCESS.getCode(), loanSettleMsg.getUid(), loanSettleMsg);
    }
}
