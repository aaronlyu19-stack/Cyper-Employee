package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.constants.*;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 他人代还退款业务类
 */
@Repository
@Slf4j
public class RefundBankEntrprisesJobService {

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;
    @Autowired
    private RefundBankEnterprisesService refundBankEnterprisesService;

    public void syncRefund() {
        RefundBankEnterprisesExample example = new RefundBankEnterprisesExample();
        example.createCriteria().andStatusEqualTo(RefundBankEnterPrisesStatusEnum.INIT.name());
        List<RefundBankEnterprises> bankEnterprisesList = refundBankEnterprisesService.selectByExample(example);
        if(CollectionUtils.isNotEmpty(bankEnterprisesList)) {
            Map<String, OverFlowPayment> overFlowMap = getOverFlowPaymentMap(bankEnterprisesList);
            //退款工单号处理逻辑(工单退款为退款工单号可以关了原退款工单,他人代还为预约单号无实际含义)
            Map<String, List<RefundBankEnterprises>> refundsMap  = bankEnterprisesList.stream()
                    .filter(f->StringUtils.isNotEmpty(f.getRefundNo()) || StringUtils.isNotEmpty(f.getOrigRefundNo()))
                    .collect(Collectors.groupingBy(bank->queryRefundNo(bank)));
            for (Map.Entry<String, List<RefundBankEnterprises>> listEntry : refundsMap.entrySet()) {
                List<RefundBankEnterprises> refundBanks = listEntry.getValue();
                String refundNo = listEntry.getKey();
                try {
                    refundBankEnterprisesService.bankEnterprisesRefund(refundNo, refundBanks, overFlowMap);
                } catch (Exception e) {
                    refundBanks.forEach(refund->refundBankEnterprisesService.updateRefundFail(refund, String.valueOf(ErrorRspCode.OTHER_PAY_REFUND_SUBMIT_ERROR.getCode()), StringUtils.left(e.getMessage(), 200)));
                }
            }
            //无退款工单号处理逻辑
            List<RefundBankEnterprises> unRefundLists = bankEnterprisesList.stream().filter(f->StringUtils.isEmpty(f.getRefundNo()) && StringUtils.isEmpty(f.getOrigRefundNo())).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(unRefundLists)) {
                for (RefundBankEnterprises unRefund : unRefundLists) {
                    try {
                        refundBankEnterprisesService.bankEnterprisesRefund(unRefund, overFlowMap.get(unRefund.getBankSerial()));
                    } catch (Exception e) {
                        refundBankEnterprisesService.updateRefundFail(unRefund, String.valueOf(ErrorRspCode.OTHER_PAY_REFUND_SUBMIT_ERROR.getCode()), StringUtils.left(e.getMessage(), 200));
                    }
                }
            }
        }
    }

    private String queryRefundNo(RefundBankEnterprises bank) {
        if(StringUtils.isEmpty(bank.getRefundNo())) {
            return bank.getOrigRefundNo();
        }
        return bank.getRefundNo();
    }

    /**
     * 获取bankSerial映射
     * @param refundBankList
     * @return
     */
    private Map<String, OverFlowPayment> getOverFlowPaymentMap(List<RefundBankEnterprises> refundBankList) {
        List<String> bankSerials = refundBankList.stream().map(RefundBankEnterprises::getBankSerial).distinct().collect(Collectors.toList());
        List<OverFlowPayment> overFlowPayments = overFlowPaymentService.getOverFlowPayment(bankSerials);
        return overFlowPayments.stream().collect(Collectors.toMap(OverFlowPayment::getBankSerial, Function.identity()));
    }

}
