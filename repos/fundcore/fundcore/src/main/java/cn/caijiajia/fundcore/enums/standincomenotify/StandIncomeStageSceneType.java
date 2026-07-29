package cn.caijiajia.fundcore.enums.standincomenotify;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 *  @desc  ：入账 分期场景类型
 *  @auth  ：majc
 *  @date  ：2023/9/18
 **/
@Getter
@AllArgsConstructor
public enum StandIncomeStageSceneType {

    NORMAL(60,"正常还款"),
    ADVANCE(70,"提前还当期"),
    OVER_DUE_IN(80,"逾期宽限期内"),

    ;

    private int sort;

    private String msg;

}
