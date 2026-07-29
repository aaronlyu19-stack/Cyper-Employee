package cn.caijiajia.channelcore.service.bo.bizflow;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditCoreInfoReq;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.bo.repay.RepaySubmitReq;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 业务流上下文对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BizContext {

    /**
     * 撞库对象
     */
    private AccessInBo accessInBo;
    /**
     * 授信对象
     */
    @FlowNodeBizData(type = ContextBizDataType.PROXY)
    private CreditApplyRequest creditApplyRequest;
    /**
     * 绑卡对象
     */
    private BindCardInBo bindCardInBo;
    /**
     * 绑卡请求
     */
    private BindCardRequest bindCardRequest;
    /**
     * 绑卡签约对象
     */
    private CardSigningInBo cardSigningInBo;

    private LendTrialRequest lendTrialRequest;

    private LendTrialResponse lendTrialResponse;

    private UserTradBusineTypeOutBo userTradBusineTypeOutBo;

    private LendSubmitRequest lendSubmitRequest;

    private UserInfo userInfo;

    private LendRouteOutBo lendRouteOutBo;

    private BindCard bindCard;

    private LendParams lendParams;

    private RepaySubmitRequest repaySubmitRequest;

    private List<Integer> stages;

    private LendOrder lendOrder;

    private LendOrderExt lendOrderExt;

    private RepaySubmitReq repaySubmitReq;

    private RepayTrialResp repayTrialResp;

    private RepayResultRabbitMqRequest repayResultRabbitMqRequest;

    private LendTrialResp lendTrialResp;

    private CreditCoreInfoReq creditCoreInfoReq;

    /**
     * 权益流水
     */
    private String equityToken;

    /**
     * 权益产品code
     */
    private String productCode;

    /**
     * 权益code
     */
    private String equityCode;
    /**
     * 试算流水号
     */
    private String lendToken;

}
