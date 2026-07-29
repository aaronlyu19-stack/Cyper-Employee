package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public enum CommTransRespCode {

    SUCCESS("00", "成功"),
    ACCOUNTS_ADJUST_ERROR("2001","账务调整")
    ;

    private String code;

    private String msg;
}
