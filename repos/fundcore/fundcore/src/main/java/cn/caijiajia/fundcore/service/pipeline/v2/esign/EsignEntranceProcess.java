package cn.caijiajia.fundcore.service.pipeline.v2.esign;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 征信签约
 *
 * @Author wangjingyuan
 * @Date 2019-06-20 11:49
 * @Version 1.0
 **/
@Slf4j
@Service
public class EsignEntranceProcess extends AutoNameProcess<LendTransBo> {


    private List<String> bankEnums = Lists.newArrayList(BankEnum.HTBANK.name(), BankEnum.SHTRUST.name());
    @Autowired
    private EsignHelperService esignHelperService;
    @Autowired
    private Configs configs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            String bank = lendTransBo.getBank();
            BizSupportEnum bankSupport = lendTransBo.getBizSupport();
            StatusEnum creditStatus = StatusEnum.INIT;
            if (bank.equals(BankEnum.CITICCFC.name())) {
                creditStatus = Optional.ofNullable(lendTransBo.getLendProcess().getCreditResult()).map(gcr -> Optional.ofNullable(gcr.getStatus()).orElse(StatusEnum.INIT)).orElse(StatusEnum.INIT);
            }
            String hbStatus = null;
            if (StringUtils.isNotBlank(lendTransBo.getStageOrderNo()) && bankEnums.contains(bank)) {

                hbStatus = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getStageOrderNo()).getHbStatus();
            }
            // 优先读取阶段合同，不存在则读取bank合同esignPushMQProcess
            EsignConfig.BankEsignMapping mappings = null;
            // 中信授信成功传协议
            if(bank.equals(BankEnum.CITICCFC.name()) && StatusEnum.SUCCESS.name().equals(creditStatus.name()) && BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())){
                mappings = esignHelperService.get(bank, "SUCCESS");
                List<String> interfaceIds = mappings.getInterfaceId();
                // 配置备份，以防止修改配置信息
                List<String> copyInterfaceIds = Lists.newArrayList(interfaceIds);
                lendTransBo.setESignInterfaceIds(copyInterfaceIds);
                return createSuccessProcessResult();
            }
            if ((StageOrderStatus.FAILED.name().equals(hbStatus) && bankEnums.contains(bank))) {
                mappings = esignHelperService.get(bank, "FAIL");
                List<String> interfaceIds = mappings.getInterfaceId();
                // 配置备份，以防止修改配置信息
                List<String> copyInterfaceIds = Lists.newArrayList(interfaceIds);
                lendTransBo.setESignInterfaceIds(copyInterfaceIds);
                return createSuccessProcessResult();
            } else {
                // 非修复协议则获取指定的内容，修复协议则获取资方所需的全部协议
                if (!lendTransBo.isFixEsignFlag()) {
                    mappings = esignHelperService.get(bank, bankSupport, lendTransBo.getLendForm().getAssetId(), lendTransBo.getGuaranteeModel());
                } else {
                    mappings = esignHelperService.get(bank, lendTransBo.getLendForm().getAssetId());
                }
            }
            List<String> interfaceIds = mappings.getInterfaceId();
            // 配置备份，以防止修改配置信息
            List<String> copyInterfaceIds = Lists.newArrayList(interfaceIds);
            lendTransBo.setESignInterfaceIds(copyInterfaceIds);
            ProcessResult checkLendIsSuccess = checkLendIsSuccess(lendTransBo);
            if (checkLendIsSuccess != null) {
                return checkLendIsSuccess;
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn(String.format("查询资方%s的ESign信息配置失败", DbKeyThreadlocalStore.getBankThreadLocal()), e);
            return createPausedProcessResult("查询ESign信息配置失败");
        }
    }

    /**
     * 检查如果当前借款已经成功，并且需要生成担保合同时，会先去查询核心订单分期是否成功，否则会阻塞在此，其余情况不阻塞
     */
    private ProcessResult checkLendIsSuccess(LendTransBo lendTransBo) {
        boolean lendIsSuccess = Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getLendResult)
                .map(QuotaHandleResult::getStatus).map(statusEnum -> StatusEnum.SUCCESS == statusEnum).orElse(false);
        Map<String, String> lendSuccessGenContractMap = configs.getLendSuccessGenContractMap();
        if (lendIsSuccess && MapUtils.isNotEmpty(lendSuccessGenContractMap) && lendSuccessGenContractMap.containsKey(lendTransBo.getBank()) && !Strings.isNullOrEmpty(lendTransBo.getLendForm().getStageOrderNo())) {
//            Map<String, String> map = new HashMap<>();
//            map.put(ORDER_NO, lendTransBo.getLendForm().getStageOrderNo());
//            StageOrdersResp loanOrdersInfo = loanClient.getLoanOrdersInfo(map);
//            boolean loanIsSuccess = false;
//            if (loanOrdersInfo != null && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList())) {
//                loanIsSuccess = Optional.ofNullable(loanOrdersInfo).map(StageOrdersResp::getOrdersInfoList)
//                        .map(ordersInfos -> ordersInfos.get(0)).map(ordersInfo -> LEND_STATUS_LIST.contains(ordersInfo.getLendStatus())).orElse(false);
//            }
            boolean loanIsSuccess = resourceMappingTool.getLoanStatus(lendTransBo.getLendForm().getStageOrderNo());
            return loanIsSuccess ? createSuccessProcessResult() : createPausedProcessResult("核心订单计划回灌未完成");
        }
        return null;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


}
