package cn.caijiajia.payment.util;

import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.manage.field.FileField;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.domain.bo.manage.field.TextField;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.FileModule;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.IFieldModule;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.TextModule;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-06-18
 */
@Component
public class FieldConverterRepository {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PayPropertyValidatorRepository payPropertyValidatorRepository;

    public Map<String, PayChannelField> safetyToFieldMap(String str) {
        Map<String, PayChannelField> map = toFieldMap(str);
        map.forEach((key, value) -> payPropertyValidatorRepository.validate(value));
        return map;
    }

    public Map<String, PayChannelField> toFieldMap(String str) {
        Map<String, PayChannelField> map = Maps.newHashMap();
        JSONObject jsonObject = JSON.parseObject(str);
        jsonObject.forEach((key, rawValue) -> {
            JSONObject value = (JSONObject) rawValue;
            PayChannelFieldType type = safetyGetType(str, value);
            PayChannelField field;
            switch (type) {
                case FILE:
                    field = map(value, FileField.class, FileModule.class);
                    break;
                case TEXT:
                    field = map(value, TextField.class, TextModule.class);
                    break;
                default:
                    throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_FIELD_TYPE_ACCESS_ERROR, str);
            }
            map.put(key, field);
        });
        return map;
    }

    public Map<String, PayChannelField> toFieldMapEncrypt(String str) {
        Map<String, PayChannelField> map = Maps.newHashMap();
        JSONObject jsonObject = JSON.parseObject(str);
        jsonObject.forEach((key, rawValue) -> {
            JSONObject value = (JSONObject) rawValue;
            PayChannelFieldType type = safetyGetType(str, value);
            PayChannelField field;
            switch (type) {
                case FILE:
                    field = map(value, FileField.class, FileModule.class);
                    if (!StringUtils.isBlank(field.getValue())
                            && !field.getValue().startsWith(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX)) {
                        // kms 迁移文件类名称前面添加 encrypt_
                        field.setValue(StringUtils.join(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX, field.getValue()));
                    }
                    break;
                case TEXT:
                    field = map(value, TextField.class, TextModule.class);
                    break;
                default:
                    throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_FIELD_TYPE_ACCESS_ERROR, str);
            }
            map.put(key, field);
        });
        return map;
    }

    private PayChannelFieldType safetyGetType(String str, JSONObject field) {
        PayChannelFieldType type = field.getObject("type", PayChannelFieldType.class);
        if (type == null) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_FIELD_TYPE_ACCESS_ERROR, "fieldList:" + str + ", field:" + field);
        }
        return type;
    }

    private <T extends PayChannelField, K extends IFieldModule> T map(JSONObject source, Class<T> clz, Class<K> moduleClz) {
        T target = modelMapper.map(source, clz);
        //noinspection unchecked
        target.setModule(source.getObject("module", moduleClz));
        return target;
    }
}
