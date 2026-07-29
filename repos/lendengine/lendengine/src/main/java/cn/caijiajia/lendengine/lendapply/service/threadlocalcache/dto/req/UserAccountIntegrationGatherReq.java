package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req;

import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import lombok.*;

import javax.annotation.Nullable;

/**
 * @author liMingLiang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAccountIntegrationGatherReq {

    private String uid;

    private UserAccTypeCode userAccType;

    /**
     * 轻资产没有 productCd
     */
    @Nullable
    private String productCd;

    private String lendSource;

    private String accountType;

    @EqualsAndHashCode.Exclude
    private String bizSerial;

    @EqualsAndHashCode.Exclude
    private LendBizCacheFetchStrategyEnum strategyEnum;
}
