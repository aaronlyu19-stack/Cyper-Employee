package cn.caijiajia.accountingoperation.common.req.accountadjust;

import cn.sunline.cls.param.enums.AuditResult;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/1/18 16:04
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoanCoreAdjustRegReq implements Serializable {
    private static final long serialVersionUID = 306387826980268981L;

    @NotBlank(message="调账流水号不能为空")
    @JsonProperty
    private String exTxnSeq;

    @JsonProperty
    private String lockSerial;

    @NotBlank(message = "借据号不能为空")
    @JsonProperty
    private String billNo;

    @NotNull(message = "调账结构体不能为空")
    @Valid
    @JsonProperty
    private List<LoanCoreAdjustDetail> txnAdjList;

    @Builder
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LoanCoreAdjustDetail {

        @NotBlank(message = "借据期供编号不能为空")
        private String termId;

        @NotNull(message = "交易金额不能为空")
        private Integer txnAmt;//交易金额

        @NotBlank(message = "余额成分不能为空")
        private String bnpType;

        @NotBlank(message = "交易码不能为空")
        private String txnCode; //交易码

        @NotNull(message = "审核结果不能为空")
        private AuditResult auditResult;

        @NotBlank(message = "审核备注不能为空")
        private String auditMemo;
    }
}
