package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.domain.ReconContractDiffInfo;
import cn.caijiajia.fundcore.domain.ReconContractDiffInfoExample;
import cn.caijiajia.fundcore.mapper.ReconContractDiffInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ReconContractDiffInfoService extends BaseDbService {

    @Autowired
    private ReconContractDiffInfoMapper reconContractDiffInfoMapper;

    public void insertOrUpdateReconContractDiffInfo(ReconContractDiffInfo reconContractDiffInfo) {

        ReconContractDiffInfoExample example = new ReconContractDiffInfoExample();
        initReconContractDiffInfoExampleCriteria().apply(example).andStageOrderNoEqualTo(reconContractDiffInfo.getStageOrderNo())
                .andFundEqualTo(reconContractDiffInfo.getFund())
                .andTemplateCodeEqualTo(reconContractDiffInfo.getTemplateCode())
                .andFieldNameEqualTo(reconContractDiffInfo.getFieldName());
        List<ReconContractDiffInfo> infos = this.reconContractDiffInfoMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(infos)) {
            this.reconContractDiffInfoMapper.insertSelective(reconContractDiffInfo);
            return;
        }
        reconContractDiffInfo.setId(infos.get(0).getId());
        this.reconContractDiffInfoMapper.updateByPrimaryKeySelective(reconContractDiffInfo);
    }


}
