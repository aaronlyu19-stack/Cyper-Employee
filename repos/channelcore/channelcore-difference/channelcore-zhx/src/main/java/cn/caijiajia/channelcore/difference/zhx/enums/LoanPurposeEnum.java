package cn.caijiajia.channelcore.difference.zhx.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum LoanPurposeEnum {
    CODE_01("01","教育培训"),
    CODE_02("02","房屋装修"),
    CODE_03("03","家具家电"),
    CODE_04("04","婚庆"),
    CODE_05("05","旅游"),
    CODE_06("06","手机数码"),
    CODE_07("07","租房租赁"),
    CODE_08("08","购物"),
    CODE_09("09","医疗"),
    CODE_10("10","美容"),
    CODE_11("11","保险"),
    CODE_12("12","生育服务"),
    CODE_13("13","汽车加油"),
    CODE_14("14","修车保养"),
    CODE_15("15","其他")
    ;
    private String code;
    private String desc;

    public static LoanPurposeEnum getLoanPurposeEnumByCode(String code){
        for (LoanPurposeEnum loanPurposeEnum : LoanPurposeEnum.values()) {
            if(loanPurposeEnum.getCode().equals(code)){
                return loanPurposeEnum;
            }
        }
        return LoanPurposeEnum.CODE_15;
    }

}
