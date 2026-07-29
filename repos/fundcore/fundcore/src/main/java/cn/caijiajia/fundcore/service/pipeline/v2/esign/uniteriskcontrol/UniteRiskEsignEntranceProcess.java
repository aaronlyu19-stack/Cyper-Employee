package cn.caijiajia.fundcore.service.pipeline.v2.esign.uniteriskcontrol;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.config.UniteRiskControlExtParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 联合风控征信签约
 *
 * @Author wangjingyuan
 * @Date 2019-06-20 11:49
 * @Version 1.0
 **/
@Slf4j
@Service
public class UniteRiskEsignEntranceProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            String bank = lendTransBo.getBank();
            // 优先读取阶段合同，不存在则读取bank合同esignPushMQProcess
            EsignConfig.BankEsignMapping mappings = new EsignConfig.BankEsignMapping();
            List<String> esignInterfaces = configs.getUniteRiskControlExtParam().get(bank).getEsignFilegwInterfaces().stream()
                    .map(UniteRiskControlExtParam.EsignMappingFilegw::getEsignInterfaceId)
                    .collect(Collectors.toList());
            mappings.setBank(bank);
            mappings.setInterfaceId(esignInterfaces);

            List<String> interfaceIds = mappings.getInterfaceId();
            // 配置备份，以防止修改配置信息
            List<String> copyInterfaceIds = Lists.newArrayList(interfaceIds);
            lendTransBo.setESignInterfaceIds(copyInterfaceIds);

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("查询ESign信息配置失败", e);
            return createPausedProcessResult("查询ESign信息配置失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
