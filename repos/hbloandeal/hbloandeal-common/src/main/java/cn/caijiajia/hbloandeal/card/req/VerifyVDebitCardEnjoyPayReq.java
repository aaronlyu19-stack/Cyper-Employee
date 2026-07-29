package cn.caijiajia.hbloandeal.card.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyVDebitCardEnjoyPayReq {

    private String cardNo;

    private String bankSource;
}
