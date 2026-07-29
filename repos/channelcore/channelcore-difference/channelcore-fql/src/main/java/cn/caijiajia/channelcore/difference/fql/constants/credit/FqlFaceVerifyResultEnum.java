package cn.caijiajia.channelcore.difference.fql.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @description: 人脸识别状态
 * @author: xiajiyun
 * @createDate: 2023-03-29 2:49 下午
 */
@Getter
@AllArgsConstructor
public enum FqlFaceVerifyResultEnum {
    //0-失败
//1-成功
//2-未查询到结果
//    当不为2时，以下字段才有返回
    FAIL("0", "失败", true),
    SUCCESS("1", "成功", true),
    NO_RESULTS_FOUND("2", "未查询到结果", false),
    ;

    private String value;
    private String desc;
    /**
     * 标志是否有结果
     */
    private Boolean flag;


    private static Map<String, FqlFaceVerifyResultEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(FqlFaceVerifyResultEnum.values())
                .forEach(anEnum -> mappings.put(anEnum.getValue(), anEnum));
    }

    public static FqlFaceVerifyResultEnum resolve(String businessCode) {
        return mappings.get(businessCode);
    }

}
