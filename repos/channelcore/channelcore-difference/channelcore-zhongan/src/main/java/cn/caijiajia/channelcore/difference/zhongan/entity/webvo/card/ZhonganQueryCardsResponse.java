package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganQueryCardsResponse {

    private String bankCode;

    private String bankName;

    private String cardNo;

    private String isRelationCard;

    private String certiNo;

    private String name;

    private String mobile;

    private String status;
}
