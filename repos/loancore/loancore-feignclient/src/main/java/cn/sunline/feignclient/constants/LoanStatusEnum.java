package cn.sunline.feignclient.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * Created by wangtaotao on 2020/4/30.
 */
@AllArgsConstructor
@Getter
public enum LoanStatusEnum {

    // "N|正常",
    N("N"),
    //  "S|已结清"
    S("S"),
    // "T|已终止",
    T("T"),
    //  "O|已逾期",
    O("O"),
    // "R|撤单退汇"
    R("R"),
    // "I|补息退汇"
    I("I"),
    //"C|代偿结清",
    C("C"),
    //"W|已核销",
    W("W"),
    //"E|出让",
    E("E"),
    // "A|退货结清"
    A("A"),
    // "P|放款处理中"
    P("P"),
    // "F|放款失败"
    F("F"),
    ;

    /**
     * loancore借据状态
     */
    private String loanStatus;

}
