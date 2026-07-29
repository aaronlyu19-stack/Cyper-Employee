package cn.caijiajia.lendengine.util;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.lendengine.common.preloan.LogMonitorExceptionBaseBo;
import cn.caijiajia.tradecommon.logmonitor.base.LogMonitorConstants;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static cn.caijiajia.tradecommon.logmonitor.base.LogMonitorConstants.FLAG_TIMEOUT;

/**
 * 日志监控工具类
 *
 * @author: 郭永康
 * @date 2024-04-23 15:15
 */
@Service
@Slf4j
public class LogMonitorUtils {


    /**
     * 初始化异常信息到日志模型对象。
     *
     * @param ex     异常对象，可能为自定义异常CjjException、HttpClientException或其它任意异常。
     * @param result 外部服务调用结果，可能是一个包含错误信息的JSON字符串。
     * @param logDom 日志监控基础信息对象，用于存储异常信息或调用结果。
     * @return 返回更新后的日志监控基础信息对象。
     */
    public Object initExceptionMsg(Exception ex, String result, LogMonitorExceptionBaseBo logDom) {
        // 当异常对象非空时，根据异常类型设置响应码、消息和开发者信息
        if (ex != null) {
            // 处理自定义异常CjjException
            if (ex instanceof CjjException) {
                CjjException cjjEx = (CjjException) ex;
                logDom.setRespCode(String.valueOf(cjjEx.getCode()));
                logDom.setRespMsg(cjjEx.getMessage());
                logDom.setDevMsg(cjjEx.getDeveloperMessage());
                // 处理HttpClientException，并提取错误响应信息
            } else if (ex instanceof HttpClientException && ((HttpClientException) ex).getErrorResponse() != null) {
                ErrorResponse errorResponse = ((HttpClientException) ex).getErrorResponse();
                logDom.setRespCode(String.valueOf(errorResponse.getCode()));
                logDom.setRespMsg(errorResponse.getMessage());
                logDom.setDevMsg(errorResponse.getDeveloperMessage());
                // 处理其他异常，判断是否为超时异常，并设置相应信息
            } else {
                boolean isTimeOut = org.apache.commons.lang.StringUtils.contains(ex.getMessage(), FLAG_TIMEOUT);
                logDom.setRespCode(isTimeOut ? "timeout_http" : ex.getClass().getSimpleName());
                logDom.setRespMsg(isTimeOut ? "外部服务调用超时" : "外部服务调用失败");
                logDom.setDevMsg(isTimeOut ? FLAG_TIMEOUT : ex.getMessage());
            }
            // 当异常对象为空，但结果字符串可解析为JSON时，从JSON中提取响应码、消息和开发者信息
        } else if (canParseJSONObject(result)) {
            JSONObject jo = JSON.parseObject(JSON.toJSONString(result));
            String respCode = extractValue(jo, "code", "respCode", "hbCode");
            String respMsg = extractValue(jo, "msg", "message", "respMsg", "desc");
            String devMsg = extractValue(jo, "devMsg", "developerMessage", "developerMsg", "devMessage");

            logDom.setRespCode(TradeUtils.nvl(respCode, LogMonitorConstants.NULL_VALUE));
            logDom.setRespMsg(TradeUtils.nvl(respMsg, LogMonitorConstants.NULL_VALUE));
            logDom.setDevMsg(TradeUtils.nvl(devMsg, LogMonitorConstants.NULL_VALUE));
            // 当异常对象和结果字符串都不可用时，设置默认的响应信息
        } else {
            logDom.setRespCode(LogMonitorConstants.NULL_VALUE);
            logDom.setRespMsg(LogMonitorConstants.NULL_VALUE);
            logDom.setDevMsg(LogMonitorConstants.NULL_VALUE);
        }
        return logDom;
    }

    /**
     * 判断传入的对象是否可以被解析为JSONObject。
     *
     * @param result 待解析的对象。
     * @return 如果对象可以被解析为JSONObject，则返回true；否则返回false。
     */
    private boolean canParseJSONObject(Object result) {
        // 检查传入的结果对象是否为null
        if (result == null) {
            return false;
        }
        // 将结果对象转换为JSON字符串，然后再解析为JSON对象，最后判断解析后的对象是否为JSONObject类型
        return (JSON.parse(JSON.toJSONString(result)) instanceof JSONObject);
    }

    /**
     * 从JSONObject中提取指定键值对应的字符串。
     *
     * @param jo          JSONObject对象，待提取数据的目标。
     * @param extractKeys 需要提取的键值数组，会按顺序尝试提取。
     * @return 提取到的字符串值，如果没有找到对应的键值则返回null。
     */
    private String extractValue(JSONObject jo, String... extractKeys) {
        // 检查输入对象和键值数组是否有效
        if (jo == null || extractKeys == null || extractKeys.length == 0) {
            return null;
        }
        // 遍历键值数组，尝试提取字符串值
        for (String extractKey : extractKeys) {
            String value = jo.getString(extractKey); // 尝试获取键对应的字符串值
            if (value != null) { // 如果找到有效的值，直接返回
                return value;
            }
        }
        // 如果所有键都没有找到对应的值，返回null
        return null;
    }

}
