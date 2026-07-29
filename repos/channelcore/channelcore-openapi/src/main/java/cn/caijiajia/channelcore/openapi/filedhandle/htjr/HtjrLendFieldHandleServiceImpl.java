package cn.caijiajia.channelcore.openapi.filedhandle.htjr;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.contract.SceneAgreeHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.LendAuditStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmLoanAuditStatus;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmRejectCode;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrLoanStatus;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrTermStatus;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrContractInfo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 借款字段处理
 *
 * @author wuxiaoxing
 * @date 2023/6/13 16:51
 */
@Service
public class HtjrLendFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Resource
    private IUserService userService;
    @Autowired
    private ILendBasicService lendBasicService;
    @Autowired
    private Configs configs;
    @Resource
    private ICreditQueryService creditQueryService;

    @Resource
    private SceneAgreeHandlerService sceneAgreeHandlerService;

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.LEND_PLAN.name();
    }

    @Override
    public String channel() {
        return SystemConstant.HTJR_ROUTENAME;
    }

    /**
     * 根据借贷字段处理对象转换审核状态。
     * <p>
     * 此方法用于根据传入的借贷字段处理对象（lendFieldHandleVo）的状态，来决定应该返回哪个借贷审核状态码。
     * 审核状态可能的转换包括：未设置审核状态时根据贷款状态判断、已审核、被拒绝和其他情况默认为审核中。
     *
     * @param lendFieldHandleVo 借贷字段处理对象，包含贷款和审核状态信息。
     * @return 对应的借贷审核状态码。
     */
    public Integer loanAuditStatusConvert(LendFieldHandleVo lendFieldHandleVo) {
        if (StringUtils.isBlank(lendFieldHandleVo.getAuditStatus())) {
            if (StringUtils.isNotBlank(lendFieldHandleVo.getLoanStatus()) &&
                    LendOrderStatusEnum.SUBMIT_FAIL.name().equals(lendFieldHandleVo.getLoanStatus())) {
                return DxmLoanAuditStatus.REJECT.getCode();
            } else {
                return DxmLoanAuditStatus.AUDITING.getCode();
            }
        }

        if (LendAuditStatusEnum.AUDITED.getCode().equals(lendFieldHandleVo.getAuditStatus())) {
            return DxmLoanAuditStatus.AUDITED.getCode();
        } else if (LendAuditStatusEnum.REJECTED.getCode().equals(lendFieldHandleVo.getAuditStatus())) {
            return DxmLoanAuditStatus.REJECT.getCode();
        } else {
            return DxmLoanAuditStatus.AUDITING.getCode();
        }

    }

    /**
     * 期次状态
     *
     * @param lendFieldHandleVo lendFieldHandleVo
     * @return String
     */
    public String lendStatusConvert(LendFieldHandleVo lendFieldHandleVo) {
        if (StagePlanStatus.PAY_OFF.name().equals(lendFieldHandleVo.getLoanStatus())) {
            return HtjrTermStatus.PAYOFF.name();
        }
        if (lendFieldHandleVo.getOverDueDays() > 0) {
            return HtjrTermStatus.OVERDUE.name();
        }

        if (lendFieldHandleVo.getPaidAmount() > 0) {
            return HtjrTermStatus.PART_PAID.name();
        }
        return HtjrTermStatus.PAYING.name();
    }

    /**
     * 期次状态
     *
     * @param lendFieldHandleVo lendFieldHandleVo
     * @return String
     */
    public String loanStatusConvert(LendFieldHandleVo lendFieldHandleVo) {
        LendOrderStatusEnum status = LendOrderStatusEnum.valueOf(lendFieldHandleVo.getLendStatus());
        if (status == LendOrderStatusEnum.PROCESSING || status == LendOrderStatusEnum.CREATED) {
            return HtjrLoanStatus.APPLYING.name();
        }
        if (status == LendOrderStatusEnum.SUBMIT_FAIL || status == LendOrderStatusEnum.LEND_FAIL) {
            return HtjrLoanStatus.FAIL.name();
        }
        if (StagePlanStatus.PAY_OFF.name().equals(lendFieldHandleVo.getLoanStatus())) {
            return HtjrLoanStatus.PAYOFF.name();
        }
        if (lendFieldHandleVo.getOverDueDays() > 0) {
            return HtjrLoanStatus.OVERDUE.name();
        }
        return HtjrTermStatus.PAYING.name();
    }


    /**
     * 查询用户的可用贷款额度。
     *
     * @param lendFieldHandleVo 包含用户ID和渠道信息的贷款字段处理实体
     * @return 如果查询成功，返回用户的最大可用贷款额度；如果查询失败或用户无额度，返回0
     */
    public Integer availableLimit(LendFieldHandleVo lendFieldHandleVo) {
        // 通过用户的ID和渠道信息查询用户的信用额度
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(lendFieldHandleVo.getUid(), lendFieldHandleVo.getChannel());
        // 如果查询结果为空，则认为用户无可用额度，返回0
        if (Objects.isNull(queryCreditResponse)) {
            return 0;
        }
        // 返回查询到的用户最大可用额度
        return queryCreditResponse.getMaxAmount();
    }

    /**
     * 根据借贷字段处理对象获取拒绝代码。
     * 此方法用于根据借贷订单的状态来判断是否应该返回特定的拒绝代码。
     *
     * @param lendFieldHandleVo 借贷字段处理对象，包含借贷订单的状态信息。
     * @return 如果订单状态为提交失败或借贷失败，返回相应的拒绝代码；否则返回null。
     */
    public String reasonCode(LendFieldHandleVo lendFieldHandleVo) {
        // 根据传入的借贷字段处理对象获取借贷订单状态
        LendOrderStatusEnum lendOrderStatusEnum = LendOrderStatusEnum.valueOf(lendFieldHandleVo.getLoanStatus());

        // 判断借贷订单状态是否为提交失败或借贷失败
        if (LendOrderStatusEnum.SUBMIT_FAIL.equals(lendOrderStatusEnum) || LendOrderStatusEnum.LEND_FAIL.equals(lendOrderStatusEnum)) {
            // 如果是，则返回相应的拒绝代码R0017
            return DxmRejectCode.R0017.getCode();
        }

        // 如果订单状态不是提交失败或借贷失败，则不返回拒绝代码
        return null;
    }

    /**
     * 获取结清日期
     *
     * @param lendFieldHandleVo lendFieldHandleVo
     * @return Long
     */
    public Long repayDay(LendFieldHandleVo lendFieldHandleVo) {
        if (Objects.isNull(lendFieldHandleVo.getRepaidAt())) {
            return 0L;
        }
        if (!StagePlanStatus.PAY_OFF.name().equals(lendFieldHandleVo.getLoanStatus())) {
            return 0L;
        }
        return lendFieldHandleVo.getRepaidAt().getTime();
    }

    /**
     * 根据序列号和渠道查询借阅订单扩展信息中的sessionId。
     * <p>
     * 本方法通过序列号和渠道从借阅基础服务中查询借阅订单的扩展信息，并尝试从这些信息中提取sessionId。
     * 如果订单存在且扩展信息不为空，将尝试解析sessionId并返回。
     * 如果订单不存在或扩展信息为空，则不返回任何sessionId。
     *
     * @param lendFieldHandleVo 包含借阅订单序列号和渠道信息的Vo对象。
     * @return 如果找到有效的sessionId，则返回它；否则返回null。
     */
    public String sessionId(LendFieldHandleVo lendFieldHandleVo) {
        // 根据序列号和渠道查询借阅订单扩展信息
        LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(lendFieldHandleVo.getSerial(), lendFieldHandleVo.getChannel());
        // 检查借阅订单是否存在且扩展信息不为空
        if (Objects.nonNull(lendOrderExt) && StringUtils.isNotBlank(lendOrderExt.getExtInfo())) {
            // 尝试从扩展信息中提取sessionId并返回
            return (String) JSONPath.read(lendOrderExt.getExtInfo(), "$.sessionId");
        }
        // 如果订单不存在或扩展信息为空，返回null
        return null;
    }

    /**
     * 计算日利率
     * 根据传入的贷款字段处理对象，获取年化费率并计算出日利率
     * 日利率计算方式为：年化费率 * 100 / 360
     * 注意：只有当贷款状态为“放款成功”时，才进行计算，否则返回0.00
     *
     * @param lendFieldHandleVo 贷款字段处理对象，包含贷款状态和年化费率等信息
     * @return 返回计算得到的日利率，格式为字符串
     */
    public String interestRate(LendFieldHandleVo lendFieldHandleVo) {
        // 检查贷款状态是否为“放款成功”，且年化费率是否存在
        if (!LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendFieldHandleVo.getLoanStatus()) ||
                Objects.isNull(lendFieldHandleVo.getAnnualFeeRate())) {
            return "0.00";
        }

        // 计算日利率，并返回结果
        return NumberUtil.divide(NumberUtil.multiply(lendFieldHandleVo.getAnnualFeeRate(), 100), 360, 2).toString();
    }


    /**
     * 根据资产方代码获取资产方名称。
     * 如果资产方代码为空或在配置中找不到对应的名称，则返回默认的资产方名称。
     *
     * @param lendFieldHandleVo 资产方代码所在的VO对象。
     * @return 对应的资产方名称，如果找不到则返回默认名称。
     */
    /**
     * 放款资方名称
     *
     * @param lendFieldHandleVo
     * @return
     */
    public String assetBankName(LendFieldHandleVo lendFieldHandleVo) {
        // 检查资产方代码是否为空
        if (StringUtils.isBlank(lendFieldHandleVo.getAssetBank())) {
            return null;
        }
        // 获取资产方名称配置映射
        Map<String, String> assetBankNameConfigMap = configs.getAssetBankNameConfigMap();
        // 检查资产方代码是否在配置中存在
        if (assetBankNameConfigMap.containsKey(lendFieldHandleVo.getAssetBank())) {
            return assetBankNameConfigMap.get(lendFieldHandleVo.getAssetBank());
        }
        // 如果资产方代码不存在于配置中，返回默认的资产方名称
        return CommonConsts.ASSET_BANK_DEFAULT_NAME;
    }

    /**
     * 放款资方名称 放款资方名称
     *
     * @param lendFieldHandleVo lendFieldHandleVo
     * @return String
     */
    public String transferOrderToInner(LendFieldHandleVo lendFieldHandleVo) {
        if (StringUtils.isBlank(lendFieldHandleVo.getOutOrderNo())) {
            return null;
        }
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(lendFieldHandleVo.getOutOrderNo(), SystemConstant.HTJR_ROUTENAME);
        return lendOrder != null ? lendOrder.getOrderNo() : null;
    }


    /**
     * 根据借阅字段处理对象获取合同信息。
     * 该方法通过用户ID和渠道信息查询用户详情，然后根据用户详情调用场景同意处理服务，
     * 最终将场景同意响应中的协议列表转换为合同信息列表返回。
     *
     * @param lendFieldHandleVo 借阅字段处理对象，包含用户ID和订单号等信息。
     * @return 合同信息列表，根据场景同意响应中的协议列表转换得到。
     */
    public List<HtjrContractInfo> getContractInfo(LendFieldHandleVo lendFieldHandleVo) {
        //非放款成功未生成协议则返回空
        if(!LendOrderStatusEnum.isLendSuc(lendFieldHandleVo.getLoanStatus())){
            return Lists.newArrayList();
        }
        // 初始化用户ID和uid为空字符串
        String userId = StringUtils.EMPTY;
        String uid = StringUtils.EMPTY;

        // 根据用户ID和渠道查询用户信息
        UserInfo userInfo = userService.queryByCuidAndChannel(lendFieldHandleVo.getUserId(), SystemConstant.HTJR_ROUTENAME);
        if (null != userInfo) {
            // 如果用户信息存在，提取用户cuid和uid
            userId = userInfo.getCuid();
            uid = userInfo.getUid();
        }

        // 创建场景同意请求对象，并设置用户ID、uid和场景代码等信息
        SceneAgreeRequest sceneAgreeRequest = new SceneAgreeRequest();
        sceneAgreeRequest.setUserId(userId);
        sceneAgreeRequest.setUid(uid);
        sceneAgreeRequest.setScenes(Lists.newArrayList(SceneCodeEnum.LOAN_STEP.name()));
        sceneAgreeRequest.setOrderNo(lendFieldHandleVo.getOutOrderNo());

        // 调用场景同意处理服务，发送场景同意请求
        SceneAgreeResponse sceneAgreeResponse = sceneAgreeHandlerService.handle(sceneAgreeRequest);

        // 对场景同意响应中的协议列表进行流式处理，转换为合同信息列表并返回
        return sceneAgreeResponse.getSceneAgreementDtos().stream()
                .map(SceneAgreeResponse.SceneAgreementDto::getSceneAgreement)
                .map(SceneAgreeResponse.SceneAgreement::getAgreementList)
                .flatMap(Collection::stream)
                .map(e -> {
                    HtjrContractInfo htjrContractInfo = new HtjrContractInfo();
                    htjrContractInfo.setContractId(e.getCode()+"_"+lendFieldHandleVo.getOutOrderNo());
                    htjrContractInfo.setContractName(e.getTitle());
                    return htjrContractInfo;
                })
                .collect(Collectors.toList());
    }


}
