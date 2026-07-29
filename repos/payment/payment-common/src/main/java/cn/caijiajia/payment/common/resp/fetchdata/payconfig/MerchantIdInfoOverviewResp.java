package cn.caijiajia.payment.common.resp.fetchdata.payconfig;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
@Data
public class MerchantIdInfoOverviewResp {

    private List<MerchantIdInfoOverview> merchantIdInfoOverviewList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MerchantIdInfoOverview {
        private String merchantId;

        private Boolean supportShare;
    }
}
