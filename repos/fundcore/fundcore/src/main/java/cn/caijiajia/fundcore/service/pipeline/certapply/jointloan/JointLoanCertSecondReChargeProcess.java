package cn.caijiajia.fundcore.service.pipeline.certapply.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.ContractRechargeReq;
import cn.caijiajia.contract.common.resp.ContractCreatedQueryResp;
import cn.caijiajia.contract.common.resp.ContractSnapshotResponse;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.contract.ContractSystemService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standcert.repository.CertDataRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static java.util.stream.Collectors.toMap;

/**
 * 联合贷二次回灌流程
 * 判断contractSignLog是否有init的记录，根据订单号 + contractName判断
 * 有则回灌，无则下一步，直接同步小贷
 * 百信无需回灌，直接同步小贷侧
 * 中原代偿凭证由于是资方生成，需回灌协议盖小贷章，后同步给小贷
 *
 *  回灌成功后的凭证，将路径更新到凭证表中,需要确认下是否需要回灌到资金的oss中
 *
 *
 * 下一步：fundStandardXdCreditSynFileProcess
 *
 * @author 黄士民
 * @date 2025/9/24 17:37
 */
@Slf4j
@Component
public class JointLoanCertSecondReChargeProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private ContractSignLogService contractSignLogService;

    @Autowired
    private ContractSystemService contractSystemService;

    @Autowired
    private CertDataRepository certDataRepository;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo bo) {

        return null;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}