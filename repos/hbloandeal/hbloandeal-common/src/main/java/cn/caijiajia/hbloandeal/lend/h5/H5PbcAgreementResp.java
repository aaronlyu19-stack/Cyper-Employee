package cn.caijiajia.hbloandeal.lend.h5;

import cn.caijiajia.hbloandeal.lend.resp.AssetLoanAgreementResp;
import cn.caijiajia.hbloandeal.lend.resp.PbcAgreementResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * h5借款协议信息
 *
 * @author hh～～
 * @date 2022/3/14 2:29 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5PbcAgreementResp {

    private List<PbcAgreementResp.PbcAgreement> pbcAgreement;

    private Boolean forcePopUp;

    private String checkDesc;

    private Boolean defaultCheck;

    private Boolean needCheckBox;

    private String tipForUnchecked;

    private List<AssetLoanAgreementResp.AgreementInfo> assetLoanAgreement;

}
