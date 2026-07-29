package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 甜橙分期查询银行响应
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class TcfqQueryBankResponse extends DefaultResponseBody {

    private static final long serialVersionUID = 5746302811857783532L;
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

    @Builder(builderMethodName = "tcfqQueryBankResponseBuilder")
    public TcfqQueryBankResponse(String result, String reasonCode, String reasonMsg, List<Bank> bankList) {
        super(result, reasonCode, reasonMsg);
        this.bankList = bankList;
    }
}
