package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.domain.ChargeOffTransLog;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffTransLogService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * date 2019/12/9
 * time 下午5:30
 *
 * @author lilongsheng
 */
@Service
public class UpdateWorkNoService {

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;

    @Autowired
    private ChargeOffTransLogService chargeOffTransLogService;

    public void updateWorkNo(String bankSerial) {
        List<ChargeOffTransLog> chargeOffTransLogs;
        Map<String, String> bankSerialWorkNoMap = Maps.newHashMap();
        if (StringUtils.isNotBlank(bankSerial)) {
            chargeOffTransLogs = chargeOffTransLogService.selectWithBankSerials(Lists.newArrayList(bankSerial));
        } else {

            List<OverFlowPayment> overFlowPayments = overFlowPaymentService.queryErrorRecord(ChargeUpStatusEnum.CHARGING_UP);
            if (CollectionUtils.isEmpty(overFlowPayments)) {
                return;
            }
            List<String> bankSerials = overFlowPayments.stream().map(OverFlowPayment::getBankSerial).collect(Collectors.toList());


            chargeOffTransLogs = chargeOffTransLogService.selectWithBankSerials(bankSerials);
        }
        if (CollectionUtils.isEmpty(chargeOffTransLogs)) {
            return;
        }
        chargeOffTransLogs.forEach(v -> {
            bankSerialWorkNoMap.put(v.getBankSerial(), v.getWorkNo());
        });
        if (bankSerialWorkNoMap.size() < 1) {
            return;
        }
        for (Map.Entry<String, String> entry : bankSerialWorkNoMap.entrySet()) {
            overFlowPaymentService.updateWorkNoWithBankSerial(entry.getKey(), entry.getValue());
        }
    }
}
