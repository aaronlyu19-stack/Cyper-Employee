package cn.caijiajia.fundcore.service.pipeline.certapply.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.certapply.AbstractStandCertApplyProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 待重启
 * @author 黄士民
 * @date 2025/6/11 21:41
 */
@Slf4j
public class FundStandJointLoanCertTransferProcess  extends AbstractStandCertApplyProcess {

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult execute(ProcessContext<FundCertApplyBo> processContext, FundCertApplyBo fundCertApplyBo) {




        return null;
    }
}
