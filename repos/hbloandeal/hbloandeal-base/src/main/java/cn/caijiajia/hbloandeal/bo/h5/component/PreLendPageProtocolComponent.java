package cn.caijiajia.hbloandeal.bo.h5.component;

import cn.caijiajia.hbloandeal.lend.resp.AssetLoanAgreementResp;
import cn.caijiajia.hbloandeal.lend.resp.PbcAgreementResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * prelend-预提交页协议组件信息
 *
 * @author hh～～
 * @date 2022/3/1 下午4:24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreLendPageProtocolComponent extends ComponentBaseInfo {

    private  H5PbcAgreementData componentData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class H5PbcAgreementData{

        private List<PbcAgreementResp.PbcAgreement> pbcAgreement;

        private Boolean forcePopUp;

        private String checkDesc;

        private Boolean defaultCheck;

        private Boolean needCheckBox;

        private String tipForUnchecked;

        private List<AssetLoanAgreementResp.AgreementInfo> assetLoanAgreement;

    }


}
