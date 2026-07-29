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
public enum StandIncomeScenePreType {



    PART_REPAY_MERGE_REPAY_NOTIFY(10, "结清后合并历史入账"),
    ;

    private int sort;

    private String msg;

}
