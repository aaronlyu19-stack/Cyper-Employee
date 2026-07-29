package cn.caijiajia.hbloandeal.lend.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author gyk
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssetOpenAccountAgreement {

    @ApiModelProperty("多个贷款协议配置")
    private List<AgreementInfo> agreementList;

    @ApiModelProperty("同意多个协议的话术")
    private String checkDesc;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AgreementInfo{
        @ApiModelProperty("协议名称")
        private String agreementName;

        @ApiModelProperty("协议内容路径")
        private String agreementUrl;
    }
}
