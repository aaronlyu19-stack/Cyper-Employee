package cn.caijiajia.hbloandeal.bo.loan;

import cn.caijiajia.hbloandeal.domain.PendingLendRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author shehong
 * @date 2019/6/18
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreLoanBo {
    private PendingLendRequest pendingLendRequest;

    private String serial;

    private String uid;

    private String bank;

    private String assetId;

    @ApiModelProperty("是否是代理兜底（网络不畅发生502的情况）")
    private  boolean proxyDefault;

    private String fundLendMode;
}
