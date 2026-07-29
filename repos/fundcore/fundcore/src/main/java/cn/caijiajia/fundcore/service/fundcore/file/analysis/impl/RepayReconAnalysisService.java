package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@FileGenType(value = FileGenTypeEnum.REPAYRECON)
public class RepayReconAnalysisService extends FileAnalysisService {
    @Override
    public String analysis(String bank, String orderPlusStageNo) {

        return orderPlusStageNo;
    }
}
