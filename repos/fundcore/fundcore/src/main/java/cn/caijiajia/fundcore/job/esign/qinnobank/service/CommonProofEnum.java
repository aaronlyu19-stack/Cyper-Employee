package cn.caijiajia.fundcore.job.esign.qinnobank.service;

import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

@Getter
@AllArgsConstructor
public enum CommonProofEnum {
    SETTLE("结清证明"),
    LOAN("放款凭证"),
    COMPENSATION("代偿证明");


    private String applyName;

    public static CommonProofEnum getByName(String name) {
        for (CommonProofEnum apply : values()) {
            if (Objects.equals(name, apply.name())) {
                return apply;
            }
        }
        throw new CjjClientException(ErrorResponse.NO_SUPPORT_CODE, "枚举name无法匹配" + name);
    }
}
