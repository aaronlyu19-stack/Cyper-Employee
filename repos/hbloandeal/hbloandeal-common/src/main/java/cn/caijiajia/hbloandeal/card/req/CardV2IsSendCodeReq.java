package cn.caijiajia.hbloandeal.card.req;

import lombok.*;

/**
 * Created by luzhenyu on 2018/04/17
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardV2IsSendCodeReq {

    /** 放款银行 */
    private String bank;

    /** 放款机构产品ID */
    private String assetId;

    private String cardId;

}
