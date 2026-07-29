package cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.bo.LendPlanResp;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Set;
import java.util.concurrent.Future;

/**
 * @author limingliang
 */
@Data
public class CustomerStrategyV4Req {

    public static final String CHECK_SCENE = "check";
    public static final String LEND_SCENE = "lend";

    @NotBlank(message = "bizSerial 流水号不能为空")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String bizSerial;

    @NotBlank(message = "uid 不能为空")
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    @NotBlank(message = "bizType 不能为空")
    private BizTypeCode bizType;

    /**
     * 用户可用额度
     */
    private Integer availableLimitSupplier;

    /**
     * 执行阶段
     */
    private String phase;

    /**
     * 借款类型
     */
    @NotBlank(message = "bizType 不能为空")
    private LendTypeCode lendType;

    @ApiModelProperty(value = "是否支持对客额度展示")
    private Boolean customerLimitSupport;

    /**
     * 业务类型标签
     * ANY_REPAY, REPAY_ANY, QUICK_LEND, TIMED_LEND
     */
    private Set<BizTypeTagCode> bizTypeTagCodeSet;

    /**
     * 借款金额
     */
    private Integer lendAmount;

    /**
     * 场景
     */
    private String scene = LEND_SCENE;

    /**
     * 分期
     */
    private Integer stage;

    /**
     * productCd
     */
    private String productCd;

    /**
     * 资产类型
     */
    private String assetType;

    /**
     * 借款步骤
     */
    private String lendStep;

    /**
     * 借款计划异步执行器
     */
    private Future<LendPlanResp> lendPlanRespFuture;
}
