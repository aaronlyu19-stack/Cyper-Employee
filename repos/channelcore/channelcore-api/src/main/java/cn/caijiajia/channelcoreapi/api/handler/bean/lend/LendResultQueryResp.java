package cn.caijiajia.channelcoreapi.api.handler.bean.lend;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.equity.EquityOrderInfoBO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 借款结果查询响应参数
 *
 * @author liuchenglong
 * @date 2025-02-14 16:35
 */
@Getter
@Setter
@Accessors(chain = true)
public class LendResultQueryResp extends BaseResp {

    private static final long serialVersionUID = 5234805900339334502L;

    /**
     * 借款状态
     * S-借款成功
     * F-借款失败
     * P-借款处理中
     */
    private String lendStatus;
    
    /**
     * 贷中风险审核状态
     * 
     * rejected -审核拒绝
     * audited -审核通过
     * auditing -审核中
     */
    private String auditStatus;

    /**
     * 借款流水号
     */
    private String lendSerial;

    /**
     * 渠道借款流水号
     */
    private String channelLendSerial;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

    /**
     * 借款金额
     */
    private Integer amount;

    /**
     * 借款期数
     */
    private Integer stage;

    /**
     * 放款时间
     */
    private Long lentTime;

    /**
     * 订单年化利率
     */
    private BigDecimal interestRate;

    /**
     * 是否首借订单
     */
    private Indicator firstLoan;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 渠道uid
     */
    private String cuid;
    
    /**
     * 渠道个性化字段
     */
    private String lendInfo;

    /**
     * 剩余可用额度
     */
    private Integer availableLimit;

    /**
     * 银行卡号
     */
    private String bankCardNo;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 权益信息
     */
    private EquityOrderInfoBO equityOrderInfo;

    public static LendResultQueryResp createResp(ResponseEnum responseEnum, LendStatus lendStatus) {
        LendResultQueryResp resultQueryResp = new LendResultQueryResp();
        resultQueryResp.setLendStatus(lendStatus.getStatus());
        resultQueryResp.setCode(responseEnum.getCode());
        resultQueryResp.setMsg(responseEnum.getMsg());
        return resultQueryResp;
    }

    public static LendResultQueryResp createResp(Integer code, String message, LendStatus lendStatus) {
        LendResultQueryResp resultQueryResp = new LendResultQueryResp();
        resultQueryResp.setLendStatus(lendStatus.getStatus());
        resultQueryResp.setCode(code);
        resultQueryResp.setMsg(message);
        return resultQueryResp;
    }

    public static LendResultQueryResp createResp(ResponseEnum responseEnum) {
        LendResultQueryResp resultQueryResp = new LendResultQueryResp();
        resultQueryResp.setCode(responseEnum.getCode());
        resultQueryResp.setMsg(responseEnum.getMsg());
        return resultQueryResp;
    }

}
