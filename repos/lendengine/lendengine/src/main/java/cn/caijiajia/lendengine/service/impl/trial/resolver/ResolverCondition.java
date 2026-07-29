package cn.caijiajia.lendengine.service.impl.trial.resolver;

import cn.caijiajia.lendengine.common.constant.RepayPlanWay;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import com.google.common.base.Preconditions;
import lombok.Data;

/**
 * @Auther: houjun
 * @Date: 2018/6/5 22:00
 * @Description:
 */
@Data
public class ResolverCondition {
    private LendTypeCode lendType;
    private BizTypeCode bizType;
    private String assetBank;
    private String lendSource;
    private String productCd;
    private RepayPlanWay repayPlanWay;

    private String uid;

    private Integer stage;

    private String assetProductId;

    /**
     * 用户使用端是否支持权益流程
     */
    private Boolean supportEquity;

    /**
     * 是否支持使用权益
     */
    private Boolean canUseEquity;

    /**
     * 是否已使用权益
     */
    private Boolean hasUsedEquity;


    /**
     * 参数构建
     *
     * @param input 输入参数
     */
    public void inject(TrialInput input) {
        Preconditions.checkNotNull(input);
        setLendType(input.getLendType());
        setBizType(input.getBizType());
        setAssetBank(input.getAssetBank());
        setUid(input.getUid());
        setStage(input.getStage());
        setProductCd(input.getProductCd());
        setLendSource(input.getLendSource());
        setRepayPlanWay(input.getRepayPlanWay());
        setAssetProductId(input.getAssetProductId());
        setHasUsedEquity(input.getHasUsedEquity());
        setSupportEquity(input.getSupportEquity());
        setCanUseEquity(input.getCanUseEquity());
    }


}
