package cn.caijiajia.hbloandeal.constants;


import java.util.Arrays;
import java.util.List;

/**
 * 山东ipv6类型
 * @author gyk
 * @date 2023/7/27 17:25
 */
public enum SDIpV6Enum {
    //山东移动
    S_D_MOBILE(1),
    //山东联通
    S_D_UNI_COM(2),
    // 山东电信
    S_D_TELE_COM(3);

    private int code;

    SDIpV6Enum(int code){
        this.code = code;
    }

    public int getCode(){
        return this.code;
    }

    public static SDIpV6Enum querySDEnum(int code){
        SDIpV6Enum[] values = SDIpV6Enum.values();
        List<SDIpV6Enum> sdIpV6Enums = Arrays.asList(values);
        for (SDIpV6Enum sdIpV6Enum : sdIpV6Enums){
            if (sdIpV6Enum.getCode() == code){
                return sdIpV6Enum;
            }
        }
        return SDIpV6Enum.S_D_MOBILE;
    }
}
