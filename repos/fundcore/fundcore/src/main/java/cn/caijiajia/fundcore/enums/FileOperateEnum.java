package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FileOperateEnum {

    IMAGEFILE_UPLOAD("影像资料"),
    CONTRACTFILE_UPLOAD("协议资料"),
    CONTRACTFILE_GENERATE("协议生成"),
    CONTRACT_RECHARGE("协议回灌"),

    ;

    private String desc;

    /**
     * 获取字符串对应的类型
     *
     * @param value
     * @return
     */
    public static FileGenTypeEnum getEnum(String value) {
        for (FileGenTypeEnum curEnum : FileGenTypeEnum.values()) {
            if (curEnum.toString().equals(value)) {
                return curEnum;
            }
        }
        return null;
    }
}
