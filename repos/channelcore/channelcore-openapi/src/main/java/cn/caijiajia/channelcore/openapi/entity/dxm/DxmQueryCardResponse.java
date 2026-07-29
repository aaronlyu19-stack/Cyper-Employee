package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 授信申请审核结果回调通知
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/14
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmQueryCardResponse implements Serializable {


    private static final long serialVersionUID = -2626429268903108580L;

    /**
     * 最近使用银行卡（含绑定、用
     * 信、还款），存在绑定卡时必
     * 返
     */
    private String hotBankcard;

    /**
     * 绑卡列表，类型为 List，字段
     * 参考 BankcardInfo
     */
    private List<BankcardInfo> bankcardList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BankcardInfo implements Serializable {
        private static final long serialVersionUID = 1723518470668988851L;
        /**
         * 银行卡号
         */
        private String bankcard;
        /**
         * 银行名称
         */
        private String bankName;
        /**
         * 银行编码（参考“7.3 银行编码”）
         */
        private String bankcode;
        /**
         * 绑卡手机号
         */
        private String phone;

        /**
         * 卡类型：
         * 1-储蓄卡（仅支持储蓄卡）
         */
        @Builder.Default
        private Integer cardType = 1;
        /**
         * 单笔提现限额(单位：分)，-1
         * 表示无限额
         */
        @Builder.Default
        private Long loanSingleLimit = -1L;
        /**
         * 单笔还款限额(单位：分)，-1
         * 表示无限额
         */
        @Builder.Default
        private Long repaySingleLimit = -1L;
        /**
         * 单日提现限额(单位：分)，-1
         * 表示无限额
         */
        @Builder.Default
        private Long loanDailyLimit = -1L;
        /**
         * 单日还款限额(单位：分)，-1
         * 表示无限额
         */
        @Builder.Default
        private Long repayDailyLimit = -1L;
    }

}
