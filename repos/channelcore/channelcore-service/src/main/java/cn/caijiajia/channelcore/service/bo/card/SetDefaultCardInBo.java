package cn.caijiajia.channelcore.service.bo.card;
import cn.caijiajia.card.common.constant.CardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SetDefaultCardInBo {
    @NotBlank
    private String uid;
    @NotBlank
    private String cardNo;
    @NotBlank
    private String channel;

    private CardType cardType;
}
