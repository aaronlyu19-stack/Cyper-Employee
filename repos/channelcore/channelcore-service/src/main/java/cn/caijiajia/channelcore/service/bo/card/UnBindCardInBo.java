package cn.caijiajia.channelcore.service.bo.card;

import lombok.*;

/**
 * 解绑卡Bo
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnBindCardInBo {
    private String serial;
    private String uid;
    private String cardId;
    private String cuid;
    private String cardNo;
    private String channel;
}
