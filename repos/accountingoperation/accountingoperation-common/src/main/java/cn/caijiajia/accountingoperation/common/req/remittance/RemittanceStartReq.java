package cn.caijiajia.accountingoperation.common.req.remittance;

import cn.caijiajia.accountingoperation.common.bo.RemittanceOrderBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * date 2019/8/21
 * time 下午3:19
 *
 * @author lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel("退汇工单请求参数")
public class RemittanceStartReq {
    List<RemittanceOrderBo> remittanceOrderBos;

    @ApiModelProperty("附件信息")
    RemittanceAttachmentBo remittanceAttachmentBo;

    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    public static class RemittanceAttachmentBo {
        @ApiModelProperty("处理方式")
        private String dealWithType;

        @ApiModelProperty("处理原因")
        private String dealWithReason;

        @ApiModelProperty("处理说明")
        private String dealWithExplain;

        @ApiModelProperty("踢退原因")
        private String rejectReason;

        @ApiModelProperty("处理凭证地址")
        private List<Certificate> certificates;

        /**
         * 处理凭证的地址
         */
        @Data
        @NoArgsConstructor
        @Builder
        @AllArgsConstructor
        public static class Certificate {

            private String fileName;

            private String fileId;

            private String url;

        }
    }
}
