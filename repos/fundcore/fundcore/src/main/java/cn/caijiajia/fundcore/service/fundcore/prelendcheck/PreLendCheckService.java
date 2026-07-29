package cn.caijiajia.fundcore.service.fundcore.prelendcheck;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lendcheck.CheckResult;

/**
 * 放款前置检查（不满足条件直接放款失败）
 *
 * @author 胡彪
 * @date 2020-03-06
 */
public interface PreLendCheckService {
    String SUCCESS = "检查通过";

    CheckResult check(LendTransBo lendTransBo);
}
