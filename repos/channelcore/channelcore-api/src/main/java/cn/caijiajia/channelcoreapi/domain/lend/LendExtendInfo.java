package cn.caijiajia.channelcoreapi.domain.lend;

import java.util.Map;

import com.alibaba.fastjson.annotation.JSONField;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 放款拓展参数
 *
 * @author liuchenglong
 * @date 2025-02-19 14:41
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendExtendInfo {
    /**
     * 可用额度
     */
    @JSONField(name = "api_appen_lend_available_limit")
    private Integer availableLimit;
    /**
     * 授信额度
     */
    @JSONField(name = "api_appen_lend_credit_limit")
    private Integer creditLimit;
    /**
     * 资信信息
     */
    private Map<String,Object> creditCoreData;
    /**
     * 渠道个性化风险参数	
     */
    private Map<String,Object> channelParam;
    /**
     * 拍拍贷订单来源
     */
    @JSONField(name = "api_appen_lend_xykj_orderfrom_mark")
    private String xykjOrderFrom;

    /**
     * 快手借款模式
     * NORMAL	普通模式。授信成功之后才能发起借款
     * RESERVATION	预约模式。在发起授信后，可以发起预约借款
     */
    private String ksLoanMode;

    /**
     * 借款路由流水号
     */
    private String routeBizSerial;
}
