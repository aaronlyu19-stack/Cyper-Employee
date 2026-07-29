package cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend;

import lombok.*;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 16:18
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankCardInfo implements Serializable {
    private static final long serialVersionUID = 4410837342706968696L;
    /**
     * 银行编号
     */
    @NotBlank(message = "银行编号必填")
    private String bankCode;

    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号必填")
    private String idCardNo;

    /**
     * 手机号
     */
    @NotBlank(message = "手机号必填")
    private String userMobile;

    /**
     * 姓名
     */
    @NotBlank(message = "姓名必填")
    private String userName;

    /**
     * 银行卡号
     */
    @NotBlank(message = "银行卡号必填")
    private String bankCardNo;
}
