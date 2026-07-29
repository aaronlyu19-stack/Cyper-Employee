package cn.caijiajia.lendengine.service.lend.v4.service;

import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.ExecutionItemTypeV2;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.constant.LendBlockSupplierEnum;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.service.bankbizblock.BankBizBlockV4Service;
import cn.caijiajia.lendengine.service.lend.v4.service.probizblock.ProductBizBlockV4Service;
import cn.caijiajia.lendengine.service.lend.v4.service.riskbizblock.RiskBizBlockV4Service;
import cn.caijiajia.lendengine.service.repository.lendexecutionitem.LendExecutionItemV4Repository;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutorCompletionService;
import java.util.stream.Collectors;

/**
 * 借款阻断补件业务处理类
 * create by fuxiaofei
 * at 2022/4/2 2:17 下午
 *
 * @author fuxiaofei
 */
@Slf4j
@Service
public class LendBizBlockService {

    @Autowired
    private RiskBizBlockV4Service riskBizBlockV4Service;

    @Autowired
    private BankBizBlockV4Service bankBizBlockV4Service;

    @Autowired
    private LendExecutionItemV4Repository lendExecutionItemV4Repository;

    @Autowired
    private FacadeFundConfigClient facadeFundConfigClient;

    @Autowired
    private ProductBizBlockV4Service productBizBlockV4Service;

    @Autowired
    @Qualifier("asyncSaveMatchLogThreadPoolExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private LoanMapService loanMapService;

    /**
     * 后置补件：
     * 资方/风险 阻断补件接口调用，并对结果进行合并去重
     *
     * @param lendApplyInput 借款提交数据
     * @return 借款提交时的阻断补件信息
     */
    public LendRiskBlockOutputForLendSubmit bizBlockForLendSubmit(LendApplyInput lendApplyInput) {
        // 前置：设置轻/重资产
        // 预借款设置为重资产
        UserAccTypeCode userAccTypeCode;
        if (LendTypeCode.isPreLoan(lendApplyInput.getLendType())) {
            userAccTypeCode = UserAccTypeCode.HEAVY_ASSET;
        } else if (LendTypeCode.isLightPreLoan(lendApplyInput.getLendType())) {
            userAccTypeCode = UserAccTypeCode.LIGHT_ASSET;
        } else {
            userAccTypeCode = facadeFundConfigClient.userAccTypeCode(lendApplyInput.getAssetBank());
        }
        lendApplyInput.setUserAccTypeCode(userAccTypeCode);

        CompletionService<LendRiskBlockOutputForLendSubmit> completionService = new ExecutorCompletionService(threadPoolTaskExecutor);
        // 1) 调用风险阻断 + 补件(轻资产通过开关判断是否调用风控)
        completionService.submit(() -> {
            LendRiskBlockOutputForLendSubmit riskBlock = riskBizBlockV4Service.riskBizBlockForLendSubmit(lendApplyInput);
            loanMapService.bizBlockForLendSubmit(lendApplyInput.getUid(), lendApplyInput.getBizSerial(), null, LoanServiceMapLeSceneEnum.LEND_SUBMIT_BLOCK_RISK.getCode());
            if (riskBlock != null && CollectionUtils.isNotEmpty(riskBlock.getExecutionItemV2List())) {
                riskBlock.getExecutionItemV2List().forEach(x -> {
                    x.setSupplier(LendBlockSupplierEnum.RISK.name());
                });
            }
            return riskBlock;
        });
        // 2) 轻资产调用资方阻断 + 补件
        completionService.submit(() -> {
            LendRiskBlockOutputForLendSubmit output = bankBizBlockV4Service.bankBizBlockForLendSubmit(lendApplyInput);
            loanMapService.bizBlockForLendSubmit(lendApplyInput.getUid(), lendApplyInput.getBizSerial(), null, LoanServiceMapLeSceneEnum.LEND_SUBMIT_BLOCK_FUND.getCode());
            return output;
        });
        // 3) 产品补件
        completionService.submit(() -> {
            LendRiskBlockOutputForLendSubmit output = productBizBlockV4Service.doProductBlockSupplementForSubmit(lendApplyInput);
            loanMapService.bizBlockForLendSubmit(lendApplyInput.getUid(), lendApplyInput.getBizSerial(), null, LoanServiceMapLeSceneEnum.LEND_SUBMIT_BLOCK_PRODUCT.getCode());
            return output;
        });
        List<LendRiskBlockOutputForLendSubmit> lendSubmits = new ArrayList<>(3);
        for (int i = 0; i < 3; i++) {
            try {
                lendSubmits.add(completionService.take().get());
            } catch (Exception e) {
                LELog.warn(log, e, () -> LogPayLoad.of("补件执行异常", lendApplyInput));
            }
        }
        // 4) 数据去重，并筛除不支持补件项，组装保存
        LendRiskBlockOutputForLendSubmit lendBlockOutput = mergeExcludeAndAssembleBlockOutputSubmit(lendSubmits);
        if (lendBlockOutput != null) {
            filterNotSupportSupplement(lendBlockOutput);
            lendExecutionItemV4Repository.saveExecutionItemForLendSubmit(lendBlockOutput, lendApplyInput);
        }
        return lendBlockOutput;
    }

    /**
     * 合并、筛除不支持补件项，并组装阻断信息
     *
     * @param blocks 阻断信息
     * @return 合并后的阻断信息
     */
    private LendRiskBlockOutputForLendSubmit mergeExcludeAndAssembleBlockOutputSubmit(List<LendRiskBlockOutputForLendSubmit> blocks) {
        LendRiskBlockOutputForLendSubmit result = new LendRiskBlockOutputForLendSubmit();
        result.setRiskBlockType(LendRiskBlockType.PASS);
        if (CollectionUtils.isEmpty(blocks)) {
            return result;
        }
        Map<String, ExecutionItemV2> supplementMap = new HashMap<>();
        for (LendRiskBlockOutputForLendSubmit block : blocks) {
            if (block == null) {
                continue;
            }
            // 1. 处理阻断信息
            if (block.getRiskBlockType() == LendRiskBlockType.BLOCK) {
                result.setRiskBlockType(LendRiskBlockType.BLOCK);
                result.setRiskRespCode(block.getRiskRespCode());
            }
            // 2. 处理补件信息
            List<ExecutionItemV2> itemV2List = block.fetchExecutionItemV2List();
            itemV2List.forEach(s -> supplementMap.compute(s.getCode(), (k, oldV) -> {
                // 1) 如果原来就是强制类型的补件项，直接continue
                if (oldV == null || !ExecutionItemTypeV2.FORCE.name().equals(oldV.getType())) {
                    return s;
                }
                return oldV;
            }));
            // 3. 处理阻断信息
            if (Boolean.TRUE.equals(block.getFused())) {
                result.setFused(true);
                result.setDesc(block.getDesc());
            }

        }
        // 补件信息填充
        result.setExecutionItemV2List(new ArrayList<>(supplementMap.values()));
        return result;
    }

    /**
     * 合并、筛除不支持补件项，并组装阻断信息
     *
     * @param blocks 阻断信息
     * @return 合并后的阻断信息
     */
    public LendRiskBlockOutputForLendMatch mergeExcludeAndAssembleBlockOutput(List<LendRiskBlockOutputForLendMatch> blocks) {
        LendRiskBlockOutputForLendMatch result = new LendRiskBlockOutputForLendMatch();
        result.setRiskBlockType(LendRiskBlockType.PASS);
        if (CollectionUtils.isEmpty(blocks)) {
            return result;
        }
        Map<String, ExecutionItemV2> supplementMap = new HashMap<>();
        for (LendRiskBlockOutputForLendMatch block : blocks) {
            if (block == null) {
                continue;
            }
            // 1. 处理阻断信息
            if (block.getRiskBlockType() == LendRiskBlockType.BLOCK) {
                result.setRiskBlockType(LendRiskBlockType.BLOCK);
                result.setRiskRespCode(block.getRiskRespCode());
            }
            // 2. 处理补件信息
            List<ExecutionItemV2> itemV2List = block.fetchExecutionItemV2List();
            itemV2List.forEach(s -> supplementMap.compute(s.getCode(), (k, oldV) -> {
                // 1) 如果原来就是强制类型的补件项，直接continue
                if (oldV == null || !ExecutionItemTypeV2.FORCE.name().equals(oldV.getType())) {
                    return s;
                }
                return oldV;
            }));
            // 3. 处理阻断信息
            if (Boolean.TRUE.equals(block.getFused())) {
                result.setFused(true);
                result.setDesc(block.getDesc());
            }
            // 4. 处理其他信息
            if (block.getRbDays() != null) {
                result.setRbDays(block.getRbDays());
            }
            if (block.getRbEdDays() != null) {
                result.setRbEdDays(block.getRbEdDays());
            }
            if (StringUtils.isNotBlank(block.getRbDeregulationDate())) {
                result.setRbDeregulationDate(block.getRbDeregulationDate());
            }
        }
        // 补件信息填充
        result.setExecutionItemV2List(new ArrayList<>(supplementMap.values()));
        return result;
    }

    /**
     * 不支持的补件项筛除
     *
     * @param lendBlockOutput
     */
    public void filterNotSupportSupplement(LendRiskBlockOutputForLendSubmit lendBlockOutput) {
        if (lendBlockOutput != null && CollectionUtils.isNotEmpty(lendBlockOutput.getExecutionItemV2List())) {
            List<ExecutionItemV2> itemV2s = lendBlockOutput.getExecutionItemV2List().stream().filter(x -> {
                boolean isSupport = BlockSupplementInfoType.fromName(x.getCode()) != null;
                if (!isSupport) {
                    // 记录warn日志
                    LELog.warn(log, null, () -> "贷中补件有不支持补件项。补件项编码:" + x.getCode() + ",补件项来源:" + x.getSupplier());
                }
                return isSupport;
            }).collect(Collectors.toList());
            lendBlockOutput.setExecutionItemV2List(itemV2s);
        }
    }

}
