package cn.caijiajia.channelcore.difference.aqy.entity.webvo.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 查询银行响应
 *
 * </pre>
 *
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AqyQueryBankResponse extends DefaultResponseBody {

    private static final long serialVersionUID = 2507479948818359817L;

    /**
     * 银行列表
     */
    private List<Bank> bankList;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static final class Bank {
        /**
         * 银行编码
         */
        private String bankNo;
        /**
         * 银行名称
         */
        private String bankName;
    }

    @Builder(builderMethodName = "aqyQueryBankResponseBuilder")
    public AqyQueryBankResponse(String result, String reasonCode, String reasonMsg, List<Bank> bankList) {
        super(result, reasonCode, reasonMsg);
        this.bankList = bankList;
    }
}
