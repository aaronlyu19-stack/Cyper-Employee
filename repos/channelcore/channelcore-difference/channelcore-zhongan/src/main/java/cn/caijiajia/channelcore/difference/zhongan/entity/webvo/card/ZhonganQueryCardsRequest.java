package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganQueryCardsRequest extends ZhonganRequestBody {
    private static final long serialVersionUID = 1121212333430000L;

    @NotBlank(message = "卡类型不能为空")
    private String cardType;

    //授信申请号
    private String outerCreditApplyNo;

}
