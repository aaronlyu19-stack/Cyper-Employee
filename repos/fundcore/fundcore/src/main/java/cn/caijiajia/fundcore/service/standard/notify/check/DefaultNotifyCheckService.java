package cn.caijiajia.fundcore.service.standard.notify.check;

import cn.caijiajia.fundcore.service.standard.bo.NotifyCheckResultBo;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import org.springframework.stereotype.Component;

@Component
public class DefaultNotifyCheckService implements INotifyCheckService {

    @Override
    public NotifyCheckResultBo check(NotifyResultBo notifyResult) {
        return NotifyCheckResultBo.builder()
                .result(true)
                .build();
    }

    @Override
    public String getBank() {
        return "DEFAULT";
    }

}
