package cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity;

import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.Agreement;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 权益信息
 *
 * @author liuchenglong
 * @date 2025-07-29 14:49
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MemBenefits implements Serializable {

    private static final long serialVersionUID = -4336283469297318509L;
    /**
     * 权益价值	必填
     */
    private String benefitValue;

    /**
     * 权益简称	必填
     */
    private String benefitName;

    /**
     * 权益供应商名称	必填
     */
    private String providerName;

    /**
     * 客服电话	必填
     */
    private String providerPhoneNo;

    /**
     * 权益生效时间	可选	格式：yyyyMMddHHmmss
     */
    private String effectiveTime;

    /**
     * 权益失效时间	可选	格式：yyyyMMddHHmmss
     */
    private String expirationTime;

    /**
     * 信协议清单	可选	限制为 H5 类型，列表中为复杂对象 agreement
     */
    private List<Agreement> agreementList;

    /**
     * 权益详情链接	必填	参考链接安全性方案
     * 该价位权益包的产品规则（详细券包内容的说明）
     */
    private String benefitsLink;

    /**
     * 是否支持线上还权益信息
     */
    private String isSupOnlineRepay = "N";
}
