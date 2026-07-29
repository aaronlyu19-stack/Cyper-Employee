package cn.caijiajia.channelcore.difference.vivo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SceneCodeEnum {

    APPLY_STEP("申请环节"),
    LOAN_STEP("借款环节"),
    REGISTER_STEP("注册环节"),
    BINDCARD_STEP("绑卡环节");

    private String desc;


}
