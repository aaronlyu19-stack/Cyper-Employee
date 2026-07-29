package cn.caijiajia.hbloandeal.card.req;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

@Data
public class UnbindCardV2Req {
    @NotBlank(message = "cardId不能为空")
    private String cardId;
}
