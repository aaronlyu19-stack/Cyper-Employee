package cn.caijiajia.channelcore.components.base;

import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyContext;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@ActiveProfiles("local")
@Slf4j
public abstract class BaseMock {

    /**
     * 可以转化json文件为jsonString
     *
     * @param path 文件路径
     * @return jsonString
     */
    protected String toJsonString(String path) {
        String jsonStr = "";
        try (InputStream is = this.getClass().getClassLoader().getResourceAsStream(path)) {
            assert is != null;
            int size = is.available();
            byte[] buffer = new byte[size];
            if (is.read(buffer) > 0) {
                jsonStr = new String(buffer, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            // do nothing
        }
        jsonStr = jsonStr.replace(new String(Character.toChars(10)), "");
        return jsonStr;
    }

    /**
     * json文件转化为java类
     *
     * @param path      文件path
     * @param valueType clazz
     * @param <T>       class type
     * @return 类对象
     */
    public <T> T toObject(String path, Class<T> valueType) {
        try {
            return JSON.parseObject(toJsonString(path), valueType);
        } catch (Exception e) {
            log.error("文件【{}】转类失败：{}", path, e.getMessage());
            return null;
        }
    }

    /**
     * json文件转化为map
     *
     * @param path           文件path
     * @param tTypeReference map类型
     * @param <T>            map
     * @return map对象
     */
    public <T> T toMap(String path, TypeReference<T> tTypeReference) {
        try {
            return JSON.parseObject(toJsonString(path), tTypeReference);
        } catch (Exception e) {
            log.error("文件【{}】转类失败：{}", path, e.getMessage());
            return null;
        }
    }

    /**
     * json文件转化为list列表
     *
     * @param path      文件path
     * @param valueType clazz
     * @param <T>       class type
     * @return 类对象
     */
    public <T> List<T> toList(String path, Class<T> valueType) {
        try {
            return JSON.parseArray(toJsonString(path), valueType);
        } catch (Exception e) {
            log.error("文件【{}】转类失败：{}", path, e.getMessage());
            return null;
        }
    }

    /**
     * mock 任务流的ProcessContext
     *
     * @return ProcessContext<Object>
     */
    protected ProcessContext<Object> mockProcessContext() {
        ProcessContext<Object> ctx = new ProcessContext<Object>() {
            private final Map<String, Object> maps = Maps.newHashMap();

            @Override
            public boolean isLastTimeExecute() {
                return false;
            }

            @Override
            public boolean isFirstTimeExecute() {
                return false;
            }

            @Override
            public String getBizKey() {
                return null;
            }

            @Override
            public String getBizSerial() {
                return null;
            }

            @Override
            public Object getRequestParam() {
                return null;
            }

            @Override
            public ProcessInfo<Object> getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                return null;
            }

            @Override
            public void addFact(String s, Object o) {
                maps.put(s, o);
            }

            @Override
            public void addFacts(Map<String, Object> map) {

            }

            @Override
            public Map<String, Object> getFacts() {
                return maps;
            }
        };
        ctx.addFact("uid", UUID.randomUUID().toString());
        ctx.addFact("seqNo", UUID.randomUUID().toString());
        return ctx;
    }

    /**
     * mock 任务流的ProcessContext
     *
     * @return ProcessContext<Object>
     */
    protected ProcessContext<RepayApplyContext> mockApplyProcessContext() {
        ProcessContext<RepayApplyContext> ctx = new ProcessContext<RepayApplyContext>() {
            private final Map<String, Object> maps = Maps.newHashMap();

            @Override
            public boolean isLastTimeExecute() {
                return false;
            }

            @Override
            public boolean isFirstTimeExecute() {
                return false;
            }

            @Override
            public String getBizKey() {
                return null;
            }

            @Override
            public String getBizSerial() {
                return UUID.randomUUID().toString();
            }

            @Override
            public RepayApplyContext getRequestParam() {
                return null;
            }

            @Override
            public ProcessInfo<RepayApplyContext> getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                return null;
            }

            @Override
            public void addFact(String s, Object o) {
                maps.put(s, o);
            }

            @Override
            public void addFacts(Map<String, Object> map) {

            }

            @Override
            public Map<String, Object> getFacts() {
                return maps;
            }
        };
        ctx.addFact("uid", UUID.randomUUID().toString());
        ctx.addFact("lawId", UUID.randomUUID().toString());
        return ctx;
    }
}

