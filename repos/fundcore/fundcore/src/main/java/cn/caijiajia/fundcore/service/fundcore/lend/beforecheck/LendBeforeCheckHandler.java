package cn.caijiajia.fundcore.service.fundcore.lend.beforecheck;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lendcheck.CheckResult;
import cn.caijiajia.fundcore.bo.lendcheck.LendBeforeCheckContext;
import cn.caijiajia.fundcore.service.reconv2.joiner.IRepayReconJoiner;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LendBeforeCheckHandler {

    @Autowired
    private List<CommonLendBeforeChecker> checkers;

    public CheckResult check(LendTransBo lendTransBo, LendBeforeCheckContext context) {
        if (CollectionUtils.isEmpty(checkers)) {
            return CheckResult.builder().result(true).build();
        }
        List<CommonLendBeforeChecker> beforeCheckers = checkers.stream().sorted(Comparator.comparingInt(CommonLendBeforeChecker::priorityOrder)).collect(Collectors.toList());

        for (CommonLendBeforeChecker checker : beforeCheckers) {
            CheckResult result = checker.check(lendTransBo, context);
            if (result != null && !result.getResult()) {
                return result;
            }
        }
        return CheckResult.builder().result(true).build();
    }
}
