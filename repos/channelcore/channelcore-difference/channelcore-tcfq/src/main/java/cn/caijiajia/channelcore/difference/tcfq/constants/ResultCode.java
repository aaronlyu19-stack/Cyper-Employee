package cn.caijiajia.channelcore.difference.tcfq.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 操作结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/7
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    /**
     * 文件下载
     */
    SUCCESS("01"),
    /**
     * 授信回调
     */
    FAILED("02"),

    ;

    private final String code;
}
