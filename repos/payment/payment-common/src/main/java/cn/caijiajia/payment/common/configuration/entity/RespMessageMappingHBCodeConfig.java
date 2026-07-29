package cn.caijiajia.payment.common.configuration.entity;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 渠道方响应 message 和 hb code 映射配置
 * 从 1000000 开始
 *
 * @author GengZhuozhuo
 * @date 2021-02-05
 */
@Data
@Slf4j
public class RespMessageMappingHBCodeConfig {

    /**
     * 自身 thirdPartyMessage 和 hb code 映射配置
     */
    private List<RespMessageMappingHBCode> respMessageMappingHBCodes = Lists.newArrayList();

    /**
     * 交易成功时hbCode
     */
    private Integer hbSuccessCode = 1000000;

    /**
     * 响应信息为空时返回的code
     */
    private Integer noRespMsgHBCode = 9999998;

    /**
     * 默认code
     */
    private Integer hbDefCode = 9999999;

    private List<JSONObject> msgConvertList;

    @Data
    public static class RespMessageMappingHBCode {

        /**
         * 渠道方返回的原始respMessage
         */
        private String respMessage;

        /**
         * payment自身code
         */
        private Integer hbCode;

    }

}
