package cn.caijiajia.channelcore.difference.zhx.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ZhxLendSubmitRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 106167380123549081L;
    @NotBlank(message = "用户id不为空")
    private String userId;

    @NotBlank(message = "借款订单号不为空")
    private String thirdOrderNo;

    /**产品id */
    private String productId;

    @NotNull(message = "借款金额不为空")
    private Integer amount;

    @NotNull(message = "借款期数不为空")
    private Integer stage;

    private Integer termUnit;
    @NotBlank(message = "借款用途不为空")
    private String loanPurpose;

    /**银行卡号 */
    private String bankCard;

    /**银行编码 */
    private String bankCode;

    /**银行名称 */
    private String bankName;

    /**验证码 */
    private String verifyCode;

    /**扩展属性 */
    private Map<String,Object> extendInfo;

    /**用户姓名 */
    private String name;

    /**预留手机号 */
    private String mobile;

    /**身份证号 */
    private String certificateNo;
    /** 账户交易类型  **/
    private String businessType;
    /**
     * 优惠券ID
     */
    private String couponId;

    /**
     * 授信流水号
     */
    private String applyNo;

}
