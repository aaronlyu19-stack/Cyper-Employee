package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.magicquery.pojo.ComputeInsideValueBo;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class MagicQueryServiceDelegator {

    @Autowired
    private MagicQueryApiService magicQueryApiService;

    public static String TAG_PLATFORM = "tag";

    private static final int MAGIC_SUCCESS_CODE = 200;

    public ComputeInsideValueBo getMagicValue(String uid, String key, String type) {
        CommonResponseV2 response;

        Map<String, Object> params = new HashMap<>();
        if (TAG_PLATFORM.equals(type)) {
            params.put("idType", uid);
        }

        try {
            response = magicQueryApiService.getValuesV2(uid, Arrays.asList(key), params);
        } catch (Exception e) {
            return null;
        }

        log.info("feature response info key value is {} {}", key, JSON.toJSONString(response));
        if (response != null && response.getCode().equals(200)) {
            return response.getData().get(key);
        }
        return null;
    }

}
