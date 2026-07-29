package cn.caijiajia.fundcore.service.pipeline.lend.prepare;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.CheckStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DefaultLendChecker  implements ILendChecker{

    @Override
    public CheckStatus check(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        return CheckStatus.PASS;
    }

    @Override
    public boolean ifSupport(LendTransBo lendTransBo) {
        return false;
    }
}
