package cn.caijiajia.fundcore.service.job;

import cn.caijiajia.fundcore.bo.fundcorebo.CommonContractAndImageBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.domain.StageOrder;
import org.springframework.stereotype.Service;

/**
 * 默认补充协议上传服务
 *
 * @author huchen
 * @date 2025/08/11
 */
@Service
public class DefaultSupplementalProtocolUploadService implements ISupplementalProtocolUploadService {
    @Override
    public void processParam(LendProcessParam lendProcessParam, StageOrder stageOrder, CommonContractAndImageBo commonContractAndImageBo) {

    }

    @Override
    public String getName() {
        return "DEFAULT";
    }
}
