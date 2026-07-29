package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendTrialResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendScene;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrialStatus;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityLendTrialBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 借款试算结果业务对象
 *
 * @author liuchenglong
 * @date 2025-02-20 10:06
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendTrialResultBO extends BaseBO {

    /**
     * 总期数
     */
    private Integer totalStage;

    /**
     * 年化利率
     */
    private BigDecimal interestRate;

    /**
     * 应还总金额
     */
    private Integer amount;

    /**
     * 应还本金
     */
    private Integer principal;

    /**
     * 应还利息
     */
    private Integer fee;

    /**
     * 应还担保费
     */
    private Integer warrantyFee;

    /**
     * 资金方（渠道使用）
     */
    private String bank;

    /**
     * 资方所在区域
     */
    private BankArea bankAreas;

    /**
     * 分期计划列表
     */
    private List<LendTrialResp.RepayPlan> repayPlanList;

    /**
     * 借款试算状态
     */
    private LendTrialStatus lendTrialStatus;

    /**
     * 借款路由信息
     */
    private LendRouteInfoBO lendRouteInfo;

    /**
     * 资方
     */
    private String assetBank;

    /**
     * 资金包
     */
    private String assetProductId;

    private EquityLendTrialBO equityLendTrialInfo;
    /**
     * 借款场景
     */
    private LendScene lendScene;

    /**
     * 试算失败构建
     *
     * @param responseEnum 错误码
     * @param message      错误信息
     * @return LendTrialResultBO
     */
    public static LendTrialResultBO trialFailed(ResponseEnum responseEnum, String message) {
        return (LendTrialResultBO) new LendTrialResultBO()
                .setLendTrialStatus(LendTrialStatus.FAIL)
                .setCode(responseEnum)
                .setMsg(StringUtils.isBlank(message) ? responseEnum.getMsg() : (responseEnum.getMsg() + "-" + message));
    }
}
