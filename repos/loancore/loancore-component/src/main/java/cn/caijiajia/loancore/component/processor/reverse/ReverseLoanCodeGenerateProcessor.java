package cn.caijiajia.loancore.component.processor.reverse;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.processor.reverse.context.ReverseLoanCodeContext;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanCodeConvert;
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
public class ReverseLoanCodeGenerateProcessor extends BaseReverseLoanCodeProcess<ReverseLoanCodeContext> {
    private static final String OUT_ACCOUNT = "2020";

    @Override
    protected ExecuteStatus doProcess(ReverseLoanCodeContext context) {

        List<LoanCodeDO> loanCodeDOList = context.getLoanCodeDOList();
        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = context.getLoanCodeConfigMap();
        // 判断是否包含出账tc,出账冲销暂不支持
        boolean outAccountReverseFlag = loanCodeDOList.stream()
                .anyMatch(loanCodeDO -> loanCodeDO.getLoanCode().equals(OUT_ACCOUNT));
        // 暂时未支持打标，代偿标不需要动，归属主体不需要变更
        // ~ 逾期结转不支持
        List<LoanCodeDO> reverseLoanCodes = loanCodeDOList.stream().map(loanCodeDO -> {
            LoanCodeConfigDO loanCodeConfigDO = loanCodeConfigMap.get(loanCodeDO.getLoanCode()).get(0);
            String reverseLoanCode = loanCodeConfigDO.getReverseLoanCode();
            LoanCodeConfigDO reverseLoanCodeConfig = loanCodeConfigMap.get(reverseLoanCode).get(0);
            ExceptionUtils.checkArgument(reverseLoanCode != null, "冲销账务码不存在");
            // 生成reverseLoanCode
            LoanCodeDO reverseLoanCodeDo = LoanCodeConvert.INSTANCE.copyLoanCode(loanCodeDO);
            reverseLoanCodeDo.setId(null);
            reverseLoanCodeDo.setLoanCodeId(UUID.randomUUID().toString());
            reverseLoanCodeDo.setSendAccounting(Indicator.N);
            reverseLoanCodeDo.setLoanCode(reverseLoanCode);
            reverseLoanCodeDo.setLoanCodeName(reverseLoanCodeConfig.getLoanCodeName());
            reverseLoanCodeDo.setBizSerial(context.getReverseBizSerial());
            reverseLoanCodeDo.setOriBizSerial(context.getBizSerial());
            reverseLoanCodeDo.setEvent(LoanEventEnum.valueOf(loanCodeDO.getEvent()).getReverseEvent());
            reverseLoanCodeDo.setCreatedAt( null);
            reverseLoanCodeDo.setUpdatedAt( null);
            if (outAccountReverseFlag) {
                reverseLoanCodeDo.setOutAccountStatus(Indicator.N);
            }
            return reverseLoanCodeDo;
        }).collect(Collectors.toList());
        context.setReverseLoanCodeList(reverseLoanCodes);
        return ExecuteStatus.CONTINUE;
    }
}
