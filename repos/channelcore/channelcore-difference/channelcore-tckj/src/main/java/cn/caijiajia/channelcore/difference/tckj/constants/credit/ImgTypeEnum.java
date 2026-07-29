package cn.caijiajia.channelcore.difference.tckj.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @description: 图片类型
 * @author: xiajiyun
 * @createDate: 2023-04-25 4:23 下午
 */
@Getter
@AllArgsConstructor
public enum ImgTypeEnum {

    //    1-身份证人像面；2-身份证国徽面；3-活体图片
    ID_CARD_FRONT("1", "身份证人像面"),
    ID_CARD_BACK("2", "身份证国徽面"),
    FACE("3", "活体图片"),
    ;

    private String value;
    private String desc;



    private static Map<String, ImgTypeEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(ImgTypeEnum.values())
                .forEach(anEnum -> mappings.put(anEnum.getValue(), anEnum));

    }

    public static ImgTypeEnum resolve(String businessCode) {
        return mappings.get(businessCode);
    }
}
