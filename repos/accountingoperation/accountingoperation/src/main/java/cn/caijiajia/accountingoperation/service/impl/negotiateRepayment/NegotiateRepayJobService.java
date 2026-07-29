package cn.caijiajia.accountingoperation.service.impl.negotiateRepayment;

import cn.caijiajia.accountingoperation.bo.ExternalData;
import cn.caijiajia.accountingoperation.common.constants.NegotiateFlowStatusEnum;
import cn.caijiajia.accountingoperation.constant.NegotiateConstants;
import cn.caijiajia.accountingoperation.domain.AccountNegotiateFlow;
import cn.caijiajia.accountingoperation.repository.negotiateRepayRepository.NegotiateRepayRepository;
import com.google.gson.Gson;
import de.danielbechler.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;


/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/28 17:47
 */
@Service
@Slf4j
public class NegotiateRepayJobService {

    @Resource
    private NegotiateRepayRepository negotiateRepayRepository;
    @Resource
    private NegotiateRepayServiceImpl negotiateRepayService;

    public void negotiateRepayAutoCancel(String externalData) {
        ExternalData data = new ExternalData();
        if (StringUtils.isNotBlank(externalData)) {
            data = new Gson().fromJson(externalData, ExternalData.class);
        }
        Integer limit = Objects.nonNull(data.getLimit()) ? data.getLimit() : NegotiateConstants.CANCEL_LIMIT;
        Long startId = NegotiateConstants.CANCEL_START_ID;
        Integer successCount = 0;
        Integer failCount = 0;
        Integer total = 0;

        while (true) {
            List<AccountNegotiateFlow> records = negotiateRepayRepository.queryByStatus(NegotiateFlowStatusEnum.APPLIED, limit, startId);
            if (Collections.isEmpty(records)) {
                log.info("批量取消协商还款申请结束,总数{},成功数{}, 失败数{}",total, successCount, failCount);
                break;
            }
            int size = records.size();
            startId = records.get(size-1).getId();
            total += size;
            for (AccountNegotiateFlow record : records) {
                if (negotiateRepayService.negotiateCancel(record.getBizSerial())) {
                    successCount++;
                }else {
                    failCount++;
                }
            }

        }
        
    }



}
