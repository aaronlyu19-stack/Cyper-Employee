package cn.caijiajia.fundcore.job.file.xztrust;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.filetransform.FileContext;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.converter.FileContextConverter;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.utils.LocalDateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.Date;

/**
 * XZTRUST,--date=20201212  --fileTypeList=REPAYPLAN,LEND  --assetIdList=XZTRUST_01,XZTRUST_02
 *
 * 执行日期
 * --date=20201212
 *
 * 文件类型
 * 多个文件以|分割
 * --fileTypeList=REPAYFILE|MARGINFILE
 *
 * Created by huangshimin on 2020-12-21.
 */
@Slf4j
@JobInfo
public class XzTrustFileTransferJob extends FundcoreJobExecutor {

    @Autowired
    private FileContextConverter fileContextConverter;

    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;


    @Override
    protected void executeInternal(String externalData) {
        FileContext fileContext = fileContextConverter.resolveContext(externalData.trim());
        log.info("西藏job入参:{}", JSONObject.toJSONString(fileContext));

        if (fileContext == FileContext.empty()) {
            throw new CjjClientException(ErrorResponse.JOB_EXECUTE_EXCEPTION_CODE, ErrorResponse.JOB_EXECUTE_EXCEPTION_MSG);
        }
        fileContext.setBank(DbKeyThreadlocalStore.getBankThreadLocal());

        fileContext.getAssetIdList().forEach(assetId -> {
            for (FileGenTypeEnum fileGenTypeEnum : fileContext.getFileGenTypeEnums()) {
                for (LocalDate fileDt : fileContext.getFileDts()) {
                    executeFileGenAndTransfer(fileGenTypeEnum, LocalDateUtils.localDateToDate(fileDt), assetId);
                }
            }
        });
    }


    private void executeFileGenAndTransfer(FileGenTypeEnum fileGenType, Date startDt, String assetId) {
        try {
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            bank = bank + "," + assetId;
            log.info("执行资方{}{}生成{}文件上传", bank, DateUtils.dateToString(startDt, DateStyle.YYYY_MM_DD), fileGenType.getDesc());
            FileGenAndTransferFlowService service = fileGenAndTransferFactory.getSupportService(fileGenType);
            service.genAndTransfer(startDt, bank, fileGenType);
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("上传文件失败", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "上传文件失败");
        }
    }
}
