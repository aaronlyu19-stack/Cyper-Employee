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
public class AllInPayProperty {
    /**
     * 用户名
     */
    @NotBlank(message = "userName 不能为空")
    private String userName;
    /**
     * 用户密码
     */
    @NotBlank(message = "userPass 不能为空")
    private String userPass;
    /**
     * 私钥仓库文件
     */
    @NotNull(message = "priKeyStorePath 不能为空")
    private Path priKeyStorePath;
    /**
     * 私钥仓库密码
     */
    @NotBlank(message = "keyStorePassWord 不能为空")
    private String keyStorePassWord;
    /**
     * 公钥仓库文件
     */
    @NotNull(message = "pubKeyStorePath 不能为空")
    private Path pubKeyStorePath;
    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;
}
