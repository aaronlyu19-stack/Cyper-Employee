package cn.caijiajia.customercenter.base.util;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 日志打印工具类
 *
 * @author 付晓飞
 * @date 2023/2/21 4:16 下午
 */
@Slf4j
public class LogUtil {

    /**
     * 应用名称
     */
    private final static String APPLICATION = "customercenter";

    /**
     * 打印info日志
     *
     * @param scene   场景
     * @param objects 需要打印的对象
     */
    public static void info(String msg, String scene, Object... objects) {
        Map<String, Object> map = buildLogMap(scene, objects);
        map.put("msg", msg);
        String msg1 = JSON.toJSONString(map);
        log.info(msg1);
    }

    /**
     * 打印error日志
     *
     * @param scene   场景
     * @param objects 需要打印的对象
     */
    public static void error(String msg, String scene, Object... objects) {
        Map<String, Object> map = buildLogMap(scene, objects);
        map.put("msg", msg);
        String msg1 = JSON.toJSONString(map);
        log.error(msg1);
    }

    /**
     * 打印error日志
     *
     * @param scene   场景
     * @param objects 需要打印的对象
     */
    public static void error(String msg, String scene, Exception e, Object... objects) {
        Map<String, Object> map = buildLogMap(scene, objects);
        map.put("msg", msg);
        String msg1 = JSON.toJSONString(map);
        log.error(msg1, e);
    }

    /**
     * 打印warn日志
     *
     * @param scene   场景
     * @param objects 需要打印的对象
     */
    public static void warn(String msg, String scene, Object... objects) {
        Map<String, Object> map = buildLogMap(scene, objects);
        map.put("msg", msg);
        String msg1 = JSON.toJSONString(map);
        log.warn(msg1);
    }

    /**
     * 打印warn日志
     *
     * @param scene   场景
     * @param objects 需要打印的对象
     */
    public static void warn(String msg, String scene, Exception e, Object... objects) {
        Map<String, Object> map = buildLogMap(scene, objects);
        map.put("msg", msg);
        String msg1 = JSON.toJSONString(map);
        log.warn(msg1, e);
    }

    /**
     * 构建日志map
     *
     * @param scene   场景
     * @param objects 对象
     * @return 打印日志 map
     */
    private static Map<String, Object> buildLogMap(String scene, Object[] objects) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("application", APPLICATION);
        map.put("scene", scene);
        if (objects != null && objects.length > 0 && objects[0] != null) {
            map.put("objects", objects);
        }
        return map;
    }

}
