package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

/**
 * @author shehong
 * @date 2020-03-12
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnionLoanBo {

    private String defaultAssetId;

    private String unionLoanAssetId;

    private String institutionName;

    private String repayFeeDesc;

    private String lendDesc;

    private String buttonText;

    private String buttonUrl;

    private String institutionDesc;

    private String insureDesc;

    private String insureTitle;
}
