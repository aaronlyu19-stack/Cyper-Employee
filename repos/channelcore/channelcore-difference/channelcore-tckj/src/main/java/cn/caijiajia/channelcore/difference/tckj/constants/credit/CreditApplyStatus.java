package cn.caijiajia.channelcore.difference.tckj.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 审核状态
 * 0：推送成功。1：推送失败；
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum CreditApplyStatus {
    /**
     * 推送成功
     */
    ALLOW(0),
    /**
     * 推送失败
     */
    REJECT(1);
    private final Integer code;
}
