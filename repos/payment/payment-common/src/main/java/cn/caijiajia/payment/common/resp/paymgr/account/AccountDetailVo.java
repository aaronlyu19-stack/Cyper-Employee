package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import lombok.*;

import java.util.Date;

/**
 * 账户资料详情
 * @author: wuqingwu
 * @create: 2025/05/20 16:49
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "账户资料对象")
public class AccountDetailVo {

    private String accountId;

    // 社会统一信用代码
    private String socialCreditCode;

    // 营业开始日期
    private Date businessStartDate;

    // 营业结束日期
    private Date businessEndDate;

    // 注册地址
    private String registerAddress;

    // 注册资本
    private Long registerCapital;

    // 联系人手机号
    private String phoneNumber;

    // 法人姓名
    private String legalPersonName;

    // 法人身份证号
    private String legalPersonIdNo;

    // 法人身份证开始日期
    private Date legalPersonIdStartDate;

    // 法人身份证结束日期
    private Date legalPersonIdEndDate;

    // 经办人姓名
    private String agentName;

    // 经办人身份证号
    private String agentIdNo;

    // 经办人身份证开始日期
    private Date agentIdStartDate;

    // 经办人身份证结束日期
    private Date agentIdEndDate;

    // 对公账户名称
    private String corporateAccountName;

    // 对公账户银行卡号
    private String corporateAccountCardNo;

    // 开户行名称
    private String bankName;

    // 开户行行号
    private String bankBranchCode;

    private String extInfo;
    private Date createdAt;
    private Date updatedAt;
}
