package cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.rsa;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
 import java.util.Base64;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.util.Enumeration;

/**
 * <b>公私钥读取工具</b><br>
 * <br>
 *
 * @author 行者
 * @version 4.1.0
 */
@Slf4j
final class RsaReadUtil {

    private static final String EXCEPTION_READ_PRIVATE_KEY_ERROR = "解析文件，读取私钥失败";
    private static final PayLog PAY_LOG = PayLog.of(log);

    private RsaReadUtil() {
    }

    /**
     * 根据Cer文件读取公钥
     */
    static PublicKey getPublicKeyFromFile(Path pubCerPath) {
        FileInputStream pubKeyStream = null;
        try {
            pubKeyStream = new FileInputStream(pubCerPath.toFile());
            byte[] reads = new byte[pubKeyStream.available()];
            pubKeyStream.read(reads);
            return getPublicKeyByText(new String(reads));
        } catch (IOException e) {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.BAOFOOPAY_ENCRYPT_KEY_ERROR, e);
        } finally {
            if (pubKeyStream != null) {
                try {
                    pubKeyStream.close();
                } catch (Exception e) {
                    PAY_LOG.warn(e, "宝付内部异常");
                }
            }
        }
    }

    /**
     * 根据私钥路径读取私钥
     */
    static PrivateKey getPrivateKeyFromFile(Path pfxPath, String priKeyPass) {
        InputStream priKeyStream = null;
        try {
            priKeyStream = new FileInputStream(pfxPath.toFile());
            byte[] reads = new byte[priKeyStream.available()];
            priKeyStream.read(reads);
            return getPrivateKeyByStream(reads, priKeyPass);
        } catch (Exception e) {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.BAOFOOPAY_ENCRYPT_KEY_ERROR, e);
        } finally {
            if (priKeyStream != null) {
                try {
                    priKeyStream.close();
                } catch (Exception e) {
                    PAY_LOG.warn(e, EXCEPTION_READ_PRIVATE_KEY_ERROR);
                }
            }
        }
    }

    /**
     * 根据公钥Cer文本串读取公钥
     */
    private static PublicKey getPublicKeyByText(String pubKeyText) {
        try {
            CertificateFactory certificateFactory = CertificateFactory.getInstance("X509");
            BufferedReader br = new BufferedReader(new StringReader(pubKeyText));
            String line;
            StringBuilder keyBuffer = new StringBuilder();
            while ((line = br.readLine()) != null) {
                if (!line.startsWith("-")) {
                    keyBuffer.append(line);
                }
            }
            Certificate certificate = certificateFactory.generateCertificate(new ByteArrayInputStream(Base64.getDecoder().decode(keyBuffer.toString())));
            return certificate.getPublicKey();
        } catch (IOException | CertificateException e) {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.BAOFOOPAY_ENCRYPT_KEY_ERROR, e);
        }
    }

    /**
     * 根据PFX私钥字节流读取私钥
     */
    private static PrivateKey getPrivateKeyByStream(byte[] pfxBytes, String priKeyPass) {
        try {
            KeyStore ks = KeyStore.getInstance("PKCS12");
            char[] charPriKeyPass = priKeyPass.toCharArray();
            ks.load(new ByteArrayInputStream(pfxBytes), charPriKeyPass);
            Enumeration<String> aliasEnum = ks.aliases();
            String keyAlias = null;
            if (aliasEnum.hasMoreElements()) {
                keyAlias = aliasEnum.nextElement();
            }
            return (PrivateKey) ks.getKey(keyAlias, charPriKeyPass);
        } catch (IOException | KeyStoreException | NoSuchAlgorithmException | CertificateException | UnrecoverableKeyException e) {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.BAOFOOPAY_ENCRYPT_KEY_ERROR, e);
        }
    }
}
