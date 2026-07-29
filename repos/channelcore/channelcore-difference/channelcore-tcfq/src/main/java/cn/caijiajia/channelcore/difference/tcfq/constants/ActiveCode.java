package cn.caijiajia.channelcore.difference.tcfq.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 交易编码
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/7
 */
@Getter
@AllArgsConstructor
public enum ActiveCode {

    /**
     * 文件下载
     */
    FILE_DOWNLOAD("010023"),
    /**
     * 授信回调
     */
    CREDIT_NOTIFY("010022"),
    /**
     * 借款回调
     */
    LEND_NOTIFY("010927"),
    /**
     * 还款回调
     */
    REPAY_NOTIFY("010928"),
    /**
     * 借据状态回调
     */
    LOAN_STATUS_NOTIFY("010022"),

    ;

    private final String code;
}
