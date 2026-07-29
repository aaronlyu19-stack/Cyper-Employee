package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import cn.caijiajia.channelcore.difference.skzx.constants.card.BankCode;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * <pre>
 * 360数科智信授信银行卡信息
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
public class SkzxBankCardInfo implements Serializable {

    private static final long serialVersionUID = -1037113260098274598L;
    /**
     * 银行编号
     * @see BankCode
     */
    @NotBlank(message = "银行编号不能为空")
    private String bankCode;
    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    private String idCardNo;
    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String userMobile;
    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空")
    private String userName;
    /**
     * 银行卡号
     */
    @NotBlank(message = "银行卡号不能为空")
    private String bankCardNo;

}
