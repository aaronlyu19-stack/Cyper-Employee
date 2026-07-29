package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 借据文件
 *
 * @author wangtaotao
 * @date 2024/6/6
 */
@Getter
@Setter
public class HtjrLendFile extends FileInfo {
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
     * 借款期数
     */
    private Integer totalTerm;
    /**
     * 借款金额（单位为分）
     */
    private Long loanAmount;
    /**
     * 借款日利率
     */
    private BigDecimal dayRate;
    /**
     * 用户提交借款时间(yyyyMMddHHmmss)
     */
    private String applyTime;
    /**
     * 优惠金额
     */
    private Long termReductionAmount;
    /**
     * 优惠劵码
     */
    private String couponNo;


}
