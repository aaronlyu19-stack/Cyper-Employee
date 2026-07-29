package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public enum CommRespCode {

    SUCCESS("0000", "成功"),
    CHECK_PARAM_ERROR("2001","参数异常")
    ;

    private String code;

    private String msg;
}
