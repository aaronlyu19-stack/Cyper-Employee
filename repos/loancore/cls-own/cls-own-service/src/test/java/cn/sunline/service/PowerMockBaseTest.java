package cn.sunline.service;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.reflect.TypeToken;
import junit.framework.TestCase;
import org.apache.commons.io.Charsets;
import org.apache.commons.lang3.StringUtils;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.context.annotation.Profile;

import java.io.File;
import java.io.InputStream;
import java.util.Date;

@Profile("local")
@RunWith(PowerMockRunner.class)
public class PowerMockBaseTest extends TestCase {

    protected String loanCaseJson(String path, String fileName) {
        try {
            ClassLoader classLoader = this.getClass().getClassLoader();
            InputStream resource = StringUtils.isBlank(path) ? classLoader.getResourceAsStream(fileName) :
                    classLoader.getResourceAsStream(path + File.separator + fileName);
            byte[] data = new byte[resource.available()];
            resource.read(data);
            String json = StringUtils.toEncodedString(data, Charsets.UTF_8);
            resource.close();
            return json;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    protected <T> T parseObject(String data, Class<T> tClass) {
        GsonBuilder builder = new GsonBuilder();
        builder.registerTypeAdapter(Date.class, (JsonDeserializer<Date>) (json, typeOfT, context) -> new Date(json.getAsJsonPrimitive().getAsLong()));
        return builder.create().fromJson(data, tClass);
    }

    protected <T> T parseObject(String data, TypeToken<T> typeToken) {
        GsonBuilder builder = new GsonBuilder();
        builder.registerTypeAdapter(Date.class, (JsonDeserializer<Date>) (json, typeOfT, context) -> new Date(json.getAsJsonPrimitive().getAsLong()));
        return builder.create().fromJson(data, typeToken.getType());
    }
}
