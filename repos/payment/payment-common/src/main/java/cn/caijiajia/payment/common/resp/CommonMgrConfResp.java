package cn.caijiajia.payment.common.resp;

import java.util.List;
import java.util.Map;

import cn.caijiajia.payment.common.configuration.entity.EnumMapping;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommonMgrConfResp {

    /**
     * 处理结果 枚举映射关系
     */
    private List<EnumMapping>  resultEnumMappingBoList;

    // 签约验卡 tab 枚举 映射关系
    private List<EnumMapping> signCardVerificationEnumMappingBoList;

    // 支付交易 tab 枚举 映射关系
    private List<EnumMapping> paymentTransEnumMappingBoList;

    // 商户号主体枚举映射merchantSubject
    private List<EnumMapping> merchantSubjectEnumMappingBoList;

    // 支付策略码 功能枚举映射关系
    private List<EnumMapping> channelBizTypeEnumMappingBoList;

    /**
     * 支付时效
     */
    private List<EnumMapping> settlementTimeEffectuateEnumList;

    /**
     * 支付能力
     */
    private List<EnumMapping> payCapacityEnumList;

    /**
     * 用于配置一些支付渠道
     * 这些支付渠道在新建支付策略码时，不走部分验证逻辑
     */
    private Map<String,String> exclude;

}
