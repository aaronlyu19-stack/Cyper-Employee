package cn.caijiajia.channelcore.difference.skzx.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 360数科智信绑卡请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxBindCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 6869594298997162663L;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String userId;
    /**
     * 绑卡申请单号
     */
    @NotBlank(message = "绑卡申请单号不能为空")
    private String certificationApplyNo;
    /**
     * 银行卡号
     */
    @NotBlank(message = "银行卡号不能为空")
    private String bankCardNo;
    /**
     * 银行编号
     */
    @NotBlank(message = "银行编号不能为空")
    private String bankCode;
    /**
     * 姓名
     */
    @NotBlank(message = "用户姓名不能为空")
    private String userName;
    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    private String idCardNo;
    /**
     * 银行预留手机号
     */
    @NotBlank(message = "银行预留手机号不能为空")
    private String userMobile;
    /**
     * 绑卡相关协议签署时间
     * yyyyMMddHHmmss
     */
    @NotBlank(message = "绑卡的卡类型不能为空")
    private String agreementTime;
    /**
     * 鉴权代码
     * 授信环节为空
     * 借款环节回传 3.3.1 借款试算输出参数鉴权代码，LEND_前缀
     * 还款环节回传 3.4.1 还款试算输出参数鉴权代码，REPAY_前缀
     */
    private String certificationCode;


}
