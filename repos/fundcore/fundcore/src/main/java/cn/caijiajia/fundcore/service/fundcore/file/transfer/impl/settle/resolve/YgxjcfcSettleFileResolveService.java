package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.settle.resolve;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2021-06-04.
 */
@Slf4j
@Service
@SupportBank(BankEnum.YGXJCFC)
public class YgxjcfcSettleFileResolveService implements ISettleFileResolveService {

    @Autowired
    private SettleCertService settleCertService;

    @Override
    public List<String> getStageOrder(Date execDt) {
        List<SettleCert> settleCerts = settleCertService.queryCertByResultAndApplyTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(), new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().toDate(), StatusEnum.PROCESS.name());
        log.info("结清证明明细:{}", JSONObject.toJSONString(settleCerts));
        return settleCerts.stream().map(SettleCert::getStageOrderNo).collect(Collectors.toList());
    }
}
