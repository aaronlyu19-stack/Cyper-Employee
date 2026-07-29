package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.util.Date;

/**
 * <pre>
 * 账务交易码表
 * </pre>
 * Created by wangtaotao on 2024/9/11.
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "loan_code")
public class LoanCodeEntity extends BaseEntity {
    @Basic
    @Column(name = "loan_code_id", nullable = false, length = 50)
    private String loanCodeId;
    @Basic
    @Column(name = "biz_serial", nullable = false, length = 50)
    private String bizSerial;
    @Basic
    @Column(name = "uid", nullable = false, length = 50)
    private String uid;
    @Basic
    @Column(name = "event", nullable = false, length = 50)
    private String event;
    @Basic
    @Column(name = "send_accounting", nullable = false, length = 10)
    private String sendAccounting;
    @Basic
    @Column(name = "bill_no", nullable = true, length = 50)
    private String billNo;
    @Basic
    @Column(name = "term_id", nullable = true, length = 50)
    private String termId;
    @Basic
    @Column(name = "term_no", nullable = true)
    private Integer termNo;
    @Basic
    @Column(name = "loan_code", nullable = false, length = 10)
    private String loanCode;
    @Basic
    @Column(name = "loan_code_name", nullable = false, length = 50)
    private String loanCodeName;
    @Basic
    @Column(name = "balance_component", nullable = false, length = 50)
    private String balanceComponent;
    @Basic
    @Column(name = "amount", nullable = false)
    private int amount;
    @Basic
    @Column(name = "product_cd", nullable = false, length = 50)
    private String productCd;
    @Basic
    @Column(name = "asset_id", nullable = true, length = 50)
    private String assetId;
    @Basic
    @Column(name = "channel", nullable = true, length = 50)
    private String channel;
    @Basic
    @Column(name = "trade_date", nullable = false)
    @Temporal(value = TemporalType.TIMESTAMP)
    private Date tradeDate;
    @Basic
    @Column(name = "income_date", nullable = false)
    @Temporal(value = TemporalType.TIMESTAMP)
    private Date incomeDate;
    @Basic
    @Column(name = "bill_cut_day_exceed_status", nullable = true, length = 10)
    private String billCutDayExceedStatus;
    @Basic
    @Column(name = "out_account_status", nullable = true, length = 50)
    private String outAccountStatus;
    @Basic
    @Column(name = "compensated_status", nullable = true, length = 50)
    private String compensatedStatus;
    @Basic
    @Column(name = "buyback", nullable = true, length = 50)
    private String buyback;
    @Basic
    @Column(name = "summary", nullable = true, length = 2000)
    private String summary;
    @Basic
    @Column(name = "remark", nullable = true, length = 2000)
    private String remark;
    @Basic
    @Column(name = "label_process", nullable = true, length = 50)
    private String labelProcess;
    @Basic
    @Column(name = "label_obtained", nullable = true, length = 50)
    private String labelObtained;
    @Basic
    @Column(name = "label_write_off", nullable = true, length = 50)
    private String labelWriteOff;
    @Basic
    @Column(name = "label_owned", nullable = true, length = 50)
    private String labelOwned;
    @Basic
    @Column(name = "label_handled", nullable = true, length = 50)
    private String labelHandled;
    @Basic
    @Column(name = "loan_type", nullable = false, length = 50)
    private String loanType;
    @Basic
    @Column(name = "extra_info")
    @Lob
    private String extraInfo;
}
