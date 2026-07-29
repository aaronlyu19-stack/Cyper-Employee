package cn.caijiajia.payment.bo.baofoo;

import cn.caijiajia.payment.common.constant.BaofooContractPayEnum;
import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Created by qmac on 18/4/11.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InvokeInfoBo {

    /**
     * 渠道配置信息
     */
    private BaoFooPayProperty property;

    /**
     * 基本信息
     */
    private Map<String, String> bizInfoMap;

    /**
     * 请求敏感字段
     */
    private Map<String, String> sensitiveInfoMap;

    /**
     * 响应敏感字段
     */
    private List<String> returnSensitiveInfoList;


    private BaofooContractPayEnum baofooContractPayEnum;


}
