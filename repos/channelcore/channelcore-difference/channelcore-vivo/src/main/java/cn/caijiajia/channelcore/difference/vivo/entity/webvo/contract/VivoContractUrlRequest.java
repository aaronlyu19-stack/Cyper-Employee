package cn.caijiajia.channelcore.difference.vivo.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoContractUrlRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 1253948123219563618L;
    /**
     * vivo用户ID
     **/
    @NotBlank(message = "‘vivo用户ID不能为空")
    private String openId;

    /**
     * vivo用户的授信申请案件编号（授信场景为空）
     **/
    private String creditRefNo;

    /**
     * 使用电子签章协议类型查询时为空
     * 1: 授信
     * 2: 绑卡
     * 3: 借款
     * 4: 还款
     **/
    private String scene;

    /**
     * 060001: 用户服务协议
     * 060002: 个人综合信息授权书
     * 060003: 个人征信查询授权书
     * 060004：委托保证合同
     * 060005：综合授信合同
     * 060006：苏宁消费贷个人借款合同
     * 060007：易付宝服务协议
     * 060008：易付宝快捷支付服务及关联服务协议
     * 060009：易付宝隐私政策
     * 060010：易购会员章程
     **/
    private String protocalType;

    /**
     * 用户授信成功的时间
     **/
    private String creditTime;

    /**
     * 用户姓名
     **/
//    @NotBlank(message = "‘用户姓名不能为空")
    private String name;

    /**
     * 身份证号
     **/
//    @NotBlank(message = "‘身份证号不能为空")
    private String idNo;

    /**
     * 手机号
     **/
//    @NotBlank(message = "‘手机号不能为空")
    private String phoneNumber;

    /**
     * 借款金额
     **/
    private String transAmt;

    /**
     * 借款期数
     **/
    private String installTotalCnt;

    /**
     * 还款日
     **/
    private String repayDate;

    /**
     * 还款方式
     **/
    private String repaymentMethod;

    /**
     * 收款银行卡号
     **/
    private String bankCardNo;

    /**
     * 担保费率
     **/
    private String guaranteeInterest;

    /**
     * 担保费总金额
     **/
    private String guaranteeTotalFee;

    /**
     * 联系人所在地址
     **/
    private String contactAddress;

    /**
     * 年利率
     **/
    private String yearInterest;

    /**
     * 收款银行卡对应的姓名
     **/
    private String custName;

    /**
     * 收款银行机构名称
     **/
    private String bankName;

    /**
     * 借款用途默认值
     **/
    private String loanPurpose;

    /**
     * vivo借据流水号,用于获取贷后协议url（关联已签章协议）
     **/
    private String transRefNo;



}
