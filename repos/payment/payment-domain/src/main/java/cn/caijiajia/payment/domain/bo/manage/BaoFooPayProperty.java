package cn.caijiajia.payment.domain.bo.manage;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.nio.file.Path;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
@Data
public class BaoFooPayProperty {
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
     * 私钥文件路径
     */
    @NotNull(message = "priKeyStorePath 不能为空")
    private Path priKeyStorePath;
    /**
     * 公钥文件路径
     */
    @NotNull(message = "pubKeyStorePath 不能为空")
    private Path pubKeyStorePath;
    /**
     * 私钥仓库密码
     */
    @NotBlank(message = "keyStorePassWord 不能为空")
    private String keyStorePassWord;


}
