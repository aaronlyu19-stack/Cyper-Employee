package cn.caijiajia.channelcore.difference.didi.enums;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Getter
@Slf4j
public enum DidiEducationEnum {

    JUNIOR(1,"初中及以下"),
    SENIOR(2,"高中"),
    UNDERGRADUATE(3,"本科"),
    MASTER(4,"硕士及以上");

    private int code;
    private String desc;

    DidiEducationEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ApplyEducationEnum transEducationEnum(int code){
        if(JUNIOR.code==code){
            return ApplyEducationEnum.JUNIOR_SCHOOL;
        }

        if(SENIOR.code==code){
            return ApplyEducationEnum.SENIOR_SCHOOL;
        }

        if(UNDERGRADUATE.code==code){
            return ApplyEducationEnum.UNDERGRADUATE;
        }

        if(MASTER.code==code){
            return ApplyEducationEnum.POSTGRADUATE;
        }

        return ApplyEducationEnum.SENIOR_SCHOOL;
    }

}
