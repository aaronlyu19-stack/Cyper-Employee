package cn.caijiajia.channelcore.difference.yqg.entity.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 洋钱罐授信支持银行查询响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class YqgQueryCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 6670303924147704096L;
    /**
     * 银行卡列表
     */
    @JSONField(name = "bank_card_list")
    private List<BankCard> bankCardList;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BankCard implements Serializable {

        private static final long serialVersionUID = 5834231493799819050L;
        /**
         * 银行代码
         */
        @JSONField(name = "bank_code")
        private String bankCode;
        /**
         * 银行名称
         */
        @JSONField(name = "bank_name")
        private String bankName;
        /**
         * 银行卡号
         */
        @JSONField(name = "bank_card")
        private String bankCard;
    }
}
