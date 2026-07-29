package cn.caijiajia.fundcore.service.fileprocessor;

import cn.caijiajia.bankgateway.common.constant.RecSummaryStatus;
import cn.caijiajia.fundcore.bo.fileprocessor.FileProcessContext;
import cn.caijiajia.fundrecon.bo.reconv2.FundReconSummaryBo;
import cn.caijiajia.fundrecon.domain.fundrecon.FundReconciliationSummary;
import cn.caijiajia.fundrecon.domain.fundrecon.FundReconciliationSummaryExample;
import cn.caijiajia.fundrecon.mapper.fundrecon.FundReconciliationSummaryMapper;
import cn.caijiajia.fundrecon.utils.UuidUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * @desc ：文件加工 记录处理器
 * @auth ：majc
 * @date ：2023/8/17
 **/
@Slf4j
@Component
public class FileProcessorRecordHandler {

    @Autowired
    private FundReconciliationSummaryMapper fundReconciliationSummaryMapper;

    public FundReconciliationSummary getBySummaryOrderDate(Date orderDate, String type, String bank) {
        FundReconciliationSummaryExample example = new FundReconciliationSummaryExample();
        example.createCriteria()
                .andSummaryOrderDateEqualTo(orderDate)
                .andTypeEqualTo(type)
                .andBankEqualTo(bank);
        List<FundReconciliationSummary> fundReconciliationSummaries = fundReconciliationSummaryMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(fundReconciliationSummaries)) {
            return null;
        }
        return fundReconciliationSummaries.get(0);
    }

    public Long saveSummary(FileProcessContext context) {
        FundReconciliationSummary fundReconciliationSummary = new FundReconciliationSummary();
        StringBuilder bizSerial = new StringBuilder();
        bizSerial.append(context.getFileType().name());
        bizSerial.append("$");
        bizSerial.append(UuidUtils.getUuid());
        fundReconciliationSummary.setBizSerial(bizSerial.toString());
        fundReconciliationSummary.setSummaryDate(new Date());
        fundReconciliationSummary.setSummaryOrderDate(context.getFileDate());
        fundReconciliationSummary.setStatus(RecSummaryStatus.INIT.name());
        fundReconciliationSummary.setBank(context.getBank());
        fundReconciliationSummary.setType(context.getFileType().name());
        fundReconciliationSummaryMapper.insertSelective(fundReconciliationSummary);
        return fundReconciliationSummary.getId();
    }

    public void updateSummaryStatus(Long id, RecSummaryStatus status) {
        FundReconciliationSummary fundReconciliationSummary = new FundReconciliationSummary();
        fundReconciliationSummary.setId(id);
        fundReconciliationSummary.setStatus(status.name());
        fundReconciliationSummaryMapper.updateByPrimaryKeySelective(fundReconciliationSummary);
    }

    public int updateSummaryStatus(Long summaryId,RecSummaryStatus from, RecSummaryStatus to) {

        FundReconciliationSummary changeSummary = new FundReconciliationSummary();
        changeSummary.setStatus(to.name());

        FundReconciliationSummaryExample example = new FundReconciliationSummaryExample();
        example.createCriteria().andIdEqualTo(summaryId).andStatusEqualTo(from.name());
        return fundReconciliationSummaryMapper.updateByExampleSelective(changeSummary, example);
    }

    public FundReconciliationSummary getById(Long summaryId) {
        return fundReconciliationSummaryMapper.selectByPrimaryKey(summaryId);
    }


    public Integer updateReconResult(FundReconSummaryBo fundReconSummaryBo) {
        FundReconciliationSummaryExample example = new FundReconciliationSummaryExample();
        example.createCriteria().andIdEqualTo(fundReconSummaryBo.getSummaryId()).andStatusEqualTo(RecSummaryStatus.ING.name());
        FundReconciliationSummary summary = bo2Summary(fundReconSummaryBo);
        return fundReconciliationSummaryMapper.updateByExampleSelective(summary, example);
    }

    public Integer updateSecondReconResult(FundReconSummaryBo fundReconSummaryBo) {
        FundReconciliationSummaryExample example = new FundReconciliationSummaryExample();
        example.createCriteria().andIdEqualTo(fundReconSummaryBo.getSummaryId()).andStatusEqualTo(RecSummaryStatus.DONE.name());
        FundReconciliationSummary summary = bo2Summary(fundReconSummaryBo);
        return fundReconciliationSummaryMapper.updateByExampleSelective(summary, example);
    }

    private FundReconciliationSummary bo2Summary(FundReconSummaryBo fundReconSummaryBo) {
        FundReconciliationSummary summary = new FundReconciliationSummary();
        BeanUtils.copyProperties(fundReconSummaryBo, summary);
        summary.setId(fundReconSummaryBo.getSummaryId());
        return summary;
    }

    public Integer updateBackReconResult(FundReconSummaryBo reconSummary) {
        FundReconciliationSummaryExample example = new FundReconciliationSummaryExample();
        example.createCriteria().andIdEqualTo(reconSummary.getSummaryId()).andStatusEqualTo(RecSummaryStatus.DONE.name());
        FundReconciliationSummary summary = bo2Summary(reconSummary);
        return fundReconciliationSummaryMapper.updateByExampleSelective(summary, example);
    }
}
