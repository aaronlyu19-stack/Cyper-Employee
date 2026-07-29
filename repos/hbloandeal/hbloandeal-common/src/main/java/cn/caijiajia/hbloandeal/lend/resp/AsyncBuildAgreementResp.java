package cn.caijiajia.hbloandeal.lend.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/9/6 11:04 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AsyncBuildAgreementResp {

    private AssetLoanAgreementResp assetLoanAgreement;

    private PbcAgreementResp pbcAgreement;

}
