import cn.caijiajia.framework.global.GlobalConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;

import javax.crypto.Cipher;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

public class SecurityDemo {
//    private static final int MAX_ENCRYPT_BLOCK = 117,//RSA最大加密明文大小
//            MAX_DECRYPT_BLOCK = 128; // rsa 长度为2048时，这个地方得是256
//
//    public static void main(String[] args)  {
//        try {
//            //接收方的公钥加密报文
//            String publicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCG5KmUtGzTwCsKtvEK4sKbSjz231adxyYaC3tZToDZmMxW0FcyGgRTkiQUCLiF/4U14tlfLPOBX9ueOCM6mjO8DUdyG4hlvR/NggLK6GonDF7i3aCGjDNa7+gGgUV9Ucn1QV6suq9g8InUlCLOKd6MsopeNsMlBWgVUEaVA0PdjwIDAQAB";
//            //接收方的私钥用于解密
//            String privateKey = "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAIbkqZS0bNPAKwq28QriwptKPPbfVp3HJhoLe1lOgNmYzFbQVzIaBFOSJBQIuIX/hTXi2V8s84Ff2544IzqaM7wNR3IbiGW9H82CAsroaicMXuLdoIaMM1rv6AaBRX1RyfVBXqy6r2DwidSUIs4p3oyyil42wyUFaBVQRpUDQ92PAgMBAAECgYBiZNC9w43ON1IuEptoUVeaZmBpwycvF2DXhqCG2BhsoGQMvxObXBbjzqm6Y1IVi/jjAYGFRwinygAsPM6VpH0vEXHPvXvnlVpiTKi88d9RJMIwkxCcbInJvosZ7BdoUsscDh5g3Q6S00lGoI5an7CfMy/bZRBpbyM56Rz1NWgfQQJBANHxowoNvGRrhBunl9jTHcnMuDOmn3g4OT6exz9LoTSBdO6IDCn+fVhUf4mz6HFogpcREiucBcsqpf7Ng5oxkZcCQQCkfDXDbHQsX8MYtgPbXVrv6WKQx2qjchcsUpsB4Lsi0BRmJZx0lwNqeXCp7V7CMK9TtV5aeZ8csnj0rx8mYaLJAkEArH1AfCEe+M6RQvtmOeHypntJmD485VQkTDu97lYgA3idbuFeRR5vM6RxCN1Ei/DW4nFHIYdWBz9qFLgbeRNizwJACmu0HEVqtsT6Xz5o0CUB9eEbVYDMyL4Zqb0yBNRwBqyYHkCTwO8wUDaRZLKdJkBfWzZKXAEIi5DjCN1vY8cbwQJBAMb0zm1Vit1oOHWRY0oJH6KEHwcmGN6wZjAYtxPx4Qb0GEuoOkBCFNuQMyZNeJSEn0pRkkSteeVEFq7MZNkVBEs=";
//
//
//            JSONObject reqBody = new JSONObject();
//            reqBody.put("requestNo", "e37f065afc0540b0a2bf9ce82ce15d13");
//            reqBody.put("requestTime", "1627010809");
//            reqBody.put("partner", "TCJR");
//            reqBody.put("bizContent", "{\"idNo\":\"dddf79f531fe2624f9d94237d6bfef1b\",\"userId\":\"dddf79f531fe2624f9d94237d6bfef1b\"}");
//            //reqBody.put("sign", "f434100ba4b3444925d4375e7e670728");
//            System.out.println("请求明文数据:\n" + JSON.toJSONString(reqBody, true));
//            //请求方用接收方公钥加密报文
//            encrypt(reqBody, publicKey);//请求方加密
//            System.out.println("http请求body:\n" + JSON.toJSONString(reqBody, true));
//            //接收方用自己的私钥解密报文
//            // JSONObject reqBody=JSONObject.parseObject("{    \"bizContent\": \"VaCCbDOhXQoHJDiOlcq8NAyaUD61rdkUhYh6FCrAhFEdPC9LmgLSZFzax4Ax6fRaYLrKW2qLZqGTw+6piH5ekDCdeyWvj0RXx4e44ZwtFN0YzRLpS330AfjyyNh9t1eeqosBtB+0PvZpQX4bOQMTH7QXEDdYxuJ2qxkdZalWFZU=\",    \"partner\": \"TCJR\",    \"requestNo\": \"e37f065afc0540b0a2bf9ce82ce15d13\",    \"requestTime\": \"1627010809\",    \"sign\": \"f434100ba4b3444925d4375e7e670728\"}");
//            decrypt(reqBody, privateKey);//接收方解密
//            System.out.println("已解密请求数据:\n" + JSON.toJSONString(reqBody, true));
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//
//    }
//
//    public static JSONObject decrypt(JSONObject input, String privateKey) throws Exception {
//        String sign = input.getString("sign");
//        //移除sign
//        if (input.containsKey("sign")) {
//            input.remove("sign");
//        }
//        //排序
//        String sortedByASCLL = JSON.toJSONString(input, SerializerFeature.MapSortField);
//        String mySign;
//        try {
//            mySign = md5Hex(sortedByASCLL, GlobalConstants.UTF_8);
//        } catch (Exception e) {
//            throw new RuntimeException("生成签名失败", e);
//        }
//        if (mySign.equals(sign)) {
//            String decryptBizContent = null;
//            try {
//                decryptBizContent = decryptBiz(input.getString("bizContent"), privateKey);
//            } catch (Exception e) {
//                throw new RuntimeException("解密业务报文失败", e);
//            }
//            input.put("bizContent", decryptBizContent);
//        } else {
//            throw new RuntimeException("验签失败");
//        }
//        return input;
//    }
//
//    public static JSONObject encrypt(JSONObject output, String publicKey) throws Exception {
//        //加密业务报文
//        String encryptBizContent = null;
//        try {
//            encryptBizContent = encryptBiz(output.getString("bizContent"), publicKey);
//        } catch (Exception e) {
//            throw new RuntimeException("加密业务报文失败", e);
//        }
//        output.put("bizContent", encryptBizContent);
//        //如果存在sign，移除sign
//        if (output.containsKey("sign")) {
//            output.remove("sign");
//        }
//        //排序
//        String sortedByASCLL = JSON.toJSONString(output, SerializerFeature.MapSortField),
//                sign = null;
//        //加签名
//        try {
//            sign = md5Hex(sortedByASCLL, GlobalConstants.UTF_8);
//        } catch (Exception e) {
//            throw new RuntimeException("签名失败", e);
//        }
//        output.put("sign", sign);
//        return output;
//    }
//
//    /**
//     * 私钥解密业务报文
//     *
//     * @param content    密文
//     * @param privateKey 私钥
//     * @return 解密后的字符串
//     */
//    public static String decryptBiz(String content, String privateKey) throws Exception {
//        PrivateKey prikey = getPrivateKey(privateKey);
//        Cipher cipher = Cipher.getInstance("RSA");
//        cipher.init(Cipher.DECRYPT_MODE, prikey);
//        InputStream ins = new ByteArrayInputStream(Base64.decodeBase64(content));
//        ByteArrayOutputStream writer = new ByteArrayOutputStream();
//        // rsa解密的字节大小最多是256，将需要解密的内容，按256位拆开解密
//        byte[] buf = new byte[MAX_DECRYPT_BLOCK];
//        int bufl;
//        while ((bufl = ins.read(buf)) != -1) {
//            byte[] block = null;
//            if (buf.length == bufl) {
//                block = buf;
//            } else {
//                block = new byte[bufl];
//                for (int i = 0; i < bufl; i++) {
//                    block[i] = buf[i];
//                }
//                ;
//            }
//            ;
//            writer.write(cipher.doFinal(block));
//        }
//        ;
//        return new String(writer.toByteArray(), Charset.defaultCharset());
//    }
//
//    /**
//     * 公钥加密业务报文
//     *
//     * @param content   明文
//     * @param publicKey 公钥
//     * @return base64(加密后的byte[])
//     */
//    public static String encryptBiz(String content, String publicKey) throws Exception {
//        PublicKey pubKey = getPublicKey(publicKey);
//        // 对数据加密
//        Cipher cipher = Cipher.getInstance("RSA");
//        cipher.init(Cipher.ENCRYPT_MODE, pubKey);
//        byte[] data = content.getBytes("utf-8");
//        int inputLen = data.length;
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        int offSet = 0;
//        byte[] cache;
//        int i = 0;
//        // 对数据分段加密
//        while (inputLen - offSet > 0) {
//            if (inputLen - offSet > MAX_ENCRYPT_BLOCK) {
//                cache = cipher.doFinal(data, offSet, MAX_ENCRYPT_BLOCK);
//            } else {
//                cache = cipher.doFinal(data, offSet, inputLen - offSet);
//            }
//            out.write(cache, 0, cache.length);
//            i++;
//            offSet = i * MAX_ENCRYPT_BLOCK;
//        }
//        byte[] encryptedData = out.toByteArray();
//        out.close();
//        return Base64.encodeBase64String(encryptedData);
//    }
//
//    /**
//     * 得到私钥
//     *
//     * @param key 密钥字符串（经过base64编码）
//     * @throws Exception
//     */
//
//    private static PrivateKey getPrivateKey(String key) throws Exception {
//        byte[] keyBytes = Base64.decodeBase64(key);
//        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
//        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
//        return keyFactory.generatePrivate(keySpec);
//    }
//
//    /**
//     * 得到公钥
//     *
//     * @param key 密钥字符串（经过base64编码）
//     * @throws Exception
//     */
//
//    private static PublicKey getPublicKey(String key) throws Exception {
//
//        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
//        byte[] encodedKey = Base64.decodeBase64(key);
//        return keyFactory.generatePublic(new X509EncodedKeySpec(encodedKey));
//    }
//
//    public static String md5Hex(String text, String charset) throws Exception {
//        return DigestUtils.md5Hex(text.getBytes(charset));
//    }
}
