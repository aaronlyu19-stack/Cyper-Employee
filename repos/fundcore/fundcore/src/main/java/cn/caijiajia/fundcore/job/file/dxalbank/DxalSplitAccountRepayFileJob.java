package cn.caijiajia.fundcore.job.file.dxalbank;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.job.file.mucfc.AbstractMucfcFileTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONArray;
import com.google.common.base.Splitter;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * 大兴的三方分账文件，输入日期为结束日期。
 * 前天的11点 - 昨天的11点(包括11点)这样，
 * Created by huangshimin on 2022-03-16.
 */
@JobInfo
public class DxalSplitAccountRepayFileJob extends AbstractFileGenAndTransferJob {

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
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            FileGenAndTransferFlowService service = fileGenAndTransferFactory.getSupportService(fileGenType);
            if (Strings.isNotEmpty(externalData)) {
                List<String> dateList = Splitter.on(",").splitToList(externalData);
                for (String date : dateList) {
                    service.genAndTransfer(DateUtils.stringToDate(date, DateStyle.YYYYMMDD), bank, fileGenType);
                }
            } else {
                Date startDt = DateTime.now().plusDays(-1).toDate();
                service.genAndTransfer(startDt, bank, fileGenType);
            }
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "上传文件失败");
        }
    }

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAY;
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DXALBANK.name());
        return externalData;
    }
}
