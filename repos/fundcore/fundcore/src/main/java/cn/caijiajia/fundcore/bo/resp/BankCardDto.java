package cn.caijiajia.fundcore.bo.resp;

import lombok.*;

/**
 * @author liuhai
 * @Date : 2022/7/26
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankCardDto {
    private String bankCode;
    private String bankName;
    private String cardId;
    private String cardNo;
    private String idNo;
    private String cardHolderName;
    private String cardLast4;
    private String phone;
    private String type;
    private String id;
    private String realName;

    @Override
    public String toString() {
        return "BankCardDto{" +
                "bankCode='" + bankCode + '\'' +
                ", bankName='" + bankName + '\'' +
                ", cardId='" + cardId + '\'' +
                ", cardNo='" + cardNo + '\'' +
                ", idNo='" + idNo + '\'' +
                ", cardHolderName='" + cardHolderName + '\'' +
                ", cardLast4='" + cardLast4 + '\'' +
                ", phone='" + phone + '\'' +
                ", type='" + type + '\'' +
                ", id='" + id + '\'' +
                ", realName='" + realName + '\'' +
                '}';
    }
}
