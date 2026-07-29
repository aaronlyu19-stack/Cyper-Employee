package cn.caijiajia.lendengine.verify.bo;

import lombok.Getter;

/**
 * 校验结果
 *
 * @author 付晓飞
 * @date 2023/6/1 3:08 下午
 */
@Getter
public class VerifyResult {

    /**
     * 是否通过
     */
    private boolean pass;

    /**
     * 错误原因
     */
    private String reason;

    public VerifyResult() {
    }

    public VerifyResult(boolean pass) {
        this.pass = pass;
    }

    public VerifyResult(boolean pass, String reason) {
        this.pass = pass;
        this.reason = reason;
    }

    public static VerifyResult success() {
        return new VerifyResult(true);
    }

    public static VerifyResult fail(String reason) {
        return new VerifyResult(false, reason);
    }

}
