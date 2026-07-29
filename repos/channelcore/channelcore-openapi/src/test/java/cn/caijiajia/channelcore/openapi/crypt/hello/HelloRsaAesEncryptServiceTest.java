package cn.caijiajia.channelcore.openapi.crypt.hello;

import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.config.service.sign.RsaSignService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2024/8/27 19:14
 */
public class HelloRsaAesEncryptServiceTest {

    @InjectMocks
    private HelloRsaAesEncryptService helloRsaAesEncryptService;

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
        String param = "{\"msg\":\"ok\",\"code\":0,\"data\":{\"result\":2,\"errMsg\":\"初筛拒绝\"},\"timestamp\":1724757323}";
        String config = "{\"channel\":\"HELLO\",\"createBy\":\"SYSTEM\",\"createdAt\":1682060257000,\"encoding\":\"UTF-8\",\"encrypt\":true,\"encryptAlgorithm\":\"AES/ECB/PKCS5Padding\",\"encryptConfig\":true,\"encryptFieldPath\":\"$.data\",\"encryptKeyAlgorithm\":\"RSA\",\"encryptKeyFieldPath\":\"$.key\",\"encryptType\":\"AES\",\"extInfo\":\"{\\\"symmetricalKeySize\\\":128}\",\"id\":29,\"innerPrk\":\"MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBALhrWsscsBwXgvcSy3ZYSklYQBm5GHnBnfhzBPv4qo6NRGNgxj28/G/vfKNGqlM8k+j711PdZzJYItn0ymcLEOu/HjgdatmgTe87eX9CthWLCaCWx/NQbo0Gk2pC9+X8HO/+iu/LtxRbqLd3DjBlIAn4QlDCvqJam5bqksWjU3rlAgMBAAECgYEAl+dlq/P/Y8RCDf2fNeXXmr5kXkvGS1QeKK2lJ19WLYFTGYB3CheG3zSmt17XoSQ+uSPn4551CFTssBcgOOw2jHAHjGB8+QD2nwQC/d6fHBBOsBKjKJaEz72OrGntWlYtAsdWtEvygKYB23uQ9N1jOq2ktxyfo8/du47VV8x8bsECQQD1kyONEx24hVpoCiZlzquoi63CaNTqvGI55RrJKS5Oo+Ppzz4BW/y4V1nUGWS1PdmeiOVKm+Q+n/K4IM8Y/Q0NAkEAwD+XEoXD8G9vbzhdfkViW1AzywhngaP8ha+23XRKJrVplDWQfJ2r9NYAXgd84xJcblPrykdVEbkGJGwvFEMfOQJACR7X2St2lR3Ox8Jovqs4UOAvKeM+1SD9/Ox3XDU9VQpdMpfR07cY4bfMzEXNKbYMWQj4ixbTGUhTeWcuid0MGQJAFgz1KgW3xLMzZ+FiL+KLdofLeQU8wgzqIPdXlS0KeEgklQBT00dOeuW04xQeyfjIK0tq5yepZUAAqVrTR5KvWQJAKzWmDxz/33RVPJi/Omf13RB8UxB6TRDllFene4WT1JseZt/NEzCYBS3jqYNo56OyoNI6BRn9OFuQ5NEJp0/Mog==\",\"innerPuk\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQC4a1rLHLAcF4L3Est2WEpJWEAZuRh5wZ34cwT7+KqOjURjYMY9vPxv73yjRqpTPJPo+9dT3WcyWCLZ9MpnCxDrvx44HWrZoE3vO3l/QrYViwmglsfzUG6NBpNqQvfl/Bzv/orvy7cUW6i3dw4wZSAJ+EJQwr6iWpuW6pLFo1N65QIDAQAB\",\"methodFieldPath\":\"$.method\",\"outerPuk\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDF79odNQydgyAIBI+DqX6XVn6/6+Mchl5gS2DhEG62aYtn6EJtbn5ZIb7wFr2P8JqmA+EqxK0ipWEGOKoYuuT/Di/oEhrFYR+nnSCAa/wnJ8BZ1jnCiZ1eduUPDHema1Zist1HcTFDVJB+QRpwtfI57Tlu9YyxcI5HvN5M5+FpzQIDAQAB\",\"sign\":true,\"signAlgorithm\":\"SHA1WithRSA\",\"signEncoding\":\"UTF-8\",\"signEncryptType\":\"HELLO_RSA_AES\",\"signField\":\"sign\",\"signFieldPath\":\"$.sign\",\"signFields\":\"code=${code}&data=${data}&key=${key}&msg=${msg}&timestamp=${timestamp}\",\"signType\":\"RSA\",\"type\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1724754751000}";
        EncryptDecryptConfigWithBLOBs encryptDecryptConfig = JSON.parseObject(config,EncryptDecryptConfigWithBLOBs.class);
        helloRsaAesEncryptService.encrypt(param,encryptDecryptConfig);
    }

    @Test
    public void decrypt() {
        String param = "{\"path\":\"/v1/check/checkUser\",\"data\":\"w+WgeW4EDbrSJmKJW0synZJcJ3LU1umbu+7b8sZS/mgG3NbQxY7AmzxZ7Xwrs0ztcTB3YPlpzPtZBqfs9cBnL9By+ILhYHzIStQlkLwKsoU0zSo7ua/soluOjAZDjLuIQl0ugK/RDPaPBdOcBCJpjeuEoW91VAUz2A0Mi69bCHPT94mus04fN8C9+peS33zBk1AGXNCM/H9PsV1eecfGQQ==\",\"appid\":\"2030\",\"sign\":\"jqdcGMMf7yLxhIIbxhWIq9cFmqbanKDLw1Gn+5hy4V6WBvKav4S3MWMApDn2vYqD5KCyu5qClE7leCBcve4/WuGFDmuIo/ghMk1SOIZNrCb0a+hUAEMvyktr++YrrOMIdGL76sjuv9A2OscswPCeJC5h5+OU3N65D3T+WsfZAw0=\",\"key\":\"nSbE1ZP2myBWJKNur8VwQo1gWhveTJjqR1JFvPawCpSYkd6pFjmnG/W60bCGqrU7/zVJ6sBzsxKbFi4oINhoZoV3leCiQN8xHZnFxKVpiX0yBUIMXzq8MO/ES5ju41bCb/bibkgXjwLVnasaWbEXw/CgTtB2c5EvKA9F6h7RaWg=\",\"reqid\":\"5d44efda-dc97-4353-89af-752e33ddfec5\",\"timestamp\":1724753084}";
        String config = "{\"channel\":\"HELLO\",\"createBy\":\"SYSTEM\",\"createdAt\":1682060257000,\"encoding\":\"UTF-8\",\"encrypt\":true,\"encryptAlgorithm\":\"AES/ECB/PKCS5Padding\",\"encryptConfig\":true,\"encryptFieldPath\":\"$.data\",\"encryptKeyAlgorithm\":\"RSA\",\"encryptKeyFieldPath\":\"$.key\",\"encryptType\":\"AES\",\"extInfo\":\"{\\\"symmetricalKeySize\\\":128}\",\"id\":28,\"innerPrk\":\"MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBALhrWsscsBwXgvcSy3ZYSklYQBm5GHnBnfhzBPv4qo6NRGNgxj28/G/vfKNGqlM8k+j711PdZzJYItn0ymcLEOu/HjgdatmgTe87eX9CthWLCaCWx/NQbo0Gk2pC9+X8HO/+iu/LtxRbqLd3DjBlIAn4QlDCvqJam5bqksWjU3rlAgMBAAECgYEAl+dlq/P/Y8RCDf2fNeXXmr5kXkvGS1QeKK2lJ19WLYFTGYB3CheG3zSmt17XoSQ+uSPn4551CFTssBcgOOw2jHAHjGB8+QD2nwQC/d6fHBBOsBKjKJaEz72OrGntWlYtAsdWtEvygKYB23uQ9N1jOq2ktxyfo8/du47VV8x8bsECQQD1kyONEx24hVpoCiZlzquoi63CaNTqvGI55RrJKS5Oo+Ppzz4BW/y4V1nUGWS1PdmeiOVKm+Q+n/K4IM8Y/Q0NAkEAwD+XEoXD8G9vbzhdfkViW1AzywhngaP8ha+23XRKJrVplDWQfJ2r9NYAXgd84xJcblPrykdVEbkGJGwvFEMfOQJACR7X2St2lR3Ox8Jovqs4UOAvKeM+1SD9/Ox3XDU9VQpdMpfR07cY4bfMzEXNKbYMWQj4ixbTGUhTeWcuid0MGQJAFgz1KgW3xLMzZ+FiL+KLdofLeQU8wgzqIPdXlS0KeEgklQBT00dOeuW04xQeyfjIK0tq5yepZUAAqVrTR5KvWQJAKzWmDxz/33RVPJi/Omf13RB8UxB6TRDllFene4WT1JseZt/NEzCYBS3jqYNo56OyoNI6BRn9OFuQ5NEJp0/Mog==\",\"innerPuk\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQC4a1rLHLAcF4L3Est2WEpJWEAZuRh5wZ34cwT7+KqOjURjYMY9vPxv73yjRqpTPJPo+9dT3WcyWCLZ9MpnCxDrvx44HWrZoE3vO3l/QrYViwmglsfzUG6NBpNqQvfl/Bzv/orvy7cUW6i3dw4wZSAJ+EJQwr6iWpuW6pLFo1N65QIDAQAB\",\"methodFieldPath\":\"$.method\",\"outerPuk\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDF79odNQydgyAIBI+DqX6XVn6/6+Mchl5gS2DhEG62aYtn6EJtbn5ZIb7wFr2P8JqmA+EqxK0ipWEGOKoYuuT/Di/oEhrFYR+nnSCAa/wnJ8BZ1jnCiZ1eduUPDHema1Zist1HcTFDVJB+QRpwtfI57Tlu9YyxcI5HvN5M5+FpzQIDAQAB\",\"sign\":true,\"signAlgorithm\":\"SHA1WithRSA\",\"signEncoding\":\"UTF-8\",\"signEncryptType\":\"HELLO_RSA_AES\",\"signField\":\"sign\",\"signFieldPath\":\"$.sign\",\"signFields\":\"appid=${appid}&data=${data}&key=${key}&path=${path}&reqid=${reqid}&timestamp=${timestamp}\",\"signType\":\"RSA\",\"type\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1724754751000}";
        EncryptDecryptConfigWithBLOBs encryptDecryptConfig = JSON.parseObject(config,EncryptDecryptConfigWithBLOBs.class);
        helloRsaAesEncryptService.decrypt(param,encryptDecryptConfig);
    }
}