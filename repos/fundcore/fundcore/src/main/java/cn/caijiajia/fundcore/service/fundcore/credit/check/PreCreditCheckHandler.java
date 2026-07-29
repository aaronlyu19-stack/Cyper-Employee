package cn.caijiajia.fundcore.service.fundcore.credit.check;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Slf4j
@Component
public class PreCreditCheckHandler {

    @Autowired
    private CreditCheckService creditCheckService;

    @Autowired
    private List<IPreCreditChecker> preCreditCheckerList;

    public Tuple<YesNoEnum, CreditStatusEnum> check(ProcessContext<LendTransBo> context,LendTransBo lendTransBo){
        Tuple<YesNoEnum, CreditStatusEnum> result = null;
        try {
            IPreCreditChecker preCreditChecker = preCreditCheckerList.stream()
                    .filter(checker -> checker.ifCondition(lendTransBo.getBank())).findFirst().orElse(null);
            if (preCreditChecker != null) {
                result = preCreditChecker.creditCheck(context,lendTransBo);
            }
        } catch (Exception e) {
            log.warn("授信预检查异常,", e);
        }
        if (result == null) {
            return creditCheckService.curCreditStatus(lendTransBo);
        }

        return result;
    }


}
