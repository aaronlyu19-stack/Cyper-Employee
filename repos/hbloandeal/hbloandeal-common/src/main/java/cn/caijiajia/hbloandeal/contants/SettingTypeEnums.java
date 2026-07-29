package cn.caijiajia.hbloandeal.contants;

import lombok.Getter;


public enum SettingTypeEnums {
    REPAY_REMIND("还款提醒");

    @Getter
    private String desc;

    SettingTypeEnums(String desc) {
        this.desc = desc;
    }
}
