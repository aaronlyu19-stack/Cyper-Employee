package cn.caijiajia.repayengine.service.configuration.service.loantag;

import cn.caijiajia.repayengine.service.configuration.service.loantag.dto.LoanStagePlanTagConfig;
import cn.caijiajia.repayengine.service.configuration.service.loantag.util.LoanStagePlanTagUtils;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.LoanTagCalcExport;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

/**
 * @author liMingLiang
 * @date 2020/5/28
 */
@Service
public class LoanStagePlanTagService {

    @Autowired
    private Configs configs;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * @param tagSet       输入的标签集合
     * @param assetBankSet 输入的资方集合
     * @return 匹配到的配置
     */
    public Optional<LoanTagCalcExport> calcExport(Set<String> tagSet, Set<String> assetBankSet) {
        LoanStagePlanTagConfig config = configs.getLoanStagePlanTagConfig();
        return LoanStagePlanTagUtils.doCalcExport(config, tagSet, assetBankSet).map(item -> modelMapper.map(item, LoanTagCalcExport.class));
    }
}
