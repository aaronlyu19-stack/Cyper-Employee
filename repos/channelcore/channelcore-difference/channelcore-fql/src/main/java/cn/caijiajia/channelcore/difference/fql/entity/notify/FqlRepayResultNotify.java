package cn.caijiajia.channelcore.difference.fql.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 还款结果回调
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlRepayResultNotify extends RestFulRequestBody {


    private static final long serialVersionUID = -5053123532916731256L;
    /**
     * 用户ID
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    private String openId;

    /**
     * 分期乐还款单号
     */
    private String fqlTransId;

    /**
     * 合作方还款单号
     */
    private String partnerTransId;

    /**
     * 还款类型
     * 1-主动还款
     * 2-被动代扣
     * 3-线下还款
     */
    private Integer payType;

    /**
     * 还款单支付状态
     * 1-支付中
     * 2-支付成功
     * 3-支付失败
     */
    private Integer payState;

    /**
     * 还款结果说明
     */
    private String payStateDesc;

    /**
     * 还款金额
     */
    private Double amount;

    /**
     * 还款时间
     * 格式：yyyy-mm-dd hh:mm:ss
     */
    private String repayDate;

    /**
     * 用户绑定银行卡编号
     */
    private String cardIndex;

    /**
     * 卡号后四位
     */
    private String cardNo;

    /**
     * 合作方账单id列表
     */
    private List<Item> repayDetailList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Item implements Serializable {

        private static final long serialVersionUID = 871598399087626634L;
        /**
         * 合作方账单id
         */
        private String partnerRepayId;
    }
}
