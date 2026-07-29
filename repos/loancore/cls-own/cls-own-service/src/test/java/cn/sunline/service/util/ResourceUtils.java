package cn.sunline.service.util;

import com.google.gson.*;
import org.apache.commons.io.IOUtils;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/6/21.
 */
public class ResourceUtils {

    public static <T> T parseObject(Resource resource, Class<T> tClass) {
        String data = null;
        try {
            data = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        }
        GsonBuilder builder = new GsonBuilder();
        builder.registerTypeAdapter(Date.class, (JsonDeserializer<Date>) (json, typeOfT, context) -> new Date(json.getAsJsonPrimitive().getAsLong()));
        return builder.create().fromJson(data, tClass);
    }
}
