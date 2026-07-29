package cn.caijiajia.channelcore.openapi.service.msxj.file;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.EncryptDecryptConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import com.alibaba.fastjson.JSONPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * 马消文件
 * @author wuxiaoxing
 * @date 2024/6/18 19:18
 */
@Service
public class MsxjFileUtils {

    @Autowired
    private EncryptDecryptConfigWrapMapper encryptDecryptConfigWrapMapper;

    /**
     * 使用AES算法加密字节数组。
     *
     * 本方法通过查询配置信息，获取加密所用的SM4密钥，然后使用该密钥对输入的明文字节数组进行AES加密。
     * 加密算法模式为AES/ECB/PKCS5Padding。
     *
     * @param plainText 明文字节数组。
     * @return 加密后的字节数组。如果加密过程中发生异常，则返回null。
     */
    public byte[] encryptByAES(byte[] plainText) {
        try {
            // 根据渠道名和参数类型查询加密解密配置信息。
            EncryptDecryptConfigWithBLOBs encryptDecryptConfig = encryptDecryptConfigWrapMapper.queryByChannelAndType(SystemConstant.MSXJ_ROUTENAME, ParamTypeEnum.REQUEST.name());
            // 从配置信息的扩展字段中提取SM4密钥。
            String sm4key = (String) JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.fileSecretKey");
            // 构建AES密钥对象。
            SecretKeySpec key = new SecretKeySpec(buildAESKey(sm4key), "AES");
            // 初始化加密器，使用AES算法和ECB模式。
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            // 执行加密操作。
            return cipher.doFinal(plainText);
        } catch (Exception ex) {
            // 加密过程中发生异常，打印堆栈跟踪。
            ex.printStackTrace();
        }
        // 异常情况下返回null。
        return null;
    }

    /**
     * 根据字符串生成AES加密所需的密钥。
     *
     * @param keyStr 密钥的字符串形式。
     * @return 生成的密钥的字节数组。
     * @throws NoSuchAlgorithmException 如果AES算法不可用。
     */
    private byte[] buildAESKey(String keyStr) throws NoSuchAlgorithmException {
        // 初始化密钥字节数组
        byte[] key;
        // 实例化AES密钥生成器
        KeyGenerator kgen = KeyGenerator.getInstance("AES");
        // 实例化随机数生成器，用于密钥生成
        SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
        // 使用字符串keyStr的字节作为随机数生成器的种子
        random.setSeed(keyStr.getBytes(StandardCharsets.UTF_8));
        // 初始化密钥生成器，使用128位密钥长度和上述随机数生成器
        kgen.init(128, random);
        // 生成密钥
        SecretKey secretKey = kgen.generateKey();
        // 获取密钥的字节数组形式
        key = secretKey.getEncoded();
        return key;
    }

}
