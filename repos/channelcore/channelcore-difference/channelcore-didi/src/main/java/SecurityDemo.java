import cn.caijiajia.channelcore.difference.didi.web.filter.DESUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.RandomStringUtils;

public class SecurityDemo {


    private static String PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQD1J+plY+T5IKFKH3osuumP4ttT45ekC/n7g/Qcw4Xph9VMkipLRpyZBgmCAoF3JN8y562/7T8iHIHC7RSkmN5JmDVYdjC3KdaOkcZKrhNXxwGPqF8pHNblvVqnDoIHhHncmqtRNbVnxQZ8FvYClkbEyNYhs7Vv+HB7Zv3mtxVMjQIDAQAB";
    private static String PRIVATE_KEY = "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAPUn6mVj5PkgoUofeiy66Y/i21Pjl6QL+fuD9BzDhemH1UySKktGnJkGCYICgXck3zLnrb/tPyIcgcLtFKSY3kmYNVh2MLcp1o6RxkquE1fHAY+oXykc1uW9WqcOggeEedyaq1E1tWfFBnwW9gKWRsTI1iGztW/4cHtm/ea3FUyNAgMBAAECgYByuWwyaG4Fu6Re+J4HAq08PXBgMJiNF2Gztwtszn8DSyKhQ6FxOqkb3zxhz+RgKiwdOVgRAehSgT6kRqgrYrJamdqeDxEUb3R05bM8NohL8eYwnTkiCuOSmUQZZkZoCEb7iMV4kxxY7F0miwD1L3xLHU+0OMKxvI8Xqt4NndibDQJBAPxiV7nnDWl/lSFfA7ygGoK/Rd2cgBJj4mDpmDmYl0W1u09mFFmGJAauDgxpm40x+oG9BwYPJf0bGtQmEXKp82sCQQD4qw/yXBTGSKoSmt0NecvVxBuahAd0qYIDrhyxeKgw0V7KMqMmaraJWTcbZ9T0t+oPDFY/k2uRmd9VmiKL4LXnAkEA3n8UN5+qA0emgTTyZmf+9yUIwsYlYhEMkcNdn+kV8y6zYtvrNME9IWZwnCC+MUvOPHIYrw7LvscWb9DfsOaC4QJBANSjKqK7XMRllJEOPiJs2QG1jUkmx11aKaRN+ZlErMX5802B2YNbUzXFxVq5AiA1OH+ftAzvWdeKtbB0ekAUalcCQFHsiYh1VEj9SB8qERScx8CNNcnu9r1IaqyA4j2PNv4p6Pl8QDo2DddOt9FwNWJ2AK+4fQqLn2nd38i6VD2Sbvo=";

    public static void main(String[] args) {
        try {
            //设置基础参数
            JSONObject bizContent = JSONObject.parseObject("{\"id\":100,\"value\":\"哈哈哈\"}");

            //加密
            String sign = DESUtil.sign(PRIVATE_KEY, bizContent.toJSONString());
            String key = RandomStringUtils.randomAlphanumeric(16);
            String encryptKey = DESUtil.encrypt("RSA", PUBLIC_KEY, key);
            String bizData = DESUtil.encrypt("AES", key, bizContent.toJSONString());
            System.out.println(bizData);

            //解密
            key=DESUtil.decrypt("RSA",PRIVATE_KEY,encryptKey);
            bizData=DESUtil.decrypt("AES",key,bizData);
            System.out.println(bizData);
            boolean verify=DESUtil.verifySign(PUBLIC_KEY,sign,bizData);
            System.out.println(verify);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
