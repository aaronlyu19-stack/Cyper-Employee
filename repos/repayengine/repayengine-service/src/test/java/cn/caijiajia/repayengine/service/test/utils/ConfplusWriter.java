package cn.caijiajia.repayengine.service.test.utils;

import cn.caijiajia.confplus.starter.vo.AppEnableConfVo;
import cn.caijiajia.repayengine.service.test.constants.CommonConstant;
import cn.caijiajia.repayengine.service.test.data.TestConfplusStore;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.apache.commons.lang3.StringUtils;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/7/22
 */
@Slf4j
public class ConfplusWriter {


    /**
     * 将远端confplus写入本地指定目录
     *
     * @param configUrl             远端confplus配置的URL
     * @param ruleUrl               远端confplus rule的URL
     * @param confplusLocalRootPath 本地confplus存储绝对路径
     */
    public static void writeConfplusLocalFromRemote(String configUrl, String ruleUrl, Path confplusLocalRootPath) {
        TestConfplusStore store = fetchRawConfplus(configUrl, ruleUrl);
        store.refreshDefaultConfig();
        writeConfig(store, confplusLocalRootPath);
    }

    private static void writeConfig(TestConfplusStore store, Path confplusLocalRootPath) {
        Path confplusLocalPath = createNewDir(confplusLocalRootPath, CommonConstant.confplusLocalFolder());
        Path confplusIdleLocalPath = createNewDir(confplusLocalRootPath, CommonConstant.confplusIdleLocalFolder());

        Set<String> includedItemSet = FileUtil.fetchConfigNameSetFromFileSystem(confplusLocalRootPath.resolve(CommonConstant.confplusFetchIncludedFileName()));

        List<String> writeSuccessList = Lists.newArrayList();
        List<String> writeIgnoreList = Lists.newArrayList();
        store.getDefaultConfigMap().forEach((key, value) -> {
            if (!includedItemSet.isEmpty() && !includedItemSet.contains(key)) {
                Object valuePretty = prettyConfplusValue(value);
                FileUtil.doWrite(confplusIdleLocalPath, key, valuePretty);
                writeIgnoreList.add(key);
                return;
            }
            Object valuePretty = prettyConfplusValue(value);
            FileUtil.doWrite(confplusLocalPath, key, valuePretty);
            writeSuccessList.add(key);
        });

        LogUtil.doWriteLog(confplusLocalRootPath, "创建config", LogUtil.buildForCreateConfplusLocal(writeSuccessList, writeIgnoreList));
    }

    private static Path createNewDir(Path confplusLocalRootPath, String s) {
        Path confplusLocalPath = confplusLocalRootPath.resolve(s);
        FileUtil.delFileOrDir(confplusLocalPath);
        FileUtil.mkDir(confplusLocalPath);
        return confplusLocalPath;
    }

    private static Object prettyConfplusValue(Object value) {
        if (value instanceof String) {
            String valuePretty = StringUtils.trim((String) value);
            if (StringUtils.startsWith(valuePretty, "{")) {
                JSONObject valueJson = JSON.parseObject(valuePretty);
                valuePretty = JSON.toJSONString(valueJson, SerializerFeature.PrettyFormat);
            } else if (StringUtils.startsWith(valuePretty, "[")) {
                JSONArray valueJson = JSON.parseArray(valuePretty);
                valuePretty = JSON.toJSONString(valueJson, SerializerFeature.PrettyFormat);
            }
            return valuePretty;
        }
        return value;
    }

    private static TestConfplusStore fetchRawConfplus(String configUrl, String ruleUrl) {
        String rawConfig = doGet(configUrl);
        Map<String, Map<Integer, Object>> rawConfigMap = JSON.parseObject(rawConfig, AppEnableConfVo.class).getAppEnabledConfigsMap();
        String rawRule = doGet(ruleUrl);
        Map<String, String> rawRuleMap = JSON.parseObject(rawRule).entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, item -> item.getValue().toString()));
        return TestConfplusStore.builder()
                .rawConfig(rawConfig)
                .rawConfigMap(rawConfigMap)
                .rawRule(rawRule)
                .rawRuleMap(rawRuleMap)
                .build();
    }

    private static String doGet(String url) {
        OkHttpClient client = new OkHttpClient();
        //创建一个Request
        Request request = new Request.Builder()
                .get()
                .url(url)
                .build();
        Response response;
        try {
            response = client.newCall(request).execute();
            ResponseBody responseBody = response.body();
            return responseBody.string();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
