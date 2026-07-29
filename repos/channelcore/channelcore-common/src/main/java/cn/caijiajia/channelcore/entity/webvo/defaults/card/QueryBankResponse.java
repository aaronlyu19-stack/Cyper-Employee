package cn.caijiajia.channelcore.entity.webvo.defaults.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 查询银行列表响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Data
@NoArgsConstructor
public class QueryBankResponse extends DefaultResponseBody {
    private static final long serialVersionUID = -2742286207132970035L;
    /**
     * 用户ID
     */
    private String userId;
    /**
     * 银行列表
     */
    private List<BankResponse> bankList;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BankResponse {
        /**
         * 银行编号-银行卡开户行（例如：ICBC,CMB等）,还呗支持的银行列表见附录
         */
        private String bankNo;
        /**
         * 银行名称
         */
        private String bankName;
    }

}
