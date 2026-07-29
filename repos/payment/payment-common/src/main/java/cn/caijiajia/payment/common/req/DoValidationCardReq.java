package cn.caijiajia.payment.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author LiLinZhi
 * @date 2017-11-22 下午7:53
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class DoValidationCardReq {

//    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    @NotBlank(message = "cardType 不能为空")
    private String cardType;

    @NotBlank(message = "certificateNo 不能为空")
    private String certificateNo;

    private String certificateType;

    @NotBlank(message = "name 不能为空")
    private String name;

    @NotBlank(message = "mobile 不能为空")
    private String mobile;

    @NotBlank(message = "verfCode 不能为空")
    private String verfCode;

    @NotBlank(message = "transSerial 不能为空")
    private String transSerial;

}
