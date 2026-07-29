package cn.caijiajia.fundcore.service.fundcore.lend.trial;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

/**
 * 放款前置试算服务：在放款申请之前调资方试算接口，
 * 仅取最新 loanTrialNo，不写缓存、不发埋点、不清 Redis。
 */
public interface LendPreTrialService {

    /**
     * 调资方试算接口，返回新 loanTrialNo。
     * 任何失败（网关 null、业务错误、loanTrialNo 空）一律抛 RuntimeException。
     */
    String refreshLoanTrialNo(LendTransBo bo);
}
