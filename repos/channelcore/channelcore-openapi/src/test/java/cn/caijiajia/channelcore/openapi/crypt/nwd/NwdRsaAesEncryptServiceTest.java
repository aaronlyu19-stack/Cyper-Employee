package cn.caijiajia.channelcore.openapi.crypt.nwd;

import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.config.service.sign.RsaSignService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;


@Ignore
public class NwdRsaAesEncryptServiceTest {

    @InjectMocks
    private NwdRsaAesEncryptServiceImpl nwdRsaAesEncryptService;

    @Spy
    private ServiceFetchCommon serviceFetchCommon;

    @Spy
    private RsaSignService rsaSignService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        List<ISignService> signServiceList = Lists.newArrayList();
        signServiceList.add(rsaSignService);
        ReflectionTestUtils.setField(serviceFetchCommon,"signServiceList",signServiceList);
    }

    @Test
    public void encrypt() {
        String param = "{\"timestamp\":1705484736000,\"content\":\"json加密后的值\"}";
        String config = "{\"channel\":\"NWD\",\"createBy\":\"SYSTEM\",\"createdAt\":1692588626000,\"encoding\":\"UTF-8\",\"encrypt\":true,\"encryptAlgorithm\":\"AES/CBC/PKCS5Padding\",\"encryptConfig\":true,\"encryptFieldPath\":\"$.data\",\"encryptKeyAlgorithm\":\"RSA\",\"encryptKeyFieldPath\":\"$.key\",\"encryptType\":\"AES\",\"id\":46,\"innerPrk\":\"MIICdQIBADANBgkqhkiG9w0BAQEFAASCAl8wggJbAgEAAoGBAL2Z670PRoLLmPHai2mEE8dHcftGuCwXMY6UbO9khyJmsvnCbYflGeRVS5l0gAhDuQqZzsav5KZj9uDgjW8qkQekJhYpFPmnaq1/cxEWBgSvL0/CUSg7IBNiN7tog7CCnaiz+ru21wtnr3xLxIL66ebJxLxU9Ye8oOb33y75W0STAgMBAAECgYBGVHAjgyUOo2MqY3zPORT1GMVpBgSPJlNVpiz6Z/nQgvPkvYBPpmYCUrlmRNaxOh3Llt4iyWAxcGdFZ0ZPdCSzY2iRYHxQ8WJEUsH6jbumOsh1s7NIqHzmYG08scDw4cxYO1uDFmcKPOI4/29SrRIfMO0NkuAD+Ywy/hwyE9+OMQJBAOJigDW7mtkRyezn8nqkD7IDSYDGwuGI6Ax64JO5U7Y8MD9cvpzK46MuOatUz6n8uW9x5n2uLw9l/COigjeCaH0CQQDWZ4+Jb2Kp1dPe+MA2miuDF+1GkFo7ZK0fJqJFbht6wVy99IvAMtv4BBgg7YpeaxmQs4W+33v1fVbD0VgyBf5PAkB7ekJ4DGW/dEZxI2pMnmO5MrXKuZ7eKTB4biVELdeNFHM0fD+zga57+OCXpODH1QLH2JZhgrpEadoHDcJ8yHJ5AkAb4GEoRGQ2osemYP9U2hy4Mb83AoPI3yEnQLWug09tWYC+bfJRrgstpxKgDWKFPjWXu8+y7onGdGJ4mVp3PpI/AkBgxx1Ql2AF/DihQt2dMve8K4nzbllcRp0tb2yyByc63tAItcQsAT5JooFOZHWlYfUhtg5JkdX20CbpfuuPZSiQ\",\"innerPuk\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQC9meu9D0aCy5jx2otphBPHR3H7RrgsFzGOlGzvZIciZrL5wm2H5RnkVUuZdIAIQ7kKmc7Gr+SmY/bg4I1vKpEHpCYWKRT5p2qtf3MRFgYEry9PwlEoOyATYje7aIOwgp2os/q7ttcLZ698S8SC+unmycS8VPWHvKDm998u+VtEkwIDAQAB\",\"methodFieldPath\":\"$.method\",\"outerPuk\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDRe7Bq8ijpRhOJL54/EohlU6SJb2xVZX4Ftftgrh/NZIfLngu5+CT2ZL4WI/wmRhqmOa9eY6n0I8vBvJ1mADZ3MwP8+GuCEjv6uTwwPoeipn1oWi5I6toxKdI/tuHJaY09iyO4555c2kFguWeLro2Jjmu435XPcYmm6qT2kaV06QIDAQAB\",\"sign\":true,\"signAlgorithm\":\"SHA256WithRSA\",\"signEncoding\":\"UTF-8\",\"signEncryptType\":\"NWD_RSA_AES\",\"signField\":\"sign\",\"signFieldPath\":\"$.sign\",\"signFields\":\"\\\"${data}\\\"\",\"signType\":\"NWD_RSA\",\"type\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1739357801000}";
        EncryptDecryptConfigWithBLOBs encryptDecryptConfig = JSON.parseObject(config,EncryptDecryptConfigWithBLOBs.class);
        String encrypt = nwdRsaAesEncryptService.encrypt(param, encryptDecryptConfig);
    }

    @Test
    public void decrypt() {
        String param = "{\"timeStamp\":1740540263606,\"data\":\"knnNPZgKKMDuzKlQzv+QnHemS2RXMCWv/mOPb3fT4XUOJzK6MdUGYd9tdz8qR3Qng6C/F0q8sbU09hQPs5lpx0LVmdGHSyB+ahZyWT2SZOMPxDGrtzDhrctPEyZNa36eI5Ji6m/7Z+Aq3UPmSnMAWw==\",\"sign\":\"WhQk2oiYgS8s00eWjIYjWLfIreluFvHZYmXPhb6CDvJhypK1oOmxiJplkMZO3tCFp2ay/10GDy62Lq9zbC/F7YwFWLFCd8WkxDVvWREQf4XIIoP8xkKu6mLsiJJzKxiMNZTMgd9h6UdTw8irrtvEtgW719kDVh/d18RGLVV8fus=\",\"pid\":1,\"key\":\"BTrGfUJ6YCGFaMG9XM7UKw5MxUf714e4mH8N8Ue8yCpF/j189u+E/ZdeeHstBUjhEXpRFyEOlDfWRNVOe5hYLT738qkjDE2cBBqhG2DuZdNDbhUJuEwzkMkB+jwsxVgKk2oRwOTw5jk+61BkcchPamZF4HQnf96ndnOfazZFh44=\",\"channelCode\":\"HB\"}";
        String config = "{\"channel\":\"NWD\",\"createBy\":\"SYSTEM\",\"createdAt\":1692588626000,\"encoding\":\"UTF-8\",\"encrypt\":true,\"encryptAlgorithm\":\"AES/CBC/PKCS5Padding\",\"encryptConfig\":true,\"encryptFieldPath\":\"$.data\",\"encryptKeyAlgorithm\":\"RSA\",\"encryptKeyFieldPath\":\"$.key\",\"encryptType\":\"AES\",\"id\":46,\"innerPrk\":\"MIICdQIBADANBgkqhkiG9w0BAQEFAASCAl8wggJbAgEAAoGBAL2Z670PRoLLmPHai2mEE8dHcftGuCwXMY6UbO9khyJmsvnCbYflGeRVS5l0gAhDuQqZzsav5KZj9uDgjW8qkQekJhYpFPmnaq1/cxEWBgSvL0/CUSg7IBNiN7tog7CCnaiz+ru21wtnr3xLxIL66ebJxLxU9Ye8oOb33y75W0STAgMBAAECgYBGVHAjgyUOo2MqY3zPORT1GMVpBgSPJlNVpiz6Z/nQgvPkvYBPpmYCUrlmRNaxOh3Llt4iyWAxcGdFZ0ZPdCSzY2iRYHxQ8WJEUsH6jbumOsh1s7NIqHzmYG08scDw4cxYO1uDFmcKPOI4/29SrRIfMO0NkuAD+Ywy/hwyE9+OMQJBAOJigDW7mtkRyezn8nqkD7IDSYDGwuGI6Ax64JO5U7Y8MD9cvpzK46MuOatUz6n8uW9x5n2uLw9l/COigjeCaH0CQQDWZ4+Jb2Kp1dPe+MA2miuDF+1GkFo7ZK0fJqJFbht6wVy99IvAMtv4BBgg7YpeaxmQs4W+33v1fVbD0VgyBf5PAkB7ekJ4DGW/dEZxI2pMnmO5MrXKuZ7eKTB4biVELdeNFHM0fD+zga57+OCXpODH1QLH2JZhgrpEadoHDcJ8yHJ5AkAb4GEoRGQ2osemYP9U2hy4Mb83AoPI3yEnQLWug09tWYC+bfJRrgstpxKgDWKFPjWXu8+y7onGdGJ4mVp3PpI/AkBgxx1Ql2AF/DihQt2dMve8K4nzbllcRp0tb2yyByc63tAItcQsAT5JooFOZHWlYfUhtg5JkdX20CbpfuuPZSiQ\",\"innerPuk\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQC9meu9D0aCy5jx2otphBPHR3H7RrgsFzGOlGzvZIciZrL5wm2H5RnkVUuZdIAIQ7kKmc7Gr+SmY/bg4I1vKpEHpCYWKRT5p2qtf3MRFgYEry9PwlEoOyATYje7aIOwgp2os/q7ttcLZ698S8SC+unmycS8VPWHvKDm998u+VtEkwIDAQAB\",\"methodFieldPath\":\"$.method\",\"outerPuk\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDRe7Bq8ijpRhOJL54/EohlU6SJb2xVZX4Ftftgrh/NZIfLngu5+CT2ZL4WI/wmRhqmOa9eY6n0I8vBvJ1mADZ3MwP8+GuCEjv6uTwwPoeipn1oWi5I6toxKdI/tuHJaY09iyO4555c2kFguWeLro2Jjmu435XPcYmm6qT2kaV06QIDAQAB\",\"sign\":true,\"signAlgorithm\":\"SHA256WithRSA\",\"signEncoding\":\"UTF-8\",\"signEncryptType\":\"NWD_RSA_AES\",\"signField\":\"sign\",\"signFieldPath\":\"$.sign\",\"signFields\":\"\\\"${data}\\\"\",\"signType\":\"NWD_RSA\",\"type\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1739357801000}";
        EncryptDecryptConfigWithBLOBs encryptDecryptConfig = JSON.parseObject(config,EncryptDecryptConfigWithBLOBs.class);
        String decrypt = nwdRsaAesEncryptService.decrypt(param, encryptDecryptConfig);
        System.out.println(decrypt);
    }
}