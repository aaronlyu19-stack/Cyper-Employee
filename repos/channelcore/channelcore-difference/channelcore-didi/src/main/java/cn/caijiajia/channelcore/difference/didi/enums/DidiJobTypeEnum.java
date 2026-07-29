package cn.caijiajia.channelcore.difference.didi.enums;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Getter
@Slf4j
public enum DidiJobTypeEnum {

    GOVERMENT("0","机关、党群组织、企事业单位负责人"),
    TECHNOLOGY("1","专业技术人员"),
    STAFF("3","办事人员和有关人员"),
    BUSINESS("4","商业、服务业人员"),
    ANIMAL ("5","农林牧渔水利业生产人员"),
    SOLDIER("X","军人"),
    OTHER("Y","其他从业人员");

    private String code;
    private String desc;

    DidiJobTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }


    public static String getDidiJobDesc(String code){
        DidiJobTypeEnum[] didiJobTypeEnums=DidiJobTypeEnum.values();
        for(DidiJobTypeEnum didiJobTypeEnum:didiJobTypeEnums){
            if(didiJobTypeEnum.getCode().equals(code)){
                return didiJobTypeEnum.getDesc();
            }
        }
        log.warn("DDJR职业枚举未匹配.code={}",code);
        return code;
    }

}
