package cn.caijiajia.fundcore.service.fundcore.lend.beforecheck;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lendcheck.CheckResult;
import cn.caijiajia.fundcore.bo.lendcheck.LendBeforeCheckContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @desc ：通用放款前置校验器
 * @auth ：mickey
 * @date ：2023/1/4
 **/
public interface CommonLendBeforeChecker {

    CheckResult check(LendTransBo lendTransBo, LendBeforeCheckContext context);

    default int priorityOrder() {
        return Level.BASIC_LEVEL.level;
    }

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    enum Level {

        HIGH_LEVEL(1),
        MIDDLE_LEVEL(2),
        LOW_LEVEL(3),
        BASIC_LEVEL(99);

        private int level;
    }
}
