package cn.caijiajia.hbloandeal.lend.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 静态协议列表返回
 *
 * @author cyt
 * @date 2022/9/6 11:04 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StaticAgreementResp {

    private String hint;

    private String title;

    private List<StaticAgreement> staticAgreementList;

    @Builder
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StaticAgreement {
        private String agreementName;
        private String agreementUrl;
        private String asyncAgreementKey;
    }
}
