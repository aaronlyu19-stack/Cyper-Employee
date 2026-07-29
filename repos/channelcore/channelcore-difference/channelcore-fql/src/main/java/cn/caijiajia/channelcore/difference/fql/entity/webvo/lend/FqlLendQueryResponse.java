package cn.caijiajia.channelcore.difference.fql.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:13
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlLendQueryResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -6923481022198112739L;
    /**
     * 订单状态
     * 350-放款审核中
     * 360-放款成功
     * 20-放款失败
     * 430-订单结清
     */
    private Integer orderState;

    /**
     * 轮询状态
     * 1-表示轮询有结果
     * 0-表示暂无结果
     */
    private Integer appendixStatus;

    /**
     * 补录协议步骤
     * 1-表示用信1阶段
     * 2-表示用信2阶段
     */
    private Integer appendixStep;

    /**
     * 是否需要补录协议
     * 0-表示不需要
     * 1- 表示需要
     */
    private Integer recheckProtocol;

    /**
     * 鉴权方式
     * 1-需要短信鉴权
     * 2-需要活体鉴权
     * 3-不需要
     * 4 -短信鉴权和活动鉴权都需要
     */
    private Integer authType;

    /**
     * 分期乐交易订单号
     */
    private String fqlOrderId;

    /**
     * 合作方借钱订单号
     */
    private String partnerOrderId;

    /**
     * 借钱金额(本金)
     * 单位：元
     */
    private Double capitalAmount;

    /**
     * 还款方式
     * 默认 90 等额本息
     */
    private Integer repayType;

    /**
     * 借钱用途
     */
    private String usage;

    /**
     * 收款银行图标地址
     */
    private String bankIcon;

    /**
     * 收款银行名称
     */
    private String bankName;

    /**
     * 银行卡后4位
     */
    private String cardNo;

    /**
     * 卡bin简称
     */
    private String abbr;

    /**
     * 月供
     * 单位：元
     */
    private Double monPay;

    /**
     * 分期数
     */
    private Integer fqNum;

    /**
     * 下单时间
     * 格式：yyyy-mm-dd hh:mm:ss
     */
    private String createOrderTime;

    /**
     * 关单时间
     * 格式：yyyy-mm-dd hh:mm:ss
     */
    private String closeTime;

    /**
     * 打款时间
     * 放款成功-360，结清-430必填
     * 格式：yyyy-mm-dd hh:mm:ss
     */
    private String paymentTime;

    /**
     * 订单所使用的优惠券列表
     */
    private List<Discount> discountList;

    /**
     * 资金提供方
     * 放款成功-360，结清-430必填
     * 例：xx银行
     */
    private String fundProvider;

    /**
     * 订单还款状态
     * 未生成账单可以返回0，有账单后必填
     */
    private Integer repayState;

    /**
     * 助贷机构名称
     * 放款成功-360，结清-430必填
     * 例：xx平台
     */
    private String loanPlatform;

    /**
     * 客服电话
     * 例：0755-27889900
     */
    private String servicePhone;

}
