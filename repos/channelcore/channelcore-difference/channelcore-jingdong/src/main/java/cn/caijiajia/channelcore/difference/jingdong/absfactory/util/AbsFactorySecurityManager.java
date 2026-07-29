package cn.caijiajia.channelcore.difference.jingdong.absfactory.util;

import cn.caijiajia.channelcore.difference.jingdong.web.filter.util.ClassPathResourceLoader;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.hutool.core.io.resource.ClassPathResource;
import com.wangyin.aks.pdf.util.PKCS12Keystore;
import com.wangyin.aks.security.api.CryptoClientServiceImpl;
import com.wangyin.aks.security.api.util.FileUtil;
import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.xml.bind.DatatypeConverter;
import java.nio.charset.StandardCharsets;
import java.util.List;


/**
 * 工具类
 *
 * @author wangtaotao
 * @date 2024-07-05 10:28
 */
public class AbsFactorySecurityManager {

    private static final Logger LOG = LoggerFactory.getLogger(AbsFactorySecurityManager.class);
    /**
     *
     */
    public PKCS12Keystore KEYSTORE;
    /**
     * 平台公钥
     */
    public String PLATFORM_CER;
    /**
     * 资产私钥密码
     */
    public String ASSETS_SECRET;
    /**
     * 是否初始化证书
     */
    private boolean initialized = false;

    /**
     * 初始化加解密工具
     *
     * @param assetsPfx    资产方私钥证书
     * @param platformCer  云工厂平台公钥证书
     * @param assetsSecret 资产放私钥证书密码
     */
    public void init(String assetsPfx, String platformCer, String assetsSecret) throws Exception {
        LOG.info("资产私钥证书:" + assetsPfx);
        LOG.info("资产私钥密码:" + assetsSecret);
        LOG.info("平台公钥证书:" + platformCer);
        ASSETS_SECRET = assetsSecret;
        final String pfx = Base64.encodeBase64String(ClassPathResourceLoader.loadBytes(assetsPfx));
        KEYSTORE = PKCS12Keystore.getInstance(DatatypeConverter.parseBase64Binary(pfx), assetsSecret);
        PLATFORM_CER = new String(ClassPathResourceLoader.loadBytes(platformCer));
        initialized = true;
    }

    /**
     * 对输入数据进行签名封装。
     * <p>
     * 本函数用于对给定的输入字符串进行数字签名，确保数据的完整性和不可否认性。
     * 签名过程使用预先配置的密钥库和平台证书，确保签名的有效性和可信度。
     *
     * @param input 待签名的字符串。
     * @return 签名后的数据封装格式。
     */
    public String signEnvelop(String input) {
        // 检查SDK是否已初始化，如果没有初始化，则抛出异常。
        if (!initialized) {
            throw new ServiceException("SDK未初始化");
        }
        try {
            // 使用CryptoClientService进行签名操作，传入密钥库、平台证书和输入字符串的字节数组形式。
            CryptoClientServiceImpl cryptoClientService = new CryptoClientServiceImpl();
            return cryptoClientService.signEnvelop(KEYSTORE, PLATFORM_CER, input.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new ServiceException("加密异常", e);
        }
    }

    /**
     * 设计用于解密信封的函数。
     * 该函数首先检查SDK是否已初始化，如果没有初始化，则抛出异常。
     * 接着，它对输入进行验证，如果输入为空或长度为零，则返回空字符串。
     * 函数使用CryptoClientServiceImpl来验证并解密信封，期望解密后的信封包含两个元素。
     * 如果解密过程失败或解密后的信封内容不符合预期格式，则抛出异常。
     * 最后，函数将解密后的第一个元素从Base64格式转换为字符串并返回。
     *
     * @param input 待解密的信封字符串。
     * @return 解密后的第一个元素作为字符串。
     */
    public String designEnvelop(String input) {
        if (!initialized) {
            throw new ServiceException("SDK未初始化");
        }
        if (input == null || input.length() <= 0) {
            return "";
        }
        List<String> decryptEnvelop;
        try {
            decryptEnvelop = new CryptoClientServiceImpl().verifyEnvelop(KEYSTORE, input);
        } catch (Exception e) {
            throw new ServiceException("解密失败", e);
        }
        if (decryptEnvelop == null || decryptEnvelop.size() != 2) {
            throw new ServiceException("解密失败");
        }
        return new String(DatatypeConverter.parseBase64Binary(decryptEnvelop.get(0)));
    }

    /**
     * 获取资源文件绝对路径（公钥证书、私钥）
     *
     * @param fileName 文件名
     * @return 资源路径
     */
    public String getResPath(String fileName) {
        return new ClassPathResource(fileName).getAbsolutePath();
    }

}
