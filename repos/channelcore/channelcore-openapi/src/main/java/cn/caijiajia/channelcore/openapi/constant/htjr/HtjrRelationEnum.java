package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 关系
 * @Author: Xia Yu
 * @Description: 影像文件类型
 * @Date:Create: in 2024/7/2 14:20
 */
@Getter
@AllArgsConstructor
public enum HtjrRelationEnum {

    SPOUSE("配偶"),
    PARENT("父母"),
    CHILDREN("子女"),
    FRIEND("朋友"),
    WORKMATE("同事"),
    CLASSMATE("同学"),
    OTHER("其他"),
    FAMILY("家人"),
    BROTHER("兄弟"),
    SISTER("姐妹"),
    ;

    private String desc;

    /**
     * 根据枚举代码获取对应的描述
     *
     * @param code 枚举代码
     * @return 对应的描述，如果找不到对应枚举代码，则返回默认值
     */
    public static String valueFrom(String code){
        // 通过代码查询对应的枚举并获取其描述
        return Arrays.stream(HtjrRelationEnum.values())
                .filter(e->e.name().equals(code)).findFirst()
                .orElse(HtjrRelationEnum.OTHER)
                .getDesc();
    }

}


