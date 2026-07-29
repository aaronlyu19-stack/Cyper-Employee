package cn.caijiajia.fundcore.bo.cert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 凭证文件申请结果bo
 *
 * @author wanweiying
 * @className FundCertFileApplyResultBo
 * @date 2025/10/27 16:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundCertFileApplyResultBo {

    /**
     * 借据号
     */
    private String loanReceiptNo;
    /**
     * 凭证类型
     */
    private String certType;

    /**
     * 开具结果
     */
    private String result;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 结果描述
     */
    private String remark;
}
