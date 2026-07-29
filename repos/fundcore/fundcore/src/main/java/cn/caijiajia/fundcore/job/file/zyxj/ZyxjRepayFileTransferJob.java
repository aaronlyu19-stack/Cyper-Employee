package cn.caijiajia.fundcore.job.file.zyxj;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.WaitWithholdGenAndTransferService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Slf4j
@JobInfo(jobName = "zyxjRepayFileTransferJob")
public class ZyxjRepayFileTransferJob extends AbstractZyxjTrustFileTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.WAITWITHHOLDFILE;
    }
    @Autowired
    private WaitWithholdGenAndTransferService waitWithholdGenAndTransferService;

    /**
     * 执行业务处理逻辑
     *
     * @param externalData
     * @return
     */
    @Override
    public void executeInternal(String externalData) {
        try {
            // 获取当前job要生成的文件类型
            FileGenTypeEnum fileGenType = getGenType();

            // 判断是否有限制日期
            Date startDt;
            if (Strings.isNotEmpty(externalData)) {
                startDt = new DateTime(DateUtils.stringToDate(externalData, "yyyyMMdd")).plusDays(-1).toDate();
            } else {
                startDt = DateTime.now().plusDays(-1).toDate();
            }

            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            waitWithholdGenAndTransferService.genAndTransfer(startDt, bank, fileGenType);
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("上传文件失败", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, ErrorResponse.CONTRACT_UPLOAD_ERR_MSG);
        }
    }
}
