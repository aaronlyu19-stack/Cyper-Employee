package cn.caijiajia.payment.util;

import cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.SecurityUtils;
import cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.rsa.RsaCodingUtil;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

public class BaoFooRasUtil {

    public static void main(String[] args) {
        Path pubPath = Paths.get("/Users/admin/Downloads/pem/","bfkey_985052@@32301.cer");
        Path priPath = Paths.get("/Users/admin/Downloads/pem/","bfkey_1228829@43691_pri.pfx");
        String str = RsaCodingUtil.encryptByPriPfxFile(Base64.getEncoder()
                .encodeToString("123".getBytes(StandardCharsets.UTF_8)),priPath,"666666");
        String str2 = RsaCodingUtil.decryptByPubCerFile(str,pubPath);
        System.out.println(str.equals(str2));

        String str3 = SecurityUtils.aesEncrypt("","");
        System.out.println(str.equals(str2));
    }
}
