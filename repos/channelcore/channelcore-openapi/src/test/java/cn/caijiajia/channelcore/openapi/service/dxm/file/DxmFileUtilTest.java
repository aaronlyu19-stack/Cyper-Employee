package cn.caijiajia.channelcore.openapi.service.dxm.file;

import cn.caijiajia.channelcore.config.service.EncryptDecryptService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.io.FileUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * @author wuxiaoxing
 * @date 2023/8/12 22:32
 */
public class DxmFileUtilTest {

    @InjectMocks
    private DxmFileUtil dxmFileUtil;

    @Mock
    private EncryptDecryptService encryptDecryptService;

    public static void main(String[] args) throws FileNotFoundException {
        FtpSupport ftpSupport = new SftpCommons();
        ftpSupport.connectUsePrivateKeyV1("outer.sftp.duxiaoman.com", 2222,
                "instloantest", "sit@sftp_rsa");
    }

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(dxmFileUtil, "encryptDecryptService", encryptDecryptService);

        Mockito.when(encryptDecryptService.loadEncryptDecryptConfig(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690187396000,\"encoding\":\"UTF-8\",\"encrypt\":true,\"encryptAlgorithm\":\"AES/CFB/PKCS5Padding\",\"encryptConfig\":true,\"encryptFieldPath\":\"$.data\",\"encryptKeyAlgorithm\":\"RSA/ECB/PKCS1Padding\",\"encryptKeyFieldPath\":\"$.key\",\"encryptType\":\"AES\",\"extInfo\":\"{\\\"symmetricalKeySize\\\":128,\\\"asymmetricKeySize\\\":2048}\",\"id\":6,\"innerPrk\":\"MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQDBGDxX27KiQF3CYP6dd9Mou+w2/VwZG/i9jmTdytsts/i2dvVA61yYQ6Gqlij7dp1WO69BRVnmdIP0PSvWTAEnAZNnj098m0Q9OXgnNeU0hRs78Z+cKRskErj7GeBMScz6jxXfzRHUYAPCdr5SHshy4HWj+dRcR0mhXtPV/5JW1PA+y/hFZAemQv7pUtZzHPDtMSDqMoT5/ZHH31zh8VHiS1gjeE+WOdsX2lpgEvAbfKSpyPNHkeJb5oomhX+GBa6u2j+I+imqdHj16zWsnIpR704DRzc4tUZTyUPbWG69RIPJu4aBYnG5uhld5F478oMipAvwPQFv0j774G5UDWUhAgMBAAECggEAXZl55rzAYpYA3PBXe81RtjUh06YMtr8wW/JiQoDKreTHcutHBykPwV9HRoFzbDGbIunbkjAj2+ou7H2aek5tYJMK+PAm/6fj9CmfbKJbcJH1GaGOVQw388x/jniEmXZMvkgNumaVdfT03ZbhurzhPY5AeDPqFLEZp/dniBxSu3O1NPcy+icoM7nhVpoHKbFOjBX2Cos0Dc5V1wd9sENPIBKWjAByee5x/JhWRHqxJM2KwDMdICiB4bPyPAJyv/mwC9ND3HJvRfOdY8RfMbD0wYwoGMgG+j8LRq6TYef832lNinMlHp/FOQX6EZhcd0Kf+mGsVvmIbPzvF0lfigHkYQKBgQDmBCopoe7K6D1JquCuNlR5bEdb4Y3IMR61htKjzrZDYicelvWw7tf5GLSiON6II4FLw2gPg1nAWOQymS45ZZhdeqyar0dV94Sl/rvrNZf9E4jDh90/WYWskN52I7YyPZ4OhKSKhlsFJr/wYnGT7oSNv6lBofIEc9NeejrrOA7RJwKBgQDW6FYO91AVx954k4QIXE3Ij2HKceiiBcXh0cztOzFDNSbxjNc2lZT5TzJ1+IXIev16cO+kXmE/IhmVP20z7WXGO2+5vXm+Su158OrNem7veMz3ZGXoo6JO3l2J9U1HNH720bAIiZdpy67F1bckLEz1FqMPeV/Q5oybnwo4PEf0dwKBgF919QWoRhGCBwWO3IaQ18g47visCIrAEA2ocb04Kh6XGsMwRbFzvsCLx1PYJEr96UhHReXCTrpsafCx8CQ0DOMm6YGdIw8DldLKgLUiXfzTYZw8w87p2Xd//EOtmI0LU5CU7jDrh9UAewJJ6PdLM0oc9CLgEjBU3bFFKzS55DRbAoGAMNmVHkfHM3xALKZTf9cDc1BsSSlFWPb4+RDIhTBMTVuao5OBJA4yU81Vyg0Y0+5pCdj8EB/H+SLWL9/AAeq3lKzUA6N3NfMwMeS6asSmzNZnuOBgbdYsQcM3/fD9hO8A4TfezMIB4fGDo8Klo5pST++6Vv0e84xEb+dh2lCRhpcCgYBAJKEughVmOlLEwEKi3Vzzx6zD45aTFI0+kh3P9F0Ek4Rxy5UvFfPOGd11OgOoIwYSacUIERAHtNqmVVuh5A1mLQYwFm3XALRhCtg5TwwCUxPOOdsKvR5nAwBJO+8QUw/1rvPZVO+pZ5BpHLxR6mm9nEvly/6RRpkpeT1ChBVHzQ==\",\"innerPuk\":\"MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAwRg8V9uyokBdwmD+nXfTKLvsNv1cGRv4vY5k3crbLbP4tnb1QOtcmEOhqpYo+3adVjuvQUVZ5nSD9D0r1kwBJwGTZ49PfJtEPTl4JzXlNIUbO/GfnCkbJBK4+xngTEnM+o8V380R1GADwna+Uh7IcuB1o/nUXEdJoV7T1f+SVtTwPsv4RWQHpkL+6VLWcxzw7TEg6jKE+f2Rx99c4fFR4ktYI3hPljnbF9paYBLwG3ykqcjzR5HiW+aKJoV/hgWurto/iPopqnR49es1rJyKUe9OA0c3OLVGU8lD21huvUSDybuGgWJxuboZXeReO/KDIqQL8D0Bb9I+++BuVA1lIQIDAQAB\",\"methodFieldPath\":\"$.method\",\"outerPuk\":\"MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEArIGhXYMqK9dbb7CYXjOdYnYiONCX4KGkHo8pMpAK59l1L1Ve6y2IdW/6W5ZHth8mE/BK1YIVvS8HCifQsT02ewU2Oq6/fcnlgH1vlFRHJNHjPpVlPyUjIPJjLQcnNFeMNHupBdUY6UK6dneBSzB+Yv7dF9/DKOClOOE2k5BUgYwLS74GN7XewrnRODvK2Lka1y4VRUKwHuKRtWT2XrOBIka6R0q4pwV96MW+52+9ASc8stKU5ymSiILKEHUo/wY6AYSZYIfMphpuSMIKEn0cJ3SdE1sFUeARJrPBu77bOl9YV9BGMIMb7CJm+TPW+KCBdjeo1pZP45CVSybFoFTw6wIDAQAB\",\"sign\":true,\"signAlgorithm\":\"SHA256withRSA\",\"signEncoding\":\"UTF-8\",\"signEncryptType\":\"DXM_RSA_AES\",\"signField\":\"sign\",\"signFieldPath\":\"$.sign\",\"signFields\":\"data=${data}&icode=${icode}&key=${key}&salt=${salt}\",\"signType\":\"RSA\",\"type\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691550457000}";
                    return JSON.parseObject(str, EncryptDecryptConfigWithBLOBs.class);
                });
    }

    @Test
    public void encryptFile() {
        ClassPathResource resource = new ClassPathResource("file/20280829_001_0002_0095.txt");
        try {
            FileUtils.copyFile(resource.getFile(), new File(DxmFileUtil.TMP_PATH + "/reconciliation/from", "20280829_001_0002_0095.txt"));
            dxmFileUtil.encryptFile("reconciliation", "reconciliation20230812", Lists.newArrayList("20280829_001_0002_0095.txt"), ".tar.gz");
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}