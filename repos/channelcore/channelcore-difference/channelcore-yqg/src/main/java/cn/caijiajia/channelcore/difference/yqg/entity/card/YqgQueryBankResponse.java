package cn.caijiajia.channelcore.difference.yqg.entity.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 洋钱罐授信已绑卡查询响应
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
public class YqgQueryBankResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -7728525807204181440L;
    /**
     * 信用卡银行列表
     */
    @JSONField(name = "credit_bank_card_list")
    private List<BankCard> creditBankCardList;
    /**
     * 储蓄卡银行列表
     */
    @JSONField(name = "deposit_bank_card_list")
    private List<BankCard> depositBankCardList;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BankCard implements Serializable {

        private static final long serialVersionUID = 5117251821387132608L;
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
         * 备注
         */
        @JSONField(name = "remark")
        private String remark;
    }
}
