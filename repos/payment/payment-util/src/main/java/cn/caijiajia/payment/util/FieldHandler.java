package cn.caijiajia.payment.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.FileModule;
import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.MapUtils;
import org.apache.http.util.Args;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-06-18
 */
public class FieldHandler {

    private FieldHandler() {
    }

    /**
     * 将源Map集成进目标Map，源Map中有的字段则以源为准
     */
    public static void assemble(Map<String, PayChannelField> source, Map<String, PayChannelField> target) {
        if (MapUtils.isEmpty(source) || MapUtils.isEmpty(target)) {
            return;
        }
        Map<String, PayChannelField> sourceCopy = new HashMap<>(source);
        Iterator<Map.Entry<String, PayChannelField>> iterator = sourceCopy.entrySet().iterator();
        Map<String, PayChannelField> backupMap = Maps.newHashMap();
        while (iterator.hasNext()) {
            Map.Entry<String, PayChannelField> entry = iterator.next();
            if (!target.containsKey(entry.getKey())) {
                backupMap.put(entry.getKey(), entry.getValue());
                iterator.remove();
            }
        }
        target.putAll(backupMap);

        target.forEach((key, targetValue) -> {
            PayChannelField sourceValue = sourceCopy.get(key);
            if (sourceValue != null) {
                assemble(sourceValue, targetValue);
            }
        });
    }

    public static String calcTextNocheck(PayChannelField field) {
        if (field == null || field.getValue() == null) {
            return null;
        }
        if (field.getType() != PayChannelFieldType.TEXT) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_FIELD_TYPE_ACCESS_ERROR, "PayChannelFieldType.TEXT - " + JSON.toJSONString(field));
        }
        return field.getValue();
    }

    public static String calcText(PayChannelField field) {
        if (field == null || field.getValue() == null) {
            throw new NullPointerException("字符属性不能为空：" + JSON.toJSONString(field));
        }
        if (field.getType() != PayChannelFieldType.TEXT) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_FIELD_TYPE_ACCESS_ERROR, "PayChannelFieldType.TEXT - " + JSON.toJSONString(field));
        }
        return field.getValue();
    }

    public static String calcPathFileName(PayChannelField field) {
        Args.notBlank(field.getValue(), "value 不能为空");

        safetyGetFileModule(field);
        return field.getValue();
    }

    public static Path calcLocalPath(PayChannelField field) {
        FileModule module = safetyGetFileModule(field);
        Args.notBlank(module.getLocalPath(), "localPath 不能为空");
        Args.notBlank(field.getValue(), "value 不能为空");

        return Paths.get(module.getLocalPath(), field.getValue());
    }

    private static FileModule safetyGetFileModule(PayChannelField field) {
        if (field.getType() != PayChannelFieldType.FILE) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_FIELD_TYPE_ACCESS_ERROR, "PayChannelFieldType.FILE - " + JSON.toJSONString(field));
        }
        if (field.getModule() == null) {
            throw new NullPointerException("PayChannelFieldType.FILE - 文件属性不能为空：" + JSON.toJSONString(field));
        }
        return (FileModule) field.getModule();
    }

    public static <T extends PayChannelField> void assemble(T source, T target) {
        Args.notNull(target.getType(), "PayChannelFieldType 不能为空");
        target.setName(TradeUtils.nvl(source.getName(), target.getName()));
        target.setHint(TradeUtils.nvl(source.getHint(), target.getHint()));
        target.setValue(TradeUtils.nvl(source.getValue(), target.getValue()));

        if (source.getType() == null || source.getModule() == null) {
            return;
        }
        if (target.getType() == null || target.getModule() == null) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_FIELD_TYPE_ACCESS_ERROR, "source:" + JSON.toJSONString(source) + ", target:" + JSON.toJSONString(target));
        }
        target.checkModuleType(source);
        //noinspection unchecked
        target.getModule().assemble(source.getModule());
    }
}
