package cn.caijiajia.repayfront.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DefaultDebitCardInfo {

    private String debitCardLogo;

    private String debitCardName;

    private String shortCardNo;

    private String cardNo;

    private String cardId;

    private String bankName;

}