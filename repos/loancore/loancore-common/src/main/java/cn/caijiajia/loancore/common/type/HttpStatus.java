
package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum HttpStatus {
    /**
     * 成功
     */
    OK(200, "OK"),
    /**
     * 参数异常
     */
    BAD_REQUEST(400, "Bad Request"),
    /**
     * 系统内部异常
     */
    INTERNAL_SERVER_ERROR(500, "Internal Server Error");

    private final int value;
    private final String reasonPhrase;

}
