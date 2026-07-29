package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import lombok.Getter;
import lombok.Setter;

/**
 * 还款文件
 *
 * @author wangtaotao
 * @date 2024/6/6
 */
@Getter
@Setter
public class HtjrRepayFile extends FileInfo {

    /**
     * oppo用户ID
     */
    private String userId;
    /**
     * oppo借款订单号
     */
    private String transNo;
    /**
     * 合作方订单号
     */
    private String outOrderNo;
    /**
     * oppo还款订单号
     */
    private String repayNo;
    /**
     * 合作方还款订单号
     */
    private String outRepayNo;

    /**
     * 该笔还款总金额（一笔还款对应多期，需多条记录）
     */
    private Long amount;
    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 该期总金额
     */
    private Long termAmount;
    /**
     * 实还本金
     */
    private Long termPrincipal;
    /**
     * 实还利息
     */
    private Long termInterest;
    /**
     * 实还本金罚金
     */
    private Long termPrinPenalty;
    /**
     * 实还利息罚金
     */
    private Long termInterPenalty;
    /**
     * 实还服务费
     */
    private Long termFee;
    /**
     * 实还担保费用
     */
    private Long termInsuranceAmount;
    /**
     * 实还保险费用
     */
    private Long termGuaranteeAmount;
    /**
     * 还款发起来源
     * OPPO（由OPPO发起）
     * OTHER（合作方代扣订单）
     */
    private String repaySource;
    /**
     * 用户还款时间：yyyyMMddHHmmss
     */
    private String repayTime;
    /**
     * 实还溢缴款
     */
    private Long termOverPayment;
    /**
     * 该笔总优惠金额
     */
    private Long reductionAmount;
    /**
     * 实还优惠金额
     */
    private Long termReductionAmount;
    /**
     * 优惠劵码
     */
    private String couponNo;


}
