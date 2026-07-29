package cn.caijiajia.fundcore.job.fix.contract;

import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.fix.contract.Dto.RepayFileSupplementDTO;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author huchen
 */
@Slf4j
@JobInfo(jobName = "fundStandardRepayFileSupplementJob")
public class FundStandardRepayFileSupplementJob extends FundcoreJobExecutor {

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private TransLogService transLogService;

    private static final String BIZ_KEY = "PF-fundaccount-fundcore_repay_standard_info_upload";

    private static final String SYMBOL = "#";

    @Override
    public void executeInternal(String externalData) {
        if (externalData.contains(SYMBOL)) {
            List<String> serialNoList = Splitter.on(SYMBOL).splitToList(externalData);
            TransLogExample example = new TransLogExample();
            example.createCriteria().andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                    .andSerialNoIn(serialNoList);
            List<TransLog> transLogs = transLogService.selectTransLogsWithBlobs(example);
            List<RepayTransBo> repayTransBos = transLogs.stream().map(transLog -> {
                String bizSerial = UUID.randomUUID().toString();
                RepayResult repayResult = JSON.parseObject(transLog.getRespInfo(), RepayResult.class);
                return RepayTransBo.builder()
                        .orderNo(transLog.getStageOrderNo())
                        .bizSerial(bizSerial)
                        .bank(transLog.getBank())
                        .bizSupport(BizSupportEnum.REPAY)
                        .repayApplyNo(transLog.getSerialNo())
                        .syncContractNoApplyNo(repayResult.getSyncContractNoApplyNo())
                        .repayStartTime(transLog.getCreatedAt())
                        .uid(transLog.getUid())
                        .build();
            }).collect(Collectors.toList());
            for (RepayTransBo repayTransBo : repayTransBos) {
                bizFlowFactory.createBizFlow(BIZ_KEY, repayTransBo.getBizSerial(), Maps.newHashMap(), repayTransBo);
            }
        } else {
            List<RepayFileSupplementDTO> repayFileSupplementDTOList = JSON.parseObject(externalData, new TypeReference<List<RepayFileSupplementDTO>>() {
            });
            log.info("补传文件开始-补传列表:{}",repayFileSupplementDTOList);
            repayFileSupplementDTOList.forEach(repayFileSupplementDTO -> {
                String bizSerial = UUID.randomUUID().toString();
                RepayTransBo repayTransBo = RepayTransBo.builder()
                        .bizSerial(bizSerial)
                        .orderNo(repayFileSupplementDTO.getOrderNo())
                        .bank(repayFileSupplementDTO.getBank())
                        .bizSupport(repayFileSupplementDTO.getBizSupport())
                        .repayApplyNo(repayFileSupplementDTO.getRepayApplyNo())
                        .syncContractNoApplyNo(repayFileSupplementDTO.getSyncContractNoApplyNo())
                        .repayStartTime(repayFileSupplementDTO.getApplyDate())
                        .uid(repayFileSupplementDTO.getUid())
                        .build();
                log.info("补传文件流水号{}-补传对象:{}",bizSerial,repayTransBo);
                bizFlowFactory.createBizFlow(BIZ_KEY, bizSerial, Maps.newHashMap(), repayTransBo);
            });

        }
    }
}
