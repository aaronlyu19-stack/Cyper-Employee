package cn.caijiajia.payment.domain.bo.manage;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
@Data
public class KuaiQianPayProperty {
    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;
    /**
     * 终端号
     */
    @NotBlank(message = "terminalId 不能为空")
    private String terminalId;
    /**
     * 私钥文件名
     */
    @NotBlank(message = "priKeyStoreName 不能为空")
    private String priKeyStoreName;
    /**
     * 私钥仓库密码
     */
    @NotBlank(message = "keyStorePassWord 不能为空")
    private String keyStorePassWord;

}
