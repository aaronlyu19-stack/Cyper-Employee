package cn.caijiajia.hbloandeal.service.lendv4.supplement;

import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.LoanSupplementItem;
import cn.caijiajia.hbloandeal.bo.SupplementInLoaningConfig;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementContext;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementSingleConfig;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementUpperDegreeBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementLoanLogBo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v4.ToastInfo;
import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockDealService;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 贷中补件管理类
 *
 * @author gyk
 * @date 2023/04/23 03:51 PM
 */
@Slf4j
@Service
public class LoanSupplementManage {

    @Autowired
    private Configs configs;

    @Autowired
    private RiskBlockDealService riskBlockDealService;

    @Autowired
    private SupplementLoanService supplementLoanService;

    @Autowired
    private SupplementContactService contactService;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private SupplementListService supplementListService;

    @Autowired
    private SupplementSingleService supplementSingleService;


    /**
     * 开始处理构建贷中补件返回
     *
     * @param uid            用户编码
     * @param logBo          贷中补件日志表
     * @param supplementInfo 贷中补件信息
     * @return
     */
    public TryLendV2Resp dealLoanSupplement(String uid, SupplementLoanLogBo logBo, SupplementBlockInfo supplementInfo) {
        if (null == supplementInfo || CollectionUtils.isEmpty(supplementInfo.getSupplementItems())) {
            return null;
        }
        // 上下文中组装confPlus配置信息
        SupplementContext supplementContext = SupplementContext.builder()
                .supplementInLoaningConfig(configs.getSupplementInLoaningConfig())
                .supplementJumpInfoConfig(configs.getSupplementJumpInfoConfig())
                .loanSupplementItemTypeMap(configs.getLoanSupplementItemTypeMap())
                .supplementListPageConfig(configs.getSupplementListPageConfig())
                .exitInterceptInfoMap(configs.getExitInterceptInfoMap())
                .listSupplementItemMap(configs.getListSupplementItemMap())
                .build();
        // 通讯录补件处理
        TryLendV2Resp contactResp = contactService.supplementContact(uid, supplementContext, logBo, supplementInfo);
        if (null != contactResp) {
            if (TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT.equals(contactResp.getNextStep())) {
                return contactResp;
            } else if (TryLendV2NextStep.NEXT_STEP_LEND_LOGIC.equals(contactResp.getNextStep())) {
                return null;
            }
        }
        // 通用补件处理
        List<ExecutionItem> supplementItems = supplementInfo.getSupplementItems();
        if (supplementItems.size() == 1) {
            return supplementSingleService.supplementSingle(uid, logBo, supplementItems, supplementContext, supplementInfo);
        } else {
            return supplementListService.supplementList(uid, supplementContext, logBo, supplementInfo);
        }
    }

    /**
     * 获取对应补件跳转链接
     *
     * @param supplementSingleConfig 单一补件对客配置信息
     * @param loanLifeToken          借款生命周期
     * @return 配置里的跳转链接
     */
    private String queryJumpUrl(SupplementSingleConfig supplementSingleConfig, String loanLifeToken) {
        if (BooleanUtils.isNotTrue(lendV2CacheService.getH5LendBlockPostSign(loanLifeToken))) {
            return supplementSingleConfig.getUrl();
        }
        return supplementSingleConfig.getH5Url();
    }

    /**
     * 构建加工参数-对应的补件跳转链接
     *
     * @param force                  是否是强补
     * @param supplementInfo         贷中补件信息
     * @param logBo                  贷中补件日志表
     * @param supplementSingleConfig 单一补件对客配置信息
     * @param supplementInfo         贷中补件信息
     * @return toast对客信息
     */
    public ToastInfo buildSupplementToastInfo(Boolean force, LoanSupplementItem loanSupplementItem, SupplementLoanLogBo logBo, SupplementSingleConfig supplementSingleConfig, SupplementBlockInfo supplementInfo, boolean isSingle) {
        ToastInfo toastInfo = ToastInfo.builder()
                .force(force)
                .message(supplementSingleConfig.getMessage())
                .trackName(supplementSingleConfig.getTrackName())
                .build();

        // 跳转链接拼接参数
        if (isSingle) {
            String jumpUrl = riskBlockDealService.getExtraSupplementInfo(loanSupplementItem, logBo.getLoanSupplementUniqueId(), queryJumpUrl(supplementSingleConfig, supplementInfo.getLoanLifeToken()), supplementInfo, !force, true);
            toastInfo.setUrl(jumpUrl);
        }
        return toastInfo;
    }

    /**
     * 弱补流程-是否需要补件
     *
     * @param uid                     用户编码
     * @param inLoaningConfig         每个补件项的灰度，频率配置
     * @param supplementInfo          LE返回的贷中补件信息
     * @param logBo                   贷中补件日志表
     * @param blockSupplementInfoType 风险系统补件项枚举
     * @return 是否需要补件
     */
    public SupplementUpperDegreeBo supplementUpperDegree(String uid, SupplementInLoaningConfig inLoaningConfig, SupplementBlockInfo supplementInfo, SupplementLoanLogBo logBo, BlockSupplementInfoType blockSupplementInfoType) {
        SupplementUpperDegreeBo supplementUpperDegreeBo = riskBlockDealService.haveTimeInOptionItems(uid, inLoaningConfig,logBo);
        // 【可选】补件项补件次数未达上限
        if (Boolean.TRUE.equals(supplementUpperDegreeBo.getHaveTimes())) {
            Boolean isOptionalSupplement = supplementInfo.getIsOptionalSupplement();
            log.info("贷中补件可选弹框标识:{}", isOptionalSupplement);
            if (isOptionalSupplement != null && isOptionalSupplement) {
                //【可选】且【尝试次数】达上限，记录为 无需补件、默认跳过
                riskBlockDealService.buildSupplementLoan(blockSupplementInfoType, logBo, supplementInfo, false, false);
                supplementLoanService.recordSupplementLoanInfo(logBo);
                return SupplementUpperDegreeBo.builder().haveTimes(false).supplementSkipUpperLimit(supplementUpperDegreeBo.getSupplementSkipUpperLimit()).build();
            }
            riskBlockDealService.buildSupplementLoan(blockSupplementInfoType, logBo, supplementInfo, false, true);
            supplementLoanService.recordSupplementLoanInfo(logBo);
            return SupplementUpperDegreeBo.builder().haveTimes(true).supplementSkipUpperLimit(supplementUpperDegreeBo.getSupplementSkipUpperLimit()).build();
        }
        //【可选】且【尝试次数】达上限，记录为 无需补件、默认跳过
        riskBlockDealService.buildSupplementLoan(blockSupplementInfoType, logBo, supplementInfo, false, false);
        supplementLoanService.recordSupplementLoanInfo(logBo);
        return SupplementUpperDegreeBo.builder().haveTimes(false).supplementSkipUpperLimit(supplementUpperDegreeBo.getSupplementSkipUpperLimit()).build();
    }


    /**
     * 弱补流程-是否需要补件（补件列表）
     *
     * @param uid             用户编码
     * @param inLoaningConfig 每个补件项的灰度，频率配置
     * @return 是否需要补件
     */
    public SupplementUpperDegreeBo supplementUpperDegreeForList(String uid, SupplementInLoaningConfig inLoaningConfig, SupplementLoanLogBo logBo) {
        SupplementUpperDegreeBo supplementUpperDegreeBo = riskBlockDealService.haveTimeInOptionItems(uid, inLoaningConfig, logBo);
        // 【可选】补件项补件次数未达上限
        if (Boolean.TRUE.equals(supplementUpperDegreeBo.getHaveTimes())) {
            return SupplementUpperDegreeBo.builder().haveTimes(true).supplementSkipUpperLimit(supplementUpperDegreeBo.getSupplementSkipUpperLimit()).build();
        }
        return SupplementUpperDegreeBo.builder().haveTimes(false).supplementSkipUpperLimit(supplementUpperDegreeBo.getSupplementSkipUpperLimit()).build();
    }
}
