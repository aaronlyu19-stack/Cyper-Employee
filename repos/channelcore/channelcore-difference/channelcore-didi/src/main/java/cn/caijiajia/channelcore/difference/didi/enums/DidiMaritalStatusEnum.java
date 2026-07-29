package cn.caijiajia.channelcore.difference.didi.enums;

import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Getter
@Slf4j
public enum DidiMaritalStatusEnum {

    UNMARRIED("10","未婚"),
    MARRIED("20","已婚"),
    WIDOWED("30","丧偶"),
    DIVORCE("40","离婚");

    private String code;
    private String desc;

    DidiMaritalStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }




    public static ApplyMarriageEnum transMarriageEnum(String code){
        if(UNMARRIED.code.equals(code)){
            return ApplyMarriageEnum.UN_MARRIAGED;
        }

        if(MARRIED.code.equals(code)){
            return ApplyMarriageEnum.MARRIAGED;
        }
        return ApplyMarriageEnum.OTHERS;
    }


}
