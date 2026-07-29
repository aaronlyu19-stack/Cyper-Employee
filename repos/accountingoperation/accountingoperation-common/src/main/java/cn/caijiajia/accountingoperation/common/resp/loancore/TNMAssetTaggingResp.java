package cn.caijiajia.accountingoperation.common.resp.loancore;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TNMAssetTaggingResp extends BaseLoanCoreResp {

    /**
     * 借据号
     */
    private String billNo;
}