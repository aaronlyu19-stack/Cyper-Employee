package cn.caijiajia.customercenter.customer.verify.items;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import cn.caijiajia.customercenter.base.service.CustomerTemplateOpenService;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.configuration.CustomerTemplateVerifyConfig;
import cn.caijiajia.customeroperation.common.req.CustomerCenterTemplateReq;
import cn.caijiajia.customeroperation.common.req.SystemConfigReq;
import cn.caijiajia.customeroperation.common.vo.CustomerCenterTemplateVo;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 客户模板校验
 * 根据模板信息配置校验数据是否符合模板配置规范
 *
 * @author 付晓飞
 * @date 2024/5/23 7:03 下午
 */
@Component
public class CustomerTemplateVerifyItem {

    /**
     * 模板校验失败的提示信息
     */
    private static final String VERIFY_ERROR_MSG_FORMAT = "，字段[%s]的值[%s]不在模板配置[%s]中";

    private static final String CUSTOMER_TEMPLATE_ERR_MONITOR = "customercenter_template_err_monitor";

    @Resource
    private CustomerConfigs customerConfigs;

    @Resource
    private CustomerTemplateOpenService customerTemplateOpenService;

    /**
     * 数据校验
     * @param data      数据
     * @throws CjjClientException   校验未通过时抛出
     */
    public void verify(BaseReq data) {
        // 1. 获取模板校验配置
        Class<? extends BaseReq> dataClass = data.getClass();
        CustomerTemplateVerifyConfig config = customerConfigs.getTemplateVerifyConfigs().get(dataClass.getSimpleName());
        if (config == null) {
            return;
        }
        // 2. 获取所有的模板类型，统一拉取模板信息
        Map<String, CustomerTemplateVerifyConfig.FieldVerifyConfig> fieldNameAndTemplateCodeMap = config.getFieldNameAndTemplateCodeMap();
        if (fieldNameAndTemplateCodeMap == null || fieldNameAndTemplateCodeMap.isEmpty()) {
            return;
        }
        Map<String, CustomerCenterTemplateVo> templateMap = queryTemplateMap(fieldNameAndTemplateCodeMap);

        // 3. by 字段进行模板信息校验
        Field[] fields = dataClass.getDeclaredFields();
        for (Field field : fields) {
            String name = field.getName();
            if (!templateMap.containsKey(name)) {
                continue;
            }
            verifyField(data, field, templateMap.get(name), fieldNameAndTemplateCodeMap);
        }
    }

    /**
     * 获取模板信息
     *
     * @param fieldNameAndTemplateCodeMap 字段名称和模板编码的映射关系：key 字段名称 | value   模板编码
     * @return 字段和模板的对应关系：key 字段名称 | value 模板信息配置
     */
    private Map<String, CustomerCenterTemplateVo> queryTemplateMap(Map<String, CustomerTemplateVerifyConfig.FieldVerifyConfig> fieldNameAndTemplateCodeMap) {
        // 构建所有需要查询的模板类型
        // 筛选fieldNameAndTemplateCodeMap中enable是true的数据
        fieldNameAndTemplateCodeMap = fieldNameAndTemplateCodeMap.entrySet().stream().filter(x -> Boolean.TRUE.equals(x.getValue().isEnable())).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        List<String> templateTypes = new ArrayList<>(fieldNameAndTemplateCodeMap.size());
        Map<String, String> fieldKeyMap = new HashMap<>(fieldNameAndTemplateCodeMap.size());
        fieldNameAndTemplateCodeMap.forEach((k, v) -> {
            templateTypes.add(v.getType());
            fieldKeyMap.put(k, v.getType() + "-" + v.getCode());
        });
        // 统一进行查询
        List<CustomerCenterTemplateVo> templateVos =
                customerTemplateOpenService.queryTemplate(CustomerCenterTemplateReq.builder().templateType
         (templateTypes).build());
        Map<String, CustomerCenterTemplateVo> keyTemplateMap = templateVos.stream().collect(Collectors.toMap(v -> v.getTemplateType() + "-" + v.getCode(), v -> v));
        Map<String, CustomerCenterTemplateVo> result = new HashMap<>(fieldNameAndTemplateCodeMap.size());
        // 构建返回数据格式
        fieldKeyMap.forEach((k, v) -> {
            CustomerCenterTemplateVo customerCenterTemplateVo = keyTemplateMap.get(v);
            if (customerCenterTemplateVo != null) {
                result.put(k, customerCenterTemplateVo);
            } else {
                LogUtil.warn("字段校验配置异常，没有对应的模板配置", "CustomerTemplateVerifyItem", k, v);
            }
        });
        return result;
    }

    /**
     * 数据字段校验
     *
     * @param data       数据
     * @param templateVo 模板配置
     * @param field      字段
     * @throws CjjClientException 模板校验不通过时返回
     */
    private void verifyField(BaseReq data, Field field, CustomerCenterTemplateVo templateVo,
                             Map<String, CustomerTemplateVerifyConfig.FieldVerifyConfig>  templateMap) {
        try {
            field.setAccessible(true);
            Object o = field.get(data);
            if (Objects.isNull(o)) {
                return;
            }
            List<SystemConfigReq> enumDatas = templateVo.getEnumDatas();
            if (enumDatas == null || enumDatas.isEmpty()) {
                return;
            }


            List<String> values = enumDatas.stream().filter(x -> Boolean.TRUE.equals(x.getEnable())).map(SystemConfigReq::getKey).collect(Collectors.toList());
            if (!values.contains(o.toString())) {
                // 构建异常信息返回
                int code = CodeEnum.CCVE_CUSTOMER_TEMPLATE_VERIFY_ERROR.getCode();
                String msg = String.format(VERIFY_ERROR_MSG_FORMAT, field.getName(), o, values);
                msg = CodeEnum.CCVE_CUSTOMER_TEMPLATE_VERIFY_ERROR.getDesc() + msg;
                boolean skipError = templateMap.entrySet().stream().filter(x -> field.getName().equalsIgnoreCase(x.getValue().getCode())&&Boolean.TRUE.equals(x.getValue().isSkipError())).anyMatch(x -> true);
                sendErrorToLogMonitor(field.getName(), msg);
                if (skipError) {
                    return;
                }
                ExceptionUtil.throwExceptionAndPrintLog(code, msg, "verifyField", o, templateVo.getCode());
            }
        } catch (IllegalArgumentException | IllegalAccessException e) {
            LogUtil.error("字段校验异常", "CustomerTemplateVerifyItem", e);
        }
    }


    /**
     * 发送异常数据到日志监控
     * @param code 错误码
     * @param msg 错误信息
     */
    private void sendErrorToLogMonitor(String code, String msg) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", code);
        jsonObject.put("msg", msg);
        MetricsLogger.logJson(CUSTOMER_TEMPLATE_ERR_MONITOR, jsonObject.toJSONString());
    }

}
