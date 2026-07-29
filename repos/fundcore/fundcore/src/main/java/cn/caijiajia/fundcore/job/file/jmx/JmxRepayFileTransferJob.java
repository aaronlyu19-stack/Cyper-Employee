package cn.caijiajia.fundcore.job.file.jmx;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.config.job.JmxJobActive;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.jmx.JmxRepayAndTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 金美信还款详细信息
 * @Author: zhanghua
 * @CreateDate: 2019-09-03 15:40
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-09-03 15:40
 * @UpdateRemark:
 * @Version: 1.0
 */
@JmxJobActive
@JobInfo(jobName = "jmxRepayFileTransferJob")
@Slf4j
public class JmxRepayFileTransferJob extends AbstractJmxFileTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAY;
    }

    @Autowired
    private JmxRepayAndTransferService jmxRepayAndTransferService;

    @Override
    public void executeInternal(String externalData) {
        try {
            // 获取当前job要生成的文件类型
            FileGenTypeEnum fileGenType = getGenType();
            // 判断是否有限制日期
            String startDt;
            if (Strings.isNotEmpty(externalData)) {
                startDt = externalData;
            } else {
                startDt = DateUtils.dateToString(DateTime.now().plusDays(-1).toDate(), DateStyle.YYYYMMDD);
            }
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            jmxRepayAndTransferService.genAndTransfer(startDt, bank, fileGenType);
        } catch (CjjClientException e) {
            throw e;
        } catch (
                Exception e) {
            log.warn("上传文件失败", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, ErrorResponse.CONTRACT_UPLOAD_ERR_MSG);
        }

    }
}
