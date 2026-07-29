package cn.caijiajia.hbloandeal.common.enums;


import lombok.Getter;

@Getter
public enum SimpleBizGrayEnum {

    APPLY_INFO_GRAY("apply_info_gray");

     SimpleBizGrayEnum(String bizKey){
        this.bizKey = bizKey;
    }

    private final String bizKey;

}
