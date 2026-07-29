package cn.caijiajia.fundcore.enums;

import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

@Getter
@AllArgsConstructor
public enum ApplyTypeEnum {
    SETTLEMENTPROOF("结清证明","Settle","SETTLE"),
    LENDINGPROOF("放款凭证","Lending","LOAN"),
    SUBSTITUTIONPROOF("代偿证明","Substitute","COMPENSATION");


    private String applyName;
    private String applyType;
    private String statusType;

    public static ApplyTypeEnum getByType(String type) {
        for (ApplyTypeEnum apply : values()) {
            if (Objects.equals(apply.getApplyType(), type)) {
                return apply;
            }
        }
        throw new CjjClientException(ErrorResponse.NO_SUPPORT_CODE, "枚举code无法匹配");
    }

    public static ApplyTypeEnum getByName(String name) {
        for (ApplyTypeEnum apply : values()) {
            if (Objects.equals(name, apply.name())) {
                return apply;
            }
        }
        throw new CjjClientException(ErrorResponse.NO_SUPPORT_CODE, "枚举name无法匹配");
    }
}
