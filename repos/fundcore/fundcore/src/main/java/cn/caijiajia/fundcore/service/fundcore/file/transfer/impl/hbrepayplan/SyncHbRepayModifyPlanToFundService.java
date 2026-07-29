package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.hbrepayplan;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 同步还呗分期计划给资方
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.HB_REPAYMODIFYPLAN)
public class SyncHbRepayModifyPlanToFundService extends AbstractSyncHbRepayPlanToFundService {


    /**
     * 从OSS上读取还款计划文件，并封装返回
     *
     * @param bank   资方
     * @param execDt 日期格式（YYYYMMDD）转换为字符串，标识批次号
     * @return
     */
    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        if (Strings.isNullOrEmpty(bank)) {
            log.warn("SyncHbModifyRepayPlanToFundService bank is null.");
            return null;
        }

        String batchNo;
        try {
            batchNo = DateUtils.dateToYYYYMMString(execDt, DateStyle.YYYYMMDD);
        } catch (Exception e) {
            batchNo = DateUtils.dateToYYYYMMString(new Date(), DateStyle.YYYYMMDD);
        }
        List<String> list = parseFile(bank, AbstractSyncHbRepayPlanToFundService.FILE_REPAY_TYPE, batchNo);
        return list;
    }


}
