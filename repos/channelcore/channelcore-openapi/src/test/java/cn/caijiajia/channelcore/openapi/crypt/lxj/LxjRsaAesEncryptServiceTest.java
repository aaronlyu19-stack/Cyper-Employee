package cn.caijiajia.channelcore.openapi.crypt.lxj;

import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.config.service.sign.RsaSignService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.openapi.crypt.hello.HelloRsaAesEncryptService;
import cn.caijiajia.channelcore.openapi.sign.xykd.Md5SignServiceImpl;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import groovy.util.logging.Slf4j;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
@lombok.extern.slf4j.Slf4j
@Slf4j
public class LxjRsaAesEncryptServiceTest {

    @InjectMocks
    private LxjRsaAesEncryptServiceImpl lxjRsaAesEncryptService;

    @Spy
    private ServiceFetchCommon serviceFetchCommon;

    @Spy
    private RsaSignService rsaSignService;

    @Spy
    private LxjMd5SignService md5SignService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        List<ISignService> signServiceList = Lists.newArrayList();
        signServiceList.add(md5SignService);
        signServiceList.add(rsaSignService);
        ReflectionTestUtils.setField(serviceFetchCommon,"signServiceList",signServiceList);
    }

    @Test
    public void encrypt() {
        String param = "{\"timestamp\":1705484736000,\"content\":\"json加密后的值\"}";
        String config = "{\"id\":41,\"type\":\"REQUEST\",\"channel\":\"LXJ\",\"sign_encrypt_type\":\"LXJ_RSA_AES\",\"encoding\":\"UTF-8\",\"encrypt_config\":1,\"inner_prk\":\"MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCvk\\/GZA19HwdY7\\/q5rKQMsq8bOiTl8H89qaf+mehARvZuxqmMLvHZnW9HdIqKoK0vuurEHCIzlT6nZMf0uWdpD9RpCthrGcJtpjQ\\/MabhHVm4WMUwRMM6J\\/x80QO\\/mrnvfkpotvSSF\\/l+Ap3WJZs6Hu+f6a+Meu142duPcPg67\\/PNYaiZhmKO4H6au+7oSV5u50CoaP\\/+nJT5OQUhEJ5LHKqsWTaL9ZbpKF5WMQibieEYEuctCjH\\/qRjBuiS3j1eeiSt8FDD07X0E27DK0UAVlBcJeDTpBfu6zivY7wxvs4ZnRmtfJrsOYD9fei1fbl5PPBcQ+0avMaWlmomkgFogfAgMBAAECggEAI4IiDDX4YQS8lOmO0LE8qR4cWMy7yXSNeBHz1\\/E7qrrT7\\/xrh4YX1BNnv\\/cvOh93fdJX1vpNtFqGGRzY\\/TTCxZeeNfuqMpO3eoNCvK5szFCYdviFT7y1KIdmAiVX3ylOeAqoD7P+3PJy0gwL4zvdbOn9olGLXz25cf5dWr9aL35E3cpv7Hf3dW3otZg5AVHMGLE2xpImaygxqrgsSClgK5ovsTjslLa7tUfpHGB7Q+qL51Tt+lW+6yopqW8XDUyAcmqQ0zST8O5bgL2+ozX8VURbiDUvkDfbAepCbj+gJVyP0ru1+knPF5bQ2lBgpDEutpQQK9t6mP+REZUWsj20MQKBgQDWyqUUY0qD6\\/dYXZUZdllr7\\/iajnjCM5YAaZaZXHBB0yn9HOIsT2O+rXIxCm5iP8YnrQi\\/od5GnoNOZ5K55CmMgbZC31xj7s6ql2Ate2SsJZFoU8KSlxuACtrJCFhubaZHO2E4hzBHFtomfMEp3LPvPKY2+qarFbyg0joM42IqcwKBgQDRQ1fyTKYMEb30jUJXpXr47LMQ2CGxKUMzyw7oiM8k+TX2ucjV8qqOLFtBHdxtmET0PQVZXXhPmz2YDw950waZprjvyQaDFjTzMqAUz3Kjn\\/BCxixfoeasPUXSaTA5H\\/T0a73C1n05OSDTAbtxeJOfei0MUkZOKD5W6JQ9CYMkpQKBgQDIeqiOWQbKD0r0rZRnCbH5LyjJicVo7iFKDUPFrSQSLHh6iaUJWqhs5xM4dtYE2iWoDreltf3zyCwi2EV5QF8PiFqIHFbt5436aAQbL5sNmpsX12Y60NOYNYl0Llfr6mhTADeEPZpwIAJJ\\/hOFcTx5RhCWLGm4Mje3m8EXGn0bxQKBgQCWMDsij5hs+R7YMbn3pbDIjzlFUZl8yRyOQ6KDig0BgEsWtOhLhUqbl4I3DfNyROLYWCNKrCb5G3XteIGm8am\\/BUWd8y1VT87Y7PCvfuPMQ7HwesLGMDCaVa+TACO4HBN2iQ08lSxysWm5h3i8S8nHn6xNN4918LQtM+eQlw8kcQKBgDzq3CzLTBtP4SyxPFzks7Db+pu365oCi7PyXEFwtrVDUMKa+QWmqM995iYdLZziYQU++VTTaoElC\\/q61p3pVLlLsDuHMLRLNCE9lpnomKzzY6IzXptTewN\\/0Eabz+B5aw7SJQGg25YFjEqaFnb7G7SJKEhsgyKJAMwEllTkBOpB\",\"inner_puk\":\"MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAr5PxmQNfR8HWO\\/6uaykDLKvGzok5fB\\/Pamn\\/pnoQEb2bsapjC7x2Z1vR3SKiqCtL7rqxBwiM5U+p2TH9LlnaQ\\/UaQrYaxnCbaY0PzGm4R1ZuFjFMETDOif8fNEDv5q5735KaLb0khf5fgKd1iWbOh7vn+mvjHrteNnbj3D4Ou\\/zzWGomYZijuB+mrvu6ElebudAqGj\\/\\/pyU+TkFIRCeSxyqrFk2i\\/WW6SheVjEIm4nhGBLnLQox\\/6kYwbokt49XnokrfBQw9O19BNuwytFAFZQXCXg06QX7us4r2O8Mb7OGZ0ZrXya7DmA\\/X3otX25eTzwXEPtGrzGlpZqJpIBaIHwIDAQAB\",\"outer_puk\":\"MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAhCIlpMC9615c\\/wKugXYwZjNt+x6BToEbdt4tOpygXSG1QKZn8qAiCFqy5CBt5ujNgKvvtqzhpvJGbfqAEahpkuXKc+s\\/bNXVK25z1ZO\\/3TQ1p4koxEWAyFVX3IVUyMIBMXK9HmBoUWiwgsBjpU66rErxCOcy4e9ZVxf1EMfxATaUibJJ+l9qAWmXecD9oy\\/Nc8PwxQ3yVlnjKymWGM9ULSM9v1HSLkrnMltix3L4RTRgJnGTP0STA513UVb7TnpKkOp5T+91AcY11V9WHH0tohspX36PRo2euOokJYPbGlPrB9FF9AHyG2fM9rFrNudfiBpNc7pZk9qmZBqDyhaX+QIDAQAB\",\"sign\":1,\"sign_type\":\"MD5\",\"sign_algorithm\":\"\",\"sign_fields\":\"${content}${key}${timestamp}\",\"sign_field_path\":\"$.sign\",\"sign_field\":\"sign\",\"sign_encoding\":\"UTF-8\",\"encrypt\":1,\"encrypt_type\":\"AES\",\"encrypt_algorithm\":\"AES\\/CBC\\/NoPadding\",\"secure_random_algorithm\":null,\"encrypt_field_path\":\"$.content\",\"encrypt_key_field_path\":\"$.key\",\"encrypt_key_algorithm\":\"RSA\",\"method_field_path\":\"$.method\",\"ext_info\":\"{\\\"randomAlphanumeric\\\":16,\\\"md5Key\\\":\\\"eqwrewrqewr\\\"}\",\"created_at\":\"2023-04-21 14:57:37\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-12-23 13:56:59\",\"update_by\":\"SYSTEM\"}";
        EncryptDecryptConfigWithBLOBs encryptDecryptConfig = JSON.parseObject(config,EncryptDecryptConfigWithBLOBs.class);
        String encrypt = lxjRsaAesEncryptService.encrypt(param, encryptDecryptConfig);
        log.info(encrypt);
    }

    @Test
    public void decrypt() {
        String param = "{\"sign\":\"b1dabfdee4feab69ee8d09b40a051759\",\"key\":\"jwubHoA0edhnL9CQA6l23ZAHeyjasnGk6Gq9oFDasG2Z3adva0tqfzn4AtNX7kvO+8bd9qMBKcAF2OnW6hxfen+6g6q5PvnDESGQJQ7agBuORSEdHFTyMteDVOYcTcP17m8vDsj3wlWKtmE9HkyOgX/iP6TzV+N6XA9VdMZrruPhnoG3pgIJfpSPGsrWThLXdrrR0ujdw5V5Aqu9Yl9ibmw9y/pwmmpx/YDlhE+GfJgQVgv0OLMab5f8SalMJIU03shmRL0I+sCAdJedmGJFGsbhDARuCKa/owhQVlWYJAMAM5E8dBqoAT2KmpNdJV3w8k2zbyxhjWxdkAurrgAmWg==\",\"content\":\"4qvx+mpq1A2M7/18dqdFSVbpsSydZdPgQvl6q7GoFtaZu6V4FSUN2mJySAURDepWG3pv7Ye9OAa4ADyNwAPj5YWiOGajIElJZVDOMWQRgW4=\",\"timestamp\":\"1734955472173\"}";
        String config = "{\"id\":42,\"type\":\"RESPONSE\",\"channel\":\"LXJ\",\"sign_encrypt_type\":\"LXJ_RSA_AES\",\"encoding\":\"UTF-8\",\"encrypt_config\":1,\"inner_prk\":\"MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCvk\\/GZA19HwdY7\\/q5rKQMsq8bOiTl8H89qaf+mehARvZuxqmMLvHZnW9HdIqKoK0vuurEHCIzlT6nZMf0uWdpD9RpCthrGcJtpjQ\\/MabhHVm4WMUwRMM6J\\/x80QO\\/mrnvfkpotvSSF\\/l+Ap3WJZs6Hu+f6a+Meu142duPcPg67\\/PNYaiZhmKO4H6au+7oSV5u50CoaP\\/+nJT5OQUhEJ5LHKqsWTaL9ZbpKF5WMQibieEYEuctCjH\\/qRjBuiS3j1eeiSt8FDD07X0E27DK0UAVlBcJeDTpBfu6zivY7wxvs4ZnRmtfJrsOYD9fei1fbl5PPBcQ+0avMaWlmomkgFogfAgMBAAECggEAI4IiDDX4YQS8lOmO0LE8qR4cWMy7yXSNeBHz1\\/E7qrrT7\\/xrh4YX1BNnv\\/cvOh93fdJX1vpNtFqGGRzY\\/TTCxZeeNfuqMpO3eoNCvK5szFCYdviFT7y1KIdmAiVX3ylOeAqoD7P+3PJy0gwL4zvdbOn9olGLXz25cf5dWr9aL35E3cpv7Hf3dW3otZg5AVHMGLE2xpImaygxqrgsSClgK5ovsTjslLa7tUfpHGB7Q+qL51Tt+lW+6yopqW8XDUyAcmqQ0zST8O5bgL2+ozX8VURbiDUvkDfbAepCbj+gJVyP0ru1+knPF5bQ2lBgpDEutpQQK9t6mP+REZUWsj20MQKBgQDWyqUUY0qD6\\/dYXZUZdllr7\\/iajnjCM5YAaZaZXHBB0yn9HOIsT2O+rXIxCm5iP8YnrQi\\/od5GnoNOZ5K55CmMgbZC31xj7s6ql2Ate2SsJZFoU8KSlxuACtrJCFhubaZHO2E4hzBHFtomfMEp3LPvPKY2+qarFbyg0joM42IqcwKBgQDRQ1fyTKYMEb30jUJXpXr47LMQ2CGxKUMzyw7oiM8k+TX2ucjV8qqOLFtBHdxtmET0PQVZXXhPmz2YDw950waZprjvyQaDFjTzMqAUz3Kjn\\/BCxixfoeasPUXSaTA5H\\/T0a73C1n05OSDTAbtxeJOfei0MUkZOKD5W6JQ9CYMkpQKBgQDIeqiOWQbKD0r0rZRnCbH5LyjJicVo7iFKDUPFrSQSLHh6iaUJWqhs5xM4dtYE2iWoDreltf3zyCwi2EV5QF8PiFqIHFbt5436aAQbL5sNmpsX12Y60NOYNYl0Llfr6mhTADeEPZpwIAJJ\\/hOFcTx5RhCWLGm4Mje3m8EXGn0bxQKBgQCWMDsij5hs+R7YMbn3pbDIjzlFUZl8yRyOQ6KDig0BgEsWtOhLhUqbl4I3DfNyROLYWCNKrCb5G3XteIGm8am\\/BUWd8y1VT87Y7PCvfuPMQ7HwesLGMDCaVa+TACO4HBN2iQ08lSxysWm5h3i8S8nHn6xNN4918LQtM+eQlw8kcQKBgDzq3CzLTBtP4SyxPFzks7Db+pu365oCi7PyXEFwtrVDUMKa+QWmqM995iYdLZziYQU++VTTaoElC\\/q61p3pVLlLsDuHMLRLNCE9lpnomKzzY6IzXptTewN\\/0Eabz+B5aw7SJQGg25YFjEqaFnb7G7SJKEhsgyKJAMwEllTkBOpB\",\"inner_puk\":\"MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAr5PxmQNfR8HWO\\/6uaykDLKvGzok5fB\\/Pamn\\/pnoQEb2bsapjC7x2Z1vR3SKiqCtL7rqxBwiM5U+p2TH9LlnaQ\\/UaQrYaxnCbaY0PzGm4R1ZuFjFMETDOif8fNEDv5q5735KaLb0khf5fgKd1iWbOh7vn+mvjHrteNnbj3D4Ou\\/zzWGomYZijuB+mrvu6ElebudAqGj\\/\\/pyU+TkFIRCeSxyqrFk2i\\/WW6SheVjEIm4nhGBLnLQox\\/6kYwbokt49XnokrfBQw9O19BNuwytFAFZQXCXg06QX7us4r2O8Mb7OGZ0ZrXya7DmA\\/X3otX25eTzwXEPtGrzGlpZqJpIBaIHwIDAQAB\",\"outer_puk\":\"MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAhCIlpMC9615c\\/wKugXYwZjNt+x6BToEbdt4tOpygXSG1QKZn8qAiCFqy5CBt5ujNgKvvtqzhpvJGbfqAEahpkuXKc+s\\/bNXVK25z1ZO\\/3TQ1p4koxEWAyFVX3IVUyMIBMXK9HmBoUWiwgsBjpU66rErxCOcy4e9ZVxf1EMfxATaUibJJ+l9qAWmXecD9oy\\/Nc8PwxQ3yVlnjKymWGM9ULSM9v1HSLkrnMltix3L4RTRgJnGTP0STA513UVb7TnpKkOp5T+91AcY11V9WHH0tohspX36PRo2euOokJYPbGlPrB9FF9AHyG2fM9rFrNudfiBpNc7pZk9qmZBqDyhaX+QIDAQAB\",\"sign\":1,\"sign_type\":\"MD5\",\"sign_algorithm\":\"\",\"sign_fields\":\"${content}${key}${timestamp}\",\"sign_field_path\":\"$.sign\",\"sign_field\":\"sign\",\"sign_encoding\":\"UTF-8\",\"encrypt\":1,\"encrypt_type\":\"AES\",\"encrypt_algorithm\":\"AES\\/CBC\\/NoPadding\",\"secure_random_algorithm\":null,\"encrypt_field_path\":\"$.content\",\"encrypt_key_field_path\":\"$.key\",\"encrypt_key_algorithm\":\"RSA\",\"method_field_path\":\"$.method\",\"ext_info\":\"{\\\"randomAlphanumeric\\\":16,\\\"md5Key\\\":\\\"eqwrewrqewr\\\"}\",\"created_at\":\"2023-04-21 14:57:37\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-12-23 19:19:03\",\"update_by\":\"SYSTEM\"}";
        EncryptDecryptConfigWithBLOBs encryptDecryptConfig = JSON.parseObject(config,EncryptDecryptConfigWithBLOBs.class);
        String decrypt = lxjRsaAesEncryptService.decrypt(param, encryptDecryptConfig);
        log.info(decrypt);
    }
}