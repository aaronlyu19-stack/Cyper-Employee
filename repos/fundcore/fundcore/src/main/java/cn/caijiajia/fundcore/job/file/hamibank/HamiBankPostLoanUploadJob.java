package cn.caijiajia.fundcore.job.file.hamibank;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2020-03-04.
 */
@Slf4j
@JobInfo(jobName = "hamiBankPostLoanUploadJob")
public class HamiBankPostLoanUploadJob extends AbstractHamiBankFileTransferJob {

    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;


    @Override
    public void executeInternal(String externalData) {
        List<String> item = Splitter.on(",").splitToList(externalData);
        // 判断是否有限制日期
        List<String> dateList = null;
        if (Strings.isNotEmpty(externalData) && item.size() > 1) {
            dateList = Splitter.on("|").splitToList(item.get(0));
        }
        List<String> bizs;
        if (item.size() > 1) {
            bizs = Splitter.on("|").splitToList(item.get(1));
        } else {
            bizs = Splitter.on("|").splitToList(item.get(0));
        }

        if (CollectionUtils.isNotEmpty(dateList)) {
            for (String dateStr : dateList) {
                Date date = DateUtils.stringToDate(dateStr, "yyyyMMdd");
                executeHandle(bizs, date);
            }
        } else {
            executeHandle(bizs, DateTime.now().plusDays(-1).toDate());
        }

    }

    private void executeHandle(List<String> bizs, Date startDt) {
        for (int i = 0; i < bizs.size(); i++) {
            // 获取当前job要生成的文件类型
            FileGenTypeEnum fileGenType = FileGenTypeEnum.getEnum(bizs.get(i));
            executeInternal(fileGenType, startDt);
        }
    }

    private void executeInternal(FileGenTypeEnum fileGenType, Date startDt) {
        try {
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            log.info("执行资方{}{}贷后{}文件上传", bank, DateUtils.dateToString(startDt, DateStyle.YYYY_MM_DD), fileGenType.getDesc());
            FileGenAndTransferFlowService service = fileGenAndTransferFactory.getSupportService(fileGenType);
            service.genAndTransfer(startDt, bank, fileGenType);
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.error("上传文件失败", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "上传文件失败");
        }
    }


    @Override
    protected FileGenTypeEnum getGenType() {
        return null;
    }
}
