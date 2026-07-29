package cn.caijiajia.fundcore.service.configs;


import cn.caijiajia.fundcore.bo.common.StandardErrorCodeBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import com.alibaba.excel.util.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @desc ：标准错误码
 * @author ：liugaochao
 * @date ：2025/09/05
 **/
@Slf4j
@Service
public class StandardErrorCodeService {

    @Autowired
    private Configs configs;

    private static final StandardErrorCodeBo DEFAULT_CONFIG_MISS_BO = new StandardErrorCodeBo(5099,"STANDARD_ERROR_CONFIG_MISS5099_INT","缺少标准码值映射配置");

    private static final StandardErrorCodeBo DEFAULT_LEND_TRIAL_BO = new StandardErrorCodeBo(1010,"LGT_TRADE_TRL010_EXT","资方未返回借款试算失败原因");

    /**
     * 资方错误码标准映射--放款试算，绑卡，授信，放款等场景
     * @param bizType 业务类型
     * @param fund 资方
     * @param errorMsg 错误msg
     * @return StandardErrorCodeBo (接口错误码,商务错误码)
     */
    public StandardErrorCodeBo getStandardErrorCodeBo (String bizType, String fund, String errorMsg) {
        StandardErrorCodeBo defaultBo = DEFAULT_CONFIG_MISS_BO;
        Map<String, Map<String, Object>> standardCodeMap = configs.getStandardErrorCodeMap();
        //配置中心没有配置 或者 对应bizType业务场景的标准码没有配置
        if (CollectionUtils.isEmpty(standardCodeMap) || CollectionUtils.isEmpty(standardCodeMap.get(bizType))) {
            return defaultBo;
        }
        //需要一个默认的错误码,兼容后续绑卡,授信等业务场景;如果是放款试算
        if (Objects.equals(bizType, TransCodeEnum.LEND_TRIAL.name())) {
            defaultBo = DEFAULT_LEND_TRIAL_BO;
        }

        Map<String, Object> bizTypeMap = standardCodeMap.get(bizType);
        //api 错误码
        Integer apiErrorCode = (Integer) bizTypeMap.getOrDefault("DEFAULT_ERROR_CODE", defaultBo.getApiStandardErrorCode());
        //商务错误码
        String businessCode = (String) bizTypeMap.getOrDefault("DEFAULT_BUSINESS_CODE",defaultBo.getBusinessStandardCode());
        //码值含义
        String businessMsg = (String) bizTypeMap.getOrDefault("DEFAULT_BUSINESS_MSG",defaultBo.getBusinessStandardMsg());
        //返回bo
        StandardErrorCodeBo resultBo = StandardErrorCodeBo.builder().
                apiStandardErrorCode(apiErrorCode).businessStandardCode(businessCode).businessStandardMsg(businessMsg).build();
        try {
            Integer mappingErrorCode = getMappingApiCodeByRetMsg(bizTypeMap,errorMsg,fund);
            //没有拿到默认的api 错误码,或者和默认错误码相同,直接返回
            if (mappingErrorCode == null || apiErrorCode.equals(mappingErrorCode)) {
                return resultBo;
            }

            //根据新的映射码api码值获取商务码值以及码值含义
            apiErrorCode = mappingErrorCode;
            resultBo.setApiStandardErrorCode(apiErrorCode);
            Map<String, Object> errorCodeConfigMap = standardCodeMap.get(bizType + "_STANDARD_CODE");
            if (errorCodeConfigMap.get(apiErrorCode.toString()) != null) {
                Map<String, String> errorCodeConfig = JSON.parseObject(errorCodeConfigMap.get(apiErrorCode.toString()).toString(), new TypeReference<Map<String, String>>() {});
                if (!CollectionUtils.isEmpty(errorCodeConfig)) {
                    //商务标准码值
                    String mappingBusinessCode = errorCodeConfig.get("business_code");
                    businessCode = StringUtils.isBlank(mappingBusinessCode) ? businessCode : mappingBusinessCode;
                    resultBo.setBusinessStandardCode(businessCode);
                    //码值含义
                    String mappingBusinessMsg = errorCodeConfig.get("business_msg");
                    businessMsg = StringUtils.isBlank(mappingBusinessMsg) ? businessMsg : mappingBusinessMsg;
                    resultBo.setBusinessStandardMsg(businessMsg);
                }
            }
        } catch (Exception e) {
            log.error("配置中心匹配资方标准错误码映射关系错误,bizType={},fund={},errorMsg={}", bizType, fund, errorMsg, e);
            throw e;
        }
        return resultBo;
    }

    /**
     *
     * @param bizTypeMap bizTypeMap
     * @param errorMsg 错误信息
     * @param fund 资方
     * @return 映射api码值
     */
    private Integer getMappingApiCodeByRetMsg (Map<String, Object> bizTypeMap, String errorMsg, String fund) {
        //内部通用的一些校验错误码提示信息:试算金额不能小于500,当前资方仅支持满额借款，请调整借款金额后重试
        Map<String,Integer> commonInnerErrorCodeMap = JSON.parseObject(bizTypeMap.get("COMMON_INNER_ERROR_CODE").toString(), new TypeReference<Map<String,Integer>>() {});
        if (!CollectionUtils.isEmpty(commonInnerErrorCodeMap)) {
            Integer mappingCode = commonInnerErrorCodeMap.get(errorMsg);
            if (mappingCode != null) {
                return mappingCode;
            }
        }

        //配置中获取不同资方 apiErrorCode 映射
        Map<String, Integer> errorMsgCodeMap = JSON.parseObject(bizTypeMap.get(fund).toString(), new TypeReference<Map<String, Integer>>() {});
        if (!CollectionUtils.isEmpty(errorMsgCodeMap)) {
            //有些错误MSG需要特殊映射处理,带有变量,没办法全匹配
            Map<String,List<String>> specialHandleMsgListMap = JSON.parseObject(bizTypeMap.get("SPECIAL_HANDLE_MSG").toString(), new TypeReference<Map<String,List<String>>>() {});
            return errorMsgCodeMap.get(specialHandle(errorMsg, fund, specialHandleMsgListMap));
        }
        return null;
    }

    /**
     * 部分资方的retMsg带有变量uid,或者堆栈都一起返回,需要截取一下
     * @param specialHandleMsgMap List<String> 特殊处理的错误码
     * @param fund 资方
     * @param errorMsg 资方返回错误信息
     * @return errorMsg 收敛后的错误信息
     */
    private String specialHandle(String errorMsg, String fund, Map<String,List<String>> specialHandleMsgMap) {
        if (CollectionUtils.isEmpty(specialHandleMsgMap)) {
            return errorMsg;
        }
        List<String> specialErrMsgList = specialHandleMsgMap.get(fund);
        if (CollectionUtils.isEmpty(specialErrMsgList)) {
            return errorMsg;
        }

        for (String specialHandleMsg : specialErrMsgList) {
            if (errorMsg.contains(specialHandleMsg)) {
                return specialHandleMsg;
            }
        }
        return errorMsg;
    }
}
