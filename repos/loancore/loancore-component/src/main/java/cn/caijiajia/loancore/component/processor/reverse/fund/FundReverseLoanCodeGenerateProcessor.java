package cn.caijiajia.loancore.component.processor.reverse.fund;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.processor.reverse.BaseReverseLoanCodeProcess;
import cn.caijiajia.loancore.component.processor.reverse.context.ReverseLoanCodeFundContext;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeFundDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanCodeFundConvert;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 冲销账务码生成
 *
 * @description: ReverseLoanCodeGenerateProcessor
 * @author: zfl
 * @create: 2025-10-23 17:23
 **/
@Slf4j
@Component
public class FundReverseLoanCodeGenerateProcessor extends BaseReverseLoanCodeProcess<ReverseLoanCodeFundContext> {

    @Override
    protected ExecuteStatus doProcess(ReverseLoanCodeFundContext context) {

        List<LoanCodeFundDO> loanCodeDOList = context.getLoanCodeDOList();
        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = context.getLoanCodeConfigMap();
        List<LoanCodeFundDO> reverseLoanCodes = loanCodeDOList.stream().map(loanCodeDO -> {
            LoanCodeConfigDO loanCodeConfigDO = loanCodeConfigMap.get(loanCodeDO.getLoanCode()).get(0);
            String reverseLoanCode = loanCodeConfigDO.getReverseLoanCode();
            LoanCodeConfigDO reverseLoanCodeConfig = loanCodeConfigMap.get(reverseLoanCode).get(0);
            ExceptionUtils.checkArgument(reverseLoanCode != null, "冲销账务码不存在");
            // 生成reverseLoanCode
            LoanCodeFundDO reverseLoanCodeDo = LoanCodeFundConvert.INSTANCE.copyLoanCode(loanCodeDO);
            reverseLoanCodeDo.setId(null);
            reverseLoanCodeDo.setSendAccounting(Indicator.N);
            reverseLoanCodeDo.setLoanCodeId(UUID.randomUUID().toString());
            reverseLoanCodeDo.setBizSerial(context.getReverseBizSerial());
            reverseLoanCodeDo.setOriBizSerial(context.getBizSerial());
            reverseLoanCodeDo.setCreatedAt(null);
            reverseLoanCodeDo.setUpdatedAt(null);
            if(LoanEventEnum.settlementEvent().contains(LoanEventEnum.valueOf(loanCodeDO.getEvent()))){
                reverseLoanCodeDo.setActualLabel(null);
            }
            if(LoanEventEnum.schdSettlementEvent().contains(LoanEventEnum.valueOf(loanCodeDO.getEvent()))){
                reverseLoanCodeDo.setDueLabel(null);
            }

            reverseLoanCodeDo.setLoanCode(reverseLoanCode);
            reverseLoanCodeDo.setLoanCodeName(reverseLoanCodeConfig.getLoanCodeName());
            reverseLoanCodeDo.setEvent(LoanEventEnum.valueOf(loanCodeDO.getEvent()).getReverseEvent());
            return reverseLoanCodeDo;
        }).collect(Collectors.toList());
        context.setReverseLoanCodeList(reverseLoanCodes);
        return ExecuteStatus.CONTINUE;
    }
}
