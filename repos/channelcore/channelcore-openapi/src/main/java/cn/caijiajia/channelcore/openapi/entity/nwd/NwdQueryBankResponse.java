package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * <pre>
 * 你我贷绑卡签约查询响应类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Getter
@Setter
public class NwdQueryBankResponse implements Serializable, cn.caijiajia.channelcore.facade.Response {

    private static final long serialVersionUID = 4007083990794265552L;
    /**
     * 储蓄卡银行列表
     */
    private List<Bank> banks = new ArrayList<>();

    /**
     * 银行信息
     */
    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Bank implements Serializable {

        private static final long serialVersionUID = -8405496753858819606L;
        /**
         * 银行代码
         */
        private Integer code;
        /**
         * 银行名称
         */
        private String name;
    }
}
