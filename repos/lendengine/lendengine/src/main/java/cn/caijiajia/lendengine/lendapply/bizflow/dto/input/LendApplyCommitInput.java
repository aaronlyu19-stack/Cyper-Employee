package cn.caijiajia.lendengine.lendapply.bizflow.dto.input;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 该类中的参数对应上游的入参，初始化后不得进行变更
 *
 * @author liMingLiang
 */
@Data
public class LendApplyCommitInput {

    /**
     * uid
     */
    @NotBlank(message = "uid 不能为空")
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    /**
     * 业务流水号，关联交易，幂等
     */
    @NotBlank(message = "bizSerial 不能为空")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String bizSerial;

    /**
     * bizType
     */
    @NotNull(message = "bizType 不能为空")
    private BizTypeCode bizType;

    /**
     * bizFlow业务流程入口枚举
     */
    @NotNull(message = "bfLendApplyFlowEntranceEnum 不能为空")
    private BfLendApplyFlowEntranceEnum bfLendApplyFlowEntranceEnum;

    /**
     * 产品号
     * notNull：DCP
     * null：lightAsset
     */
    private String productCd;

    /**
     * 放款方
     * null：DCP
     */
    private String bank;

    /**
     * 资产包
     * null：DCP
     */
    private String assetId;

    /**
     * 借款金额「原始」，流程中可能会变更
     */
    @NotNull(message = "lendAmount 不能为空")
    @Min(1)
    private Integer lendAmount;

    /**
     * 分期「原始」，流程中可能会变更
     */
    @NotNull(message = "stage 不能为空")
    private Integer stage;

    /**
     * 借款卡 Id
     * null：DCP
     */
    private String lendCardId;

    /**
     * 还款卡 Id
     */
    private String repayCardId;

    /**
     * 借款用途
     * null：DCP
     */
    private String lendPurpose;

    /**
     * 年化费率
     * null：DCP、轻资产、重资产
     * notnull：assetAccess
     */
    private String annualFeeRate;

    /**
     * 优惠券
     */
    private String couponId;

    /**
     * 借款来源
     */
    @NotNull(message = "lendSource 不能为空")
    private String lendSource;

    /**
     * 请求来源
     * notNull：DCP
     */
    private String requestSource;

    /**
     * 业务类型标签
     * null：DCP
     */
    private String bizTypeTag;

    /**
     * 借款类型
     */
    private LendTypeCode lendType;

    private String merchantNo;

    /**
     * 大字段内容，记录上游原始传入字段，不建议使用该字段，请使用 {@link LendApplyBo#getExtField()}
     */
    private Map<String, Object> extField;

    /**
     * 额外参数
     */
    private Param param;

    /**
     * 周期间隔数
     */
    private Integer cycleInterval;

    /**
     * 周期间隔类型，Y: '年', M: '月', D: '日'，cycleInterval 传值时生效，不传默认是:D
     */
    private String cycleType;

    /**
     * 资方放款模式(断直连tag)
     */
    private String fundLendMode;

    /**
     * 是否支持权益
     */
    private Boolean supportEquity;

    /**
     * 是否可以使用权益
     */
    private Boolean canUseEquity;

    /**
     * 是否已使用权益
     */
    private Boolean hasUsedEquity;

    /**
     * 权益产品编码
     */
    private String equityProductCd;

    /**
     * 权益token
     */
    private String equityToken;

    /**
     * 曝光的权益类型
     */
    private String exposeEquityProductClass;

    /**
     * 开通场景所在资源位
     */
    private String sceneType;

    /**
     * 借款所在地
     */
    private String lendLocationLabel;

    /**
     * 借款资金模式
     */
    private String loanFundMode;

    /**
     * 支持路由的资金列表（即「大列表」）assetId 列表（REQ-34839 息费明细改造），放款轮询白名单过滤数据源。
     */
    private java.util.List<String> routableFundList;

    public Param fetchParam() {
        if (param == null) {
            param = new Param();
        }
        return param;
    }

    @Data
    public static class Param {

        private String osType;
    }
}
