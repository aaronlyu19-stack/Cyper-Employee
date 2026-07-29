package cn.caijiajia.fundcore.enums.standincomenotify;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 *  @desc  ：标准入场， 场景归纳
 *  @auth  ：majc
 *  @date  ：2023/9/18
 **/
@Getter
@AllArgsConstructor
public enum StandIncomeSceneType {

    PRINCIPAL_INTEREST_PAY_OFF("本息结清"),
    PRINCIPAL_INTEREST_GUARANTEE_FEE_1_PAY_OFF("本息+保1结清"),
    NORMAL_PAY_OFF("正常结清"),
    LAST_STAGE_PAY_OFF("最后一期结清（正常or本息）"),

    ;
    private String msg;
}
