package cn.caijiajia.fundcore.job.file.standard;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.util.DateStyle.YYYYMMDD;

/**
 * 文件生成与上传Job
 *
 * @author admin
 */
@Slf4j
public abstract class AbstractFundStandardFileGenAndTransferJob extends FundcoreJobExecutor {

    @Autowired
    private FundStandardFileOperateFactory fileOperateFactory;

    private static final String COLON = ":";

    /**
     * 执行业务处理逻辑
     *
     * @param externalData job传入参数
     */
    @Override
    public void executeInternal(String externalData) {
        try {
            // 获取当前job要生成的文件类型
            FileGenTypeEnum fileGenType = getGenType();

            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            FundStandardFileOperateService service = fileOperateFactory.getSupportService(bank);
            Date startDt;
            // job没有入参
            if (StringUtils.isBlank(externalData)) {
                startDt = DateTime.now().plusDays(-1).toDate();
                service.execute(startDt, bank, fileGenType);
                return;
            }
            // job入参以":"分割
            if (externalData.contains(COLON)) {
                String[] dateStrAry = externalData.split(COLON);
                Date beginDate = DateUtils.stringToDate(dateStrAry[0], YYYYMMDD);
                Date endDate = DateUtils.stringToDate(dateStrAry[1], YYYYMMDD);
                while (beginDate.compareTo(endDate) <= 0) {
                    service.execute(beginDate, bank, fileGenType);
                    beginDate = new DateTime(beginDate).plusDays(1).toDate();
                }
                return;
            }
            // job入参为JSONArray
            if (isJsonArray(externalData)) {
                List<String> dateStringList = JSON.parseArray(externalData, String.class);
                for (String dateStr : dateStringList) {
                    startDt = DateUtils.stringToDate(dateStr, YYYYMMDD);
                    service.execute(startDt, bank, fileGenType);
                }
                return;
            }
            // job入参默认值为"yyyyMMdd"日期
            startDt = DateUtils.stringToDate(externalData, YYYYMMDD);
            service.execute(startDt, bank, fileGenType);
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("标准化-文件生成传输失败", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "标准化-文件生成传输失败");
        }
    }

    /**
     * 获取文件生成类型
     *
     * @return 文件生成类型
     */
    protected abstract FileGenTypeEnum getGenType();

    /***
     * 判断是否是 JSONArray
     *
     * @param jsonStr json 字符串
     * @return true--是JSONArray，不是--JSONArray
     */
    public boolean isJsonArray(String jsonStr) {
        try {
            JSON.parseArray(jsonStr, String.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
