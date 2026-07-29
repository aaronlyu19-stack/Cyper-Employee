package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.OrderStatus;
import cn.caijiajia.loancore.common.type.OrderType;
import cn.caijiajia.loancore.common.type.PostingFlag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;


/**
 * <pre>
 * 资金借据交易对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class OrderFundDO extends BaseDO {
    private String org;
    private String orderId;
    private String custId;
    private String uid;
    private String productCd;
    private String loanAcctNo;
    private String billNo;
    private String stmtNo;
    private String payChannel;
    private OrderType orderType;
    private Integer orderAmt;
    private OrderStatus orderStatus;
    private Integer dealAmt;

    /**
     * 入账时间(系统时间)
     */
    private LocalDateTime dealTime;
    /**
     * 交易日期（外部传入）
     */
    private LocalDate setupDate;
    private LocalDate postDate;
    private PostingFlag postingFlag;
    private String respCode;
    private String respMemo;
    private String origOrderId;
    private String coupInfo;
    private String repayInfo;
    private String extBizOrderId;
    private String extOrderType;
    private String lockTermDetails;

}
