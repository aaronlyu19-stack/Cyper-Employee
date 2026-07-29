package cn.caijiajia.hbloandeal.bo;

import lombok.*;

import java.util.List;

/**
 * 大地协议展示配置内容
 * @author gyk
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LandAgreementBo {

    //同意协议的话术(包括借款协议）
    private List<AgreementBo> agreementList;

    //同意协议的话术
    private String checkDesc;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgreementBo{

        //协议名称
        private String agreementName;

        //协议路径
        private String agreementUrl;

    }
}
