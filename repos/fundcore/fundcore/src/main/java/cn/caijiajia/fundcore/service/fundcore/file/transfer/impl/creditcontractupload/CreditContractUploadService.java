package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.creditcontractupload;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Set;

import static java.util.stream.Collectors.toSet;

/**
 * Created by huangshimin on 2020-02-11.
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.CREDITCONTRACTUPLOAD)
public class CreditContractUploadService extends FileGenAndTransferFlowService {

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        List<CreditInfo> creditInfos = creditInfoService.getCreditInfosByCreditAtAndCreditStatus(new DateTime(execDt).withTimeAtStartOfDay().toDate(), Lists.newArrayList(CreditStatusEnum.SUCCESS.toString(), CreditStatusEnum.DENIED.toString()));
        Set<String> creditApplyNos = creditInfos.stream().map(CreditInfo::getRsv1).collect(toSet());
        return Lists.newArrayList(creditApplyNos);
    }
}
