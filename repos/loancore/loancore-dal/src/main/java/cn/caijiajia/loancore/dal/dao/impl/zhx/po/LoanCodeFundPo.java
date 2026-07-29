package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Table;
import java.util.Date;

/**
 * <pre>
 * 资金账务交易码表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/11
 */
@Getter
@Setter
@ToString
@Table(name = "loan_code_fund")
public class LoanCodeFundPo extends BasePo {
    /**
     * 业务主键（唯一）
     */
    private String loanCodeId;
    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 事件
     */
    private String event;
    /**
     * 是否推送台账
     */
    private String sendAccounting;
    /**
     * 借据号
     */
    private String billNo;
    /**
     * 分期号
     */
    private String termId;
    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 账务码code
     */
    private String loanCode;
    /**
     * 账务码名称
     */
    private String loanCodeName;
    /**
     * 成分
     */
    private String balanceComponent;
    /**
     * 交易金额
     */
    private int amount;
    /**
     * 产品
     */
    private String productCd;
    /**
     * 资金包
     */
    private String assetId;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 交易时间
     */
    private Date tradeDate;
    /**
     * 入账时间
     */
    private Date incomeDate;
    /**
     * 借据日切逾期状态
     */
    private String billCutDayExceedStatus;
    /**
     * 出账状态
     */
    private String outAccountStatus;
    /**
     * 是否被代偿
     */
    private String compensatedStatus;
    /**
     * 交易摘要
     */
    private String summary;
    /**
     * 备注
     */
    private String remark;
    /**
     * 扩展信息
     */
    private String extraInfo;

    /**
     * 应结标
     */
    private String dueLabel;
    /**
     * 实结标
     */
    private String actualLabel;
    /**
     * 原业务流水号
     */
    private String oriBizSerial;
}
