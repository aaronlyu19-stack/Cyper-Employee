package cn.caijiajia.channelcore.difference.bairong.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaiRongSigningCardResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 12222212333131332L;
    private int status;
    private String remark;
}
