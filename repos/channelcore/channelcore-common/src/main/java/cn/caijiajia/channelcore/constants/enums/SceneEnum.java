package cn.caijiajia.channelcore.constants.enums;

import org.assertj.core.util.Lists;

import java.util.List;

/**
 * 功能描述：
 * 同步文件场景
 * @author 夏宇
 * @date 2024/8/25 16:58
 */
public enum SceneEnum {
    /**
     * 授信场景
     */
    APPLY,

    /**
     * 贷中授信
     */
    LOAN_APPLY,
    /**
     * 调额
     */
    ADJUST_LIMIT,

    /**
     * 借款成功
     */
    LEND_SUCCESS,

    /**
     *  借款失败
     */
    LEND_FAILED,

    /**
     * 假小贷
     */
    LOAN_FBP,

    /**
     * 补件
     */
    SUPPLEMENT,

    /**
     * 协议同步
     */
    CONTRACT_SYNC,
    /**
     * 凭证同步
     */
    CERT_SYNC,
    ;

    public static final List<SceneEnum> CREDIT_SCENE = Lists.newArrayList(APPLY, LOAN_APPLY);
    public static final List<SceneEnum> LEND_SCENE = Lists.newArrayList(LEND_SUCCESS, LEND_FAILED, LOAN_FBP);
}
