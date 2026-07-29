package cn.caijiajia.channelcore.difference.yzf.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
public class YzfLimitChangeNotifyBo extends RestFulRequestBody {

    private static final long serialVersionUID = 2586405618655943861L;

    private String applyNo;//申请请求流水号

    private Integer updateLimit;//变更额度

    private String effectiveDate;//变更生效时间

    private String expiryDate;//变更失效时间

    /**
     * 01: 提额
     * 02: 降额
     * 03: 延长有效期
     * 04: 缩短有效期
     * 05: 修改利率
     * 06: 冻结额度
     * 07: 解冻额度
     */
    private String changeType;//变更类型RateInfo

    private List<RateInfo> rateList;

    //授信额度
    private Integer creditLimit;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RateInfo {

        private String rateUnit;

        private String rate;

        private String period;

    }


}

