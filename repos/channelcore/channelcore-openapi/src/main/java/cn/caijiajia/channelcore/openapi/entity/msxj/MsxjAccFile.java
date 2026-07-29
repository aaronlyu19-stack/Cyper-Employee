package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * <pre>
 * 马上消费账户文件
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/6/6
 */
@Getter
@Setter
public class MsxjAccFile extends FileInfo {

    //	合作方编码
    private String partnerCode = "DC_HB";
    //	用户标识
    private String uniqueId;
    //	申请单号
    private String applyNo;
    //	账户状态 001 正常;002 逾期;005 客户关户;006 过期
    private String accountStatus;
    //	冻结状态 001:临时冻结，002:永久冻结
    private String freezeStatus;
    //	账户总额度 审批额度
    private BigDecimal acctAmt;
    //	利率
    private BigDecimal loanRate;
    //	剩余额度（账户可用额度）
    private BigDecimal availableAmt;
    //	剩余未还本金 剩余所有未还本金=所有放款本金-已还本金
    private BigDecimal remainPrincipal;
    //	剩余未还总金额  剩余所有未还总额=所有放款本金+所有息费-已还本金息费
    private BigDecimal remainAmt;
    //	待还金额 当前合同下借据已出未还，如无已出未还则传最近一期待还
    private BigDecimal unpaidAmt;
    //	溢缴款 如无就传0.0000
    private BigDecimal excessAmt;
    //	逾期本金 如无就传0.0000，逾期未还的本金
    private BigDecimal overduePrincipal;
    //	逾期总欠款 如无就传0.0000，逾期未还的总欠款
    private BigDecimal overduePaidAmt;
    //	催收逾期天数 取最早一笔逾期借据的时间，如无就传0，当前已还不需催收就更新为0
    private Integer cpd = 0;
    //	逾期天数 取当前最早一笔逾期借据统计逾期天数，如当前已不逾期，更新为0
    private Integer dpd = 0;
    //	逾期起始日期 逾期的起始日期，没有逾期可不传 2023-09-26
    private String overdueDate;
    //	账户开户时间 授信额度输出时间 2023-09-26
    private String beginDate;
    //	入催起始日期 取最早一笔逾期借据入催的时间 2023-09-26
    private String collectionDate;
    //	账户结束日期 额度有效期到期时间，永久有效传空 2023-09-26
    private String endDate;
    //	实际关户时间 2023-09-26 12:30:40
    private String closeDate;
    /**
     * 首个账单日
     * 无账单日或非统一账单日可为空,最近一个待还的账单日
     * 2023-09-26
     */
    private String billDate;
    /**
     * 上个账单日
     * 无账单日或非统一账单日可为空，上一个应还账单日
     * 2023-09-26
     */
    private String lastBillDate;
    /**
     * 下个账单日
     * 无账单日或非统一账单日可为空，下一个待还账单日
     * 2023-09-26
     */
    private String nextBillDate;
    /**
     * 当前还款日
     * 非统一还款日、 只开户未放款可为空， 当前最近的一个还款日
     * 2023-09-26
     */
    private String repayDate;
    /**
     * 上个还款日
     * 非统一还款日、只开户未放款可为空，上次应还款日
     * 2023-09-26
     */
    private String lastRepayDate;
    /**
     * 下个还款日
     * 非统一还款日、只开户未放款可为空，如只开户未放款可为空
     * 2023-09-26
     */
    private String nextRepayDate;

}
