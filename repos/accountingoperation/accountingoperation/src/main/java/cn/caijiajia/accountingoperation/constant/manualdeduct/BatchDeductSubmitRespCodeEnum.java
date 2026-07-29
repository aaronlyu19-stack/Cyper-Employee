package cn.caijiajia.accountingoperation.constant.manualdeduct;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BatchDeductSubmitRespCodeEnum {

    S("200","提交成功"),
    F("500","提交失败");
    private String code;
    private String desc;
}
