package cn.caijiajia.fundcore.service.standard.afterloan;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.afterloan.AfterLoanFileBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.standard.FundStandardFileOperateFactory;
import cn.caijiajia.fundcore.job.file.standard.FundStandardFileOperateService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.util.DateStyle.YYYYMMDD;

/**
 * @desc ：贷后文件 执行器
 * @auth ：mickey
 * @date ：2023/2/3
 **/
@Slf4j
@Component
public class FundStandAfterLoanFileHandler {

    @Autowired
    private FundStandardFileOperateFactory fileOperateFactory;

    public void execute(AfterLoanFileBo afterLoanFileBo) {
        List<String> fileTypeList = afterLoanFileBo.getFileGenType();
        fileTypeList.stream().forEach(fileGenType -> {
            try {
                executeInternal(afterLoanFileBo, fileGenType);
            } catch (Exception e) {
                log.warn("资金标准化，贷后文件生成异常,{},{}", fileGenType, JSON.toJSONString(afterLoanFileBo), e);
            }
        });
    }

    private void executeInternal(AfterLoanFileBo afterLoanFileBo, String fileGenType) {
        try {
            // 获取当前job要生成的文件类型
            FileGenTypeEnum fileGenTypeEnum = FileGenTypeEnum.getEnum(fileGenType);

            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            FundStandardFileOperateService service = fileOperateFactory.getSupportService(bank);
            Date startDt;
            // job没有入参
            if (CollectionUtils.isEmpty(afterLoanFileBo.getExecDateList())) {
                startDt = DateTime.now().plusDays(-1).toDate();
                service.execute(startDt, bank, fileGenTypeEnum);
                return;
            }
            // 是否为时间区间的方式执行
            if (afterLoanFileBo.getIfSection() != null && afterLoanFileBo.getIfSection() == 1) {
                List<String> execDateList = afterLoanFileBo.getExecDateList();
                Date beginDate = DateUtils.stringToDate(execDateList.get(0), YYYYMMDD);
                Date endDate = DateUtils.stringToDate(execDateList.get(1), YYYYMMDD);
                while (beginDate.compareTo(endDate) <= 0) {
                    service.execute(beginDate, bank, fileGenTypeEnum);
                    beginDate = new DateTime(beginDate).plusDays(1).toDate();
                }
                return;
            }
            for (String execDate : afterLoanFileBo.getExecDateList()) {
                service.execute(DateUtils.stringToDate(execDate, YYYYMMDD), bank, fileGenTypeEnum);
            }

        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("标准化-文件生成传输失败", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "标准化-文件生成传输失败");
        }
    }

}
