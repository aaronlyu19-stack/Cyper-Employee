package cn.caijiajia.channelcore.difference.didi.enums;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Getter
@Slf4j
public enum DidiLoanUsageEnum {

    DAILY_CONSUMPTION("1","日常消费"),
    VEHICLE_REFUELING("2","汽车加油"),
    VEHICLE_REPAIR("3","修车保养"),
    BUY_CAR("4","购买汽车"),
    MEDICAL_EXPENDITURE("5","医疗支出"),
    ADVANCED_EDUCATION("6","教育深造"),
    HOUSE_DECORATION("7","房屋装修"),
    TRAVEL("8","旅游出行"),
    OTHER("9","其他消费");

    private String code;
    private String desc;

    DidiLoanUsageEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static DidiLoanUsageEnum getDidiLoanUsageEnumByCode(String code){
        for(DidiLoanUsageEnum didiLoanUsageEnum:DidiLoanUsageEnum.values()){
            if(didiLoanUsageEnum.getCode().equals(code)){
                return didiLoanUsageEnum;
            }
        }
        return OTHER;
    }

}
