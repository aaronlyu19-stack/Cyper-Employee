package cn.caijiajia.channelcore.difference.hello.entity.webvo.lend;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloLendSubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563527L;
    /**
     * 哈啰用户唯一标识
     **/
    @NotBlank(message = "‘哈啰用户唯一标识不能为空")
    private String openId;

    /**
     * 借款申请编号
     **/
    @NotBlank(message = "‘借款申请编号不能为空")
    private String loanApplyId;

    /**
     * 授信申请编号
     **/
    @NotBlank(message = "‘授信申请编号不能为空")
    private String creditApplyId;
    /**
     *借款金额（单位:分）
     **/
    @NotNull(message = "‘借款金额不能为空")
    private Integer amount;
    /**
     *期数
     **/
    @NotNull(message = "‘期数不能为空")
    private Integer period;
    /**
     * 借款用途见数据字典
     **/
    @NotBlank(message = "‘借款用途见数据字典不能为空")
    private String purpose;
    /**
     * 还款类型
     **/
    @NotBlank(message = "‘还款类型不能为空")
    private String repayType;
    /**
     * 客户姓名
     **/
    @NotBlank(message = "‘客户姓名不能为空")
    private String custName;
    /**
     * 借款人身份证号
     **/
    @NotBlank(message = "‘借款人身份证号不能为空")
    private String idNo;
    /**
     * 放款卡号
     **/
    private String cardNo;
    /**
     * 银行预留手机号
     **/
    private String bankMobile;
    /**
     * 合作方产品编号
     **/
    private String productId;

    /**
     * 公司名称
     **/
    @NotBlank(message = "公司名称不能为空")
    private String companyName;

    /**
     * 邮箱
     **/
    @NotBlank(message = "‘邮箱不能为空")
    private String email;


}
