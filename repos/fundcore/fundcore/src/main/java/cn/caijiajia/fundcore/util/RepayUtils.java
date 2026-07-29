package cn.caijiajia.fundcore.util;


import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RepayUtils {
    @Autowired
    private TransLogService transLogService;

    public void repayFile(String bizSerial, String remark, Boolean forceUpdate) {
        TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
        TransLog updateTransLog = new TransLog();
        updateTransLog.setResult(TransResultStatus.FAILED.toString());
        updateTransLog.setMessage(StringUtils.defaultIfBlank(forceUpdate ? remark : transLog.getMessage(), remark));
        transLogService.updateTransLogByBizSerial(updateTransLog, bizSerial);
    }
}
