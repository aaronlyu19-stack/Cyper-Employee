package cn.caijiajia.fundcore.bo.cert;

import cn.caijiajia.bankgateway.common.req.ApplyFundCertReq;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 凭证文件申请bo
 *
 * @author wanweiying
 * @className FundCertFileApplyBo
 * @date 2025/10/23 15:48
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundCertFileApplyBo {
    /**
     * 订单号
     */
    private String stageOrderNo;
    /**
     * 借据号
     */
    private String loanReceiptNo;
    /**
     * 凭证类型
     */
    private String certType;

    /**
     * 是否重试
     */
    private Boolean ifRetry;
}
