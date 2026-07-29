package cn.caijiajia.channelcore.difference.tckj.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 58同城查询银行响应
 *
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
public class TckjQueryBankResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 8359485761218402933L;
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
        private String bankCode;
        /**
         * 银行名称
         */
        private String bankName;
        /**
         * 单笔交易限额
         * 单位：分
         */
        private Integer limitPerTrade;
        /**
         * 单日交易限额
         * 单位：分
         */
        private Integer limitPerDay;
    }
}
