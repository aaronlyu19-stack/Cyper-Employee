package cn.caijiajia.payment.common.req.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 开户提交
 *
 * @author: wuqingwu
 * @create: 2025/04/29 14:18
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "开户提交请求")
public class SubmitOpenAccountReq {

    // 账户编号
    @NotBlank(message = "账户编号不能为空")
    @ApiModelProperty("账户编号")
    private String accountId;

    // 社会统一信用代码
    @NotBlank(message = "社会统一信用代码不能为空")
    @ApiModelProperty("社会统一信用代码")
    private String socialCreditCode;

    // 营业开始日期
    @NotNull(message = "营业开始日期不能为空")
    @ApiModelProperty("营业开始日期")
    private Date businessStartDate;

    // 营业结束日期
    @NotNull(message = "营业结束日期不能为空")
    @ApiModelProperty("营业结束日期")
    private Date businessEndDate;

    // 注册地址
    @NotBlank(message = "注册地址不能为空")
    @ApiModelProperty("注册地址")
    private String registerAddress;

    // 注册资本
    @NotNull(message = "注册资本不能为空")
    @ApiModelProperty("注册资本")
    private Long registerCapital;

    // 联系人手机号
    @NotBlank(message = "联系人手机号不能为空")
    @ApiModelProperty("联系人手机号")
    private String phoneNumber;

    // 法人姓名
    @NotBlank(message = "法人姓名不能为空")
    @ApiModelProperty("法人姓名")
    private String legalPersonName;

    // 法人身份证号
    @NotBlank(message = "法人身份证号不能为空")
    @ApiModelProperty("法人身份证号")
    private String legalPersonIdNo;

    // 法人身份证开始日期
    @NotNull(message = "法人身份证开始日期不能为空")
    @ApiModelProperty("法人身份证开始日期")
    private Date legalPersonIdStartDate;

    // 法人身份证结束日期
    @NotNull(message = "法人身份证结束日期不能为空")
    @ApiModelProperty("法人身份证结束日期")
    private Date legalPersonIdEndDate;

    // 经办人姓名
    @NotBlank(message = "经办人姓名不能为空")
    @ApiModelProperty("经办人姓名")
    private String agentName;

    // 经办人身份证号
    @NotBlank(message = "经办人身份证号不能为空")
    @ApiModelProperty("经办人身份证号")
    private String agentIdNo;

    // 经办人身份证开始日期
    @NotNull(message = "经办人身份证开始日期不能为空")
    @ApiModelProperty("经办人身份证开始日期")
    private Date agentIdStartDate;

    // 经办人身份证结束日期
    @NotNull(message = "经办人身份证结束日期不能为空")
    @ApiModelProperty("经办人身份证结束日期")
    private Date agentIdEndDate;

    // 对公账户名称
    @NotBlank(message = "对公账户名称不能为空")
    @ApiModelProperty("对公账户名称")
    private String corporateAccountName;

    // 对公账户银行卡号
    @NotBlank(message = "对公账户银行卡号不能为空")
    @ApiModelProperty("对公账户银行卡号")
    private String corporateAccountCardNo;

    // 开户行名称
    @NotBlank(message = "开户行名称不能为空")
    @ApiModelProperty("开户行名称")
    private String bankName;

    // 开户行行号
    @NotBlank(message = "开户行行号不能为空")
    @ApiModelProperty("开户行行号")
    private String bankBranchCode;


}
