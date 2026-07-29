package cn.caijiajia.channelcore.difference.liantong.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LiantongSigningCardResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 12222212333101012L;
    /** 校验结果
     * 0 ：成功
     * 1 ： 失败
     *
     * */
    private String result;

    /** 失败原因
     * 失败时必传
     * 结果展示给用户， 请提供友好提示的错误信息
     * */
    private String msg;
}
