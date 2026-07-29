package cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * 权益信息变更通知
 *
 * @author liuchenglong
 * @date 2025-07-29 15:00
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SKZXBenChangeNotice extends RestFulRequestBody {
    private static final long serialVersionUID = -4948932497349921735L;

    /**
     * 借据单号	必填	智信引擎借款申请单号
     */
    private String loanApplyNo;

    /**
     * 用户id	必填
     */
    private String userId;

    /**
     * 权益价值	必填
     */
    private String benefitValue;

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
     * 权益详情链接	必填	参考链接安全性方案
     */
    private String benefitsLink;
}
