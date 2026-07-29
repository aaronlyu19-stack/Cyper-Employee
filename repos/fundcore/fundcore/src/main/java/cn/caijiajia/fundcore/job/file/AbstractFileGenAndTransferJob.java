package cn.caijiajia.fundcore.job.file;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONArray;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * 文件生成与上传Job
 * <p>
 * 文件的输入参数应该为：[日期字符串]
 *
 * @Author wangjingyuan
 * @Date 2019-05-30 10:17
 * @Version 1.0
 **/
@Slf4j
public abstract class AbstractFileGenAndTransferJob extends FundcoreJobExecutor {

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
            // 获取当前job要生成的文件类型
            FileGenTypeEnum fileGenType = getGenType();

            // 判断是否有限制日期
            Date startDt;
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            FileGenAndTransferFlowService service = fileGenAndTransferFactory.getSupportService(fileGenType);
            if (Strings.isNotEmpty(externalData)) {
                if (externalData.contains(":")) {
                    String[] dateStrAry = externalData.split(":");
                    Date beginDate = DateUtils.stringToDate(dateStrAry[0], DateStyle.YYYYMMDD);
                    Date endDate = DateUtils.stringToDate(dateStrAry[1], DateStyle.YYYYMMDD);
                    while (beginDate.compareTo(endDate) <= 0) {
                        service.genAndTransfer(beginDate, bank, fileGenType);
                        beginDate = new DateTime(beginDate).plusDays(1).toDate();
                    }
                } else if (isJsonArray(externalData)) {
                    List<String> dateStrs = JSONArray.parseArray(externalData, String.class);
                    for (String dateStr : dateStrs) {
                        startDt = DateUtils.stringToDate(dateStr, "yyyyMMdd");
                        service.genAndTransfer(startDt, bank, fileGenType);
                    }
                } else {
                    startDt = DateUtils.stringToDate(externalData, "yyyyMMdd");
                    service.genAndTransfer(startDt, bank, fileGenType);
                }
            } else {
                startDt = DateTime.now().plusDays(-1).toDate();
                service.genAndTransfer(startDt, bank, fileGenType);
            }
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("上传文件失败", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "上传文件失败");
        }
    }

    protected abstract FileGenTypeEnum getGenType();

    /***
     * 判断是否是jsonarray
     * @param jsonStr
     * @return
     */
    public boolean isJsonArray(String jsonStr) {
        try {
            JSONArray.parseArray(jsonStr, String.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
