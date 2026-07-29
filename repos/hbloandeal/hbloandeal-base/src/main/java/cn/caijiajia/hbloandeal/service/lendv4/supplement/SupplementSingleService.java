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
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockDealService;
import cn.caijiajia.lendengine.common.constant.LendBlockSupplierEnum;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.lendfacade.common.constans.ExecutionItemType;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 贷中补件-单一补件服务类
 *
 * @author gyk
 * @date 2023/04/26 03:22 PM
 */
@Slf4j
@Service
public class SupplementSingleService {

    @Autowired
    private Configs configs;

    @Autowired
    private RiskBlockDealService riskBlockDealService;

    @Autowired
    private SupplementLoanService supplementLoanService;

    @Autowired
    private LoanSupplementManage loanSupplementManage;

    /**
     * 处理单一补件
     *
     * @param uid             用户编码
     * @param logBo           贷中补件日志表
     * @param supplementItems 补件列表
     * @param context         上下文信息
     * @param supplementInfo  贷中补件信息
     * @return 贷中补件返回
     */
    public TryLendV2Resp supplementSingle(String uid, SupplementLoanLogBo logBo, List<ExecutionItem> supplementItems, SupplementContext context, SupplementBlockInfo supplementInfo){
        log.info("贷中补件重构-处理单一补件-补件日志信息:{}", JSON.toJSONString(logBo));
        // 获取相关配置
        BlockSupplementInfoType blockSupplementInfoType = BlockSupplementInfoType.valueOf(supplementItems.get(0).getCode());
        SupplementInLoaningConfig inLoaningConfig = context.querySupplementInLoaningConfig(blockSupplementInfoType,
                context.getLoanSupplementItemTypeMap(), context.getSupplementInLoaningConfig());
        SupplementSingleConfig supplementSingleConfig = context.getSupplementJumpInfoConfig().getSupplementSingleInfo().get(blockSupplementInfoType);
        LoanSupplementItem loanSupplementItem = context.queryLoanSupplementItem(blockSupplementInfoType, context.getLoanSupplementItemTypeMap());
        boolean switchOn = inLoaningConfig != null && 1 == inLoaningConfig.getSupplementSwitch();
        if (BooleanUtils.isNotTrue(switchOn)){
            return null;
        }
        String type = supplementItems.get(0).getType();
        // 强补
        if (ExecutionItemType.FORCE.name().equals(type)){
            assert inLoaningConfig != null;
            // 根据补件类型构建补件记录信息
            riskBlockDealService.buildSupplementLoan(blockSupplementInfoType, logBo, supplementInfo, true, false);
            supplementLoanService.recordSupplementLoanInfo(logBo);
            return buildSingleSupplement(true,blockSupplementInfoType,logBo,supplementInfo,loanSupplementItem,supplementSingleConfig);
        }
        // 弱补
        if (ExecutionItemType.COMMON.name().equals(type)){
            SupplementUpperDegreeBo upperDegreeBo = loanSupplementManage.supplementUpperDegree(uid, inLoaningConfig, supplementInfo, logBo,blockSupplementInfoType);
            log.info("构建单一补件-弱补信息:补件项-{},补件信息-{}",blockSupplementInfoType,JSON.toJSONString(upperDegreeBo));
            if (upperDegreeBo.getHaveTimes()){
                assert inLoaningConfig != null;
                TryLendV2Resp resp = buildSingleSupplement(false, blockSupplementInfoType, logBo, supplementInfo, loanSupplementItem, supplementSingleConfig);
                resp.setSupplementSkipUpperLimit(upperDegreeBo.getSupplementSkipUpperLimit());
                return resp;
            }
        }
        return null;
    }

    /**
     * 构建单一补件对客信息
     *
     * @param force                   是否强制
     * @param blockSupplementInfoType 进件补件类型
     * @param logBo                   贷中补件日志表
     * @param supplementInfo          贷中补件信息
     * @param loanSupplementItem      前置补件类型
     * @param supplementSingleConfig  单一补件对客配置信息
     * @return 贷中补件返回
     */
    public TryLendV2Resp buildSingleSupplement(boolean force,BlockSupplementInfoType blockSupplementInfoType,SupplementLoanLogBo logBo,SupplementBlockInfo supplementInfo,LoanSupplementItem loanSupplementItem ,SupplementSingleConfig supplementSingleConfig){
        // 构建toast返回
        ToastInfo toastInfo = loanSupplementManage.buildSupplementToastInfo(force,loanSupplementItem,logBo,supplementSingleConfig,supplementInfo,true);
        return TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_TOAST_TOOLTIP)
                .toastInfo(toastInfo)
                .exitInterceptInfo(configs.getExitInterceptInfoMap().get(loanSupplementItem))
                .loanSupplementUniqueId(logBo.getLoanSupplementUniqueId())
                .loanLifeToken(logBo.getLoanLifeToken())
                .needSupplementItem(blockSupplementInfoType.name())
                .build();
    }
}
