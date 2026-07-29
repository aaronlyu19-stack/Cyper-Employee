package cn.caijiajia.channelcore.difference.fql.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 查询银行响应
 *
 * </pre>
 *
 * @author admin
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FqlQueryBankResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -4994403626803959102L;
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
         * 银行卡bin简称
         */
        private String abbr;
        /**
         * 银行名称
         */
        private String bankName;
    }

}
