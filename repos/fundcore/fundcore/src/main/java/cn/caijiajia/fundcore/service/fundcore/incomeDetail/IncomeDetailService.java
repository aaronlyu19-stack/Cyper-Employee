package cn.caijiajia.fundcore.service.fundcore.incomeDetail;

import cn.caijiajia.bankgateway.common.bo.IncomeNotifyResp;
import cn.caijiajia.bankgateway.common.resp.IncomeNotifyDetailResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface IncomeDetailService {

    List<IncomeNotifyDetailResp> getIncomeNotifyDetailResp(String bank,String bizSerial);
}
