package cn.caijiajia.fundcore.job.file;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 文件生成与上传Job
 * <p>
 * 文件的输入参数应该为：资方名称,文件生成类型[,日期字符串]
 *
 * @Author wangjingyuan
 * @Date 2019-05-30 10:17
 * @Version 1.0
 **/
@Slf4j
@Deprecated
@JobInfo(jobName = "fileGenAndTransferJob")
public class FileGenAndTransferJob extends FundcoreJobExecutor {

    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;

    /**
     * 执行业务处理逻辑
     *
     * @param externalData
     * @return
     */
    @Override
    public void executeInternal(String externalData) {
        try {
            String[] extDatas = externalData.split(",");
            if (extDatas.length < 1) {
                throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, "输入参数错误");
            }
            // 获取当前job要生成的文件类型
            FileGenTypeEnum fileGenType = FileGenTypeEnum.getEnum(extDatas[0]);

            // 判断是否有限制日期
            Date startDt;
            if (extDatas.length > 1) {
                startDt = DateUtils.stringToDate(extDatas[1], "yyyyMMdd");
            } else {
                startDt = DateTime.now().plusDays(-1).toDate();
            }

            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            FileGenAndTransferFlowService service = fileGenAndTransferFactory.getSupportService(fileGenType);
            service.genAndTransfer(startDt, bank, fileGenType);
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("上传文件失败", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, ErrorResponse.CONTRACT_UPLOAD_ERR_MSG);
        }
    }

}
