package cn.caijiajia.fundcore.service.pipeline.v2.esign.second;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ContractParam;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractParamService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ESignRechargeService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * esign二次回签
 *
 * @Author wangjingyuan
 * @Date 2019-06-26 11:33
 * @Version 1.0
 **/
@Slf4j
@Service
public class EsignSecondPushMQProcess extends AutoNameProcess<FileTransferBo> {

    private static final int NUM_PER_PAGE = 200;

    @Autowired
    private ESignRechargeService eSignRechargeService;
    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private ContractParamService contractParamService;
    @Autowired
    private ContractTransitService contractTransitService;

    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo esignRechargeBo) {
        // 当前页码
        int curPage = esignRechargeBo.getCurPage() == 0 ? 1 : esignRechargeBo.getCurPage();
        try {
            String bank = esignRechargeBo.getBank();
            Date execDate = esignRechargeBo.getExecDate();
            Tuple<Boolean, List<String>> orderNoTuple = fileGenAndTransferFactory.getSupportService(FileGenTypeEnum.CONTRACTRECHARGE)
                    .getGenInfos(bank, execDate, curPage, NUM_PER_PAGE);
            List<String> orderNos = orderNoTuple.getRight();
            if(contractTransitService.contractMigrateFundSwitch(bank)){
                orderNos = filterStageOrderNos(orderNos);
            }
            // 根据分页来判断是否继续
            if (orderNos != null && orderNos.size() > 0) {
                int numCurPage = orderNos.size();
                long successNm = orderNos.stream().filter(orderNo -> {
                    boolean isRechargeOk = eSignRechargeService.recharge(orderNo, esignRechargeBo.getBank(), esignRechargeBo.getExecDate());
                    return isRechargeOk;
                }).count();
                Integer retryTime = Optional.ofNullable(configs.getClaimDays()).map(map -> Integer.parseInt(map.getOrDefault(context.getBizKey(), 100).toString())).orElse(100);

                Integer executionHandledTimes =context.getBizKey().startsWith("PF") ? bfFlowService.getExecutionHandledTimes(getName(), context.getFacts()) : context.getProcessInfo().getHandledTimes();

                if (numCurPage != successNm && executionHandledTimes < retryTime) {
                    return createPausedProcessResult(String.format("第%s页传输未完成，等待重试", curPage));
                }
            }

            // true则为最后查询页
            if (orderNoTuple.getLeft()) {
                context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.NO);
            } else {
                // 当前页处理完成，查询下一页
                esignRechargeBo.setCurPage(curPage + 1);
                context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.YES);
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("生成文件内容失败", e);
            return createPausedProcessResult("生成文件内容失败");
        }
    }

    private List<String> filterStageOrderNos(List<String> orderNos){
        if(CollectionUtils.isEmpty(orderNos)){
            return null;
        }
        List<ContractParam> contractParams = contractParamService.queryContractParamByStageOrderNos(orderNos);
        if(CollectionUtils.isEmpty(contractParams)){
            return orderNos;
        }else{
            List<String> filterOrders  = orderNos.stream().filter(e->{
                for(ContractParam contractParam : contractParams){
                   if(contractParam.getStageOrderNo().equals(e)){
                       return false;
                   }
                }
                return true;
            }).collect(Collectors.toList());
            return filterOrders;
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
