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
public class JdPayProperty {

    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;
    /**
     * 协议号
     */
    @NotBlank(message = "agreementNo 不能为空")
    private String agreementNo;
    /**
     * 客户号
     */
    @NotBlank(message = "customerNo 不能为空")
    private String customerNo;
    /**
     * 客户号
     */
    @NotBlank(message = "signKey 不能为空")
    private String signKey;
    /**
     * 客户号
     */
    @NotBlank(message = "md5key 不能为空")
    private String md5key;
    /**
     * 私钥仓库密码
     */
    @NotBlank(message = "keyStorePassWord 不能为空")
    private String keyStorePassWord;
    /**
     * 私钥仓库文件
     */
    @NotNull(message = "priKeyStorePath 不能为空")
    private Path priKeyStorePath;
    /**
     * 公钥文件路径
     */
    @NotNull(message = "pubKeyStorePath 不能为空")
    private Path pubKeyStorePath;
    /**
     * 私钥文件名
     */
    @NotBlank(message = "priKeyStoreName 不能为空")
    private String priKeyStoreName;
    /**
     * 公钥文件名
     */
    @NotBlank(message = "pubKeyStoreName 不能为空")
    private String pubKeyStoreName;
}
