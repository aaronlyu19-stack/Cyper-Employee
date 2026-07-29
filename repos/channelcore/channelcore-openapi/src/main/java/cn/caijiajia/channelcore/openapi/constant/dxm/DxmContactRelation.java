package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 是否准入
 * 0：否
 * 1：是
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum DxmContactRelation {

    RELATIO_01("01", "父"),
    RELATIO_02("02", "母"),
    RELATIO_03("03", "兄弟姐妹"),
    RELATIO_04("04", "子女"),
    RELATIO_05("05", "配偶"),
    RELATIO_06("06", "亲戚"),
    RELATIO_07("07", "同事"),
    RELATIO_08("08", "同学"),
    RELATIO_09("09", "朋友"),

    ;
    private final String code;
    private final String msg;

    public static DxmContactRelation valueFrom(String code) {
        return Arrays.stream(DxmContactRelation.values())
                .filter(relation -> relation.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
