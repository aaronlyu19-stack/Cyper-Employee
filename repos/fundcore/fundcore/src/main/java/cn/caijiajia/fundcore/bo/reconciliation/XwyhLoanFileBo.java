package cn.caijiajia.fundcore.bo.reconciliation;

import cn.caijiajia.fundcore.annotation.ArrayMappingBean;
import lombok.*;

/**
 * Created by zhanghao on 2019/8/1.
 */
@ToString
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class XwyhLoanFileBo {
    // 对账日期，对账文件产生日期（yyyyMMdd）
    @ArrayMappingBean
    private String priBizDay;

    // 产品编码
    @ArrayMappingBean
    private String productId;

    // 合作伙伴订单编号（默认订单号）
    @ArrayMappingBean
    private String parOrderNo;

    // 新网借据编号
    @ArrayMappingBean
    private String loanNo;

    // 商户编号
    @ArrayMappingBean
    private String merchantId;

    // 放款时间 yyyy-MM-dd HH:MM:SS
    @ArrayMappingBean
    private String loanDate;

    //合同到期时间,该笔借据的结束时间 yyyy-MM-dd
    @ArrayMappingBean
    private String loanEndDate;

    // 用户姓名，脱敏展示
    @ArrayMappingBean
    private String userName;

    // 用户身份证号，脱敏展示
    @ArrayMappingBean
    private String userIdNo;

    // 贷款总额，借据金额（例：1000.00）
    @ArrayMappingBean
    private String loanAmount;

    // 客群标识
    @ArrayMappingBean
    private String userGroup;

    // 执行利率， 年华利率（例：0.085）
    @ArrayMappingBean
    private String exeInterestRate;

    // 还款日, 该笔借据的还款日， 例：28
    @ArrayMappingBean
    private String repaymentDay;

    // 分期期数，不分期为1
    @ArrayMappingBean
    private String loanTerm;

    // 借据状态：使用中
    @ArrayMappingBean
    private String loanStatus;

    // 交易流水号： 放款流水号
    @ArrayMappingBean
    private String serialNo;

    // 放款状态：成功
    @ArrayMappingBean
    private String stageOrderStatus;

    // 备注
    @ArrayMappingBean
    private String comment;
}
