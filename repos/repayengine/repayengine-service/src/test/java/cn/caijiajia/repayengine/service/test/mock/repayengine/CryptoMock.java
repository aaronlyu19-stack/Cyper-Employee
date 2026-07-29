package cn.caijiajia.repayengine.service.test.mock.repayengine;

import cn.caijiajia.repayengine.util.CryptoUtils;
import com.alibaba.fastjson.JSONObject;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/8/20
 */
public class CryptoMock {

    public static void stab(CryptoUtils cryptoUtils) {
        Mockito.when(cryptoUtils.encryptBody(Mockito.any(), Mockito.any())).then(mock -> {
            JSONObject context = mock.getArgument(0);
            Map<String, Object> encryptedMap = new HashMap<>();
            encryptedMap.put("context", context.toJSONString());
            encryptedMap.put("version", "version-mockRealData");
            return encryptedMap;
        });
    }
}
