package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ConfigsService;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.IQuotaHandleService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.esign.FundStandardContractObtainDataService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 放款取数
 * @author zengxiaojie
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_PREPARE)
public class FundStandardLendFetchDataProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Resource(name = "commonQuotaHandleService")
    private IQuotaHandleService quotaHandleService;

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private FundStandardContractObtainDataService fundStandardContractObtainDataService;

    @Autowired
    private ConfigsService configsService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            JSONObject dataJson = quotaHandleService.obtainDataByStrategy(lendTransBo);
            if (dataJson == null) {
                log.warn("放款体系化取数失败,bizSerial={}", lendTransBo.getLendForm().getBizSerial());
                return createPausedProcessResult("放款体系化取数失败");
            }

            if (lendTransBo.getDataJson() != null) {
                lendTransBo.getDataJson().putAll(dataJson);
            } else {
                lendTransBo.setDataJson(dataJson);
            }

            fundStandardContractObtainDataService.setLprResult(lendTransBo);


            // 如果是超放流程，不需要重新生成流水号
            if (!lendTransBo.isUltraOrderFixProcess()) {
                String applyNo;
                if (lendTransBo.getSparklingStrategyOutBo().getFundConfiguration() != null &&
                        lendTransBo.getSparklingStrategyOutBo().getFundConfiguration().isLoanApplyNoEqualsCreditApplyNo()) {
                    applyNo = lendTransBo.getCreditApplyNo();
                } else {
                    // 这一步是有些资方流程前生成了流水号，这边无需重新生成
                    // 目前应用于小贷FBP订单
                    String preGenLendApplyNo = lendTransBo.getLendProcess().getPreGenLendApplyNo();
                    if (StringUtils.isNotBlank(preGenLendApplyNo)) {
                        applyNo = preGenLendApplyNo;
                    } else {
                        // 生成放款流水号
                        // 资金包配置了放款流水号使用bizSerial, 则使用bizSerial, 目前小贷无担保使用
                        boolean useBizSerial = configsService.useBizSerialAsApplyNo(lendTransBo.getBank(), lendTransBo.getAssetId());
                        applyNo = useBizSerial ? lendTransBo.getBizSerial() : sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.LEND);

                    }

                }

                lendTransBo.getLendProcess().setApplyNo(applyNo);
            }


            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("放款体系化取数失败,bizSerial={}", lendTransBo.getLendForm().getBizSerial(), e);
            return createPausedProcessResult("放款体系化取数失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
