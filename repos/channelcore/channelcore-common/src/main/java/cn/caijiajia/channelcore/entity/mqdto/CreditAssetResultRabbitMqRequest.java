package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import lombok.Data;

import java.util.List;


@Data
public class CreditAssetResultRabbitMqRequest extends RabbitRequestBody {
    private static final long serialVersionUID = 4907519391812522125L;

    /** 最终申请结果 ACCEPTED(通过) DENIED(拒绝) */
    private String result;

    /** 用户id */
    private String uid;

    /** 案件ID */
    private String lawId;

    /** 渠道 */
    private String channel;

    /** 资方审核结果列表 */
    private List<AuditResultDetail> auditResultDetail;

    @Data
    public static class AuditResultDetail{
        /** 审核结果ACCEPTED(通过)
         DENIED(拒绝) */
        private String status;

        /** 额度(重资产没有) */
        private int limit;

        /** 定价（重资产没有） */
        private String price;

        /** 资方（重资产没有） */
        private String bankCode;

        /** 资方包ID */
        private String assetId;

        /** 类型：
         LIGHT_ASSET,
         HEAVY_ASSET */
        private String assetType;
    }

}
