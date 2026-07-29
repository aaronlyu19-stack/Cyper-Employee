package cn.caijiajia.fundcore.enums.cutline;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Optional;

/**
 * 断直连下游返回信息状态枚举
 *
 * @author chenyeting
 * @date 2022-11-28
 */
@Getter
public enum CutLineResponseCode {

    /**
     * creditFront响应码
     */
    CODE_000000("000000", "操作成功"),
    CODE_000001("000001", "操作失败");


    private String code;
    private String msg;

    CutLineResponseCode(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }


    public static CutLineResponseCode getResponseCode(String code) {
        CutLineResponseCode[] codes = values();
        if (StringUtils.isNotBlank(code)) {
            Optional<String> optionals = Arrays.stream(codes).filter(responseCode -> responseCode.code.equals(code))
                    .map(Enum::name).findFirst();
            if (optionals.isPresent()) {
                return CutLineResponseCode.valueOf(optionals.get());
            }
        }
        return null;

    }
}
