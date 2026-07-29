package cn.caijiajia.hbloandeal.constants;

/**
 * @author weiguangshuai
 * @date 2022/8/11 17:25
 */
public enum LendEvidenceStatusEnum {
    //凭证上传成功未提交
    CREATED,
    //等待凭证提交到客服中心
    TO_BE_CONFIRM,
    //凭证已经提交
    CONFIRM,
    //凭证已经上传但是未提交，已经过期
    EXPIRED,
}
