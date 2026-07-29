package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * <pre>
 * 马上消费还款文件
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/6/6
 */
@Getter
@Setter
public class MsxjRepayFile extends FileInfo {

    /**
     * 合作方编码
     */
    private String partnerCode = "DC_HB";
    /**
     * 还款流水号
     */
    private String repayNo;
    /**
     * 合作方还款流水号
     */
    private String partnerRepayNo;
    /**
     * 用户标识
     */
    private String uniqueId;
    /**
     * 申请单号
     */
    private String applyNo;
    /**
     * 提现流水号
     */
    private String loanNo;
    /**
     * 还款日期
     * 提交还款的日期
     */
    private String repayDate;
    /**
     * 入账时间
     * 合作方每一笔还款的还款成功的时间。（这笔还款订单成功的时间，跟期次无关）
     */
    private String repayNoticeTime;
    /**
     * 还款方式
     * 001 主动还款;002 批扣;003 单笔划扣;004 豁免;005线下还款;006豁免应还（减免还款计划);999 其他
     */
    private String repayMode;
    /**
     * 还款type
     * 001合同级还款;002指定借据还款;003借据提前结清
     */
    private String repayType = "002";
    /**
     * 还款卡type
     * 001银行卡;002 支付宝;003 微信
     */
    private String cardType = "001";
    /**
     * 还款卡号
     */
    private String cardNo;
    /**
     * 还款银行卡名称
     */
    private String bankName;
    /**
     * 还款银行卡编码
     */
    private String bankCode;
    /**
     * 还款总本金
     * 如无可传0.0000
     */
    private BigDecimal repayCapital;
    /**
     * 还款总利息
     */
    private BigDecimal repayInterest;
    /**
     * 还款服务费
     */
    private BigDecimal repaySvcFee;
    /**
     * 还款手续费（提现手续费）
     */
    private BigDecimal repayCashFee;
    /**
     * 还款结清手续费
     */
    private BigDecimal repaySettleFee;
    /**
     * 还款保费
     */
    private BigDecimal repayInsuFee;
    /**
     * 还款总罚息
     */
    private BigDecimal repayPenaltyInt;
    /**
     * 其他费项
     */
    private BigDecimal repayOtherFee;
    /**
     * 是否逾期还款
     * 1逾期0非逾期
     */
    private Integer overduePay = 0;
    /**
     * 是否全额还款
     * 1全额还0部分还;全额还判断：指借据已出账金额/合同已出账金额，是否全额还款。
     */
    private Integer fullRepay;


}
