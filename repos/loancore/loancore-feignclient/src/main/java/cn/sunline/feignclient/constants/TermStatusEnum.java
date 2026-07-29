package cn.sunline.feignclient.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * 期供状态对应分期状态
 *
 * @author wangtaotao
 * @date 2020/4/29
 */
@AllArgsConstructor
@Getter
public enum TermStatusEnum {
    // 待还款
    U("U"),
    // 已逾期
    O("O"),
    // 已代偿
    C("C"),
    // 未到期还款
    X("X"),
    // 已还款
    S("S"),
    // "A|退货结清"
    A("A"),
    // "R|退汇"
    R("R"),
    ;
    /**
     * loancore期供状态
     */
    private String termStatus;

}
