package cn.caijiajia.fundcore.job.contract;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.pre.FileTransferServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.pre.IFileTransferPreService;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 合同上传Job
 *
 * @Author wangjingyuan
 * @Date 2019-05-30 10:17
 * @Version 1.0
 **/
@Slf4j
public class ContractUploadJob extends FundcoreJobExecutor {

    @Autowired
    private FileTransferServiceFactory ftsFactory;

    /**
     * 执行业务处理逻辑
     *
     * @param externalData
     * @return
     */
    @Override
    protected void executeInternal(String externalData) {
        try {
            Date startDt;
            if (StringUtils.isNotEmpty(externalData)) {
                startDt = DateUtils.stringToDate(externalData, "yyyyMMdd");
            } else {
                startDt = DateTime.now().plusDays(-1).toDate();
            }
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            IFileTransferPreService service = ftsFactory.getFileTransferService(Strings.toLowerCase(bank) + ".contract.upload");
            service.prepareTransferFiles(startDt);
        } catch (Exception e) {
            log.warn("上传合同文件失败", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, ErrorResponse.CONTRACT_UPLOAD_ERR_MSG);
        }
    }

}
