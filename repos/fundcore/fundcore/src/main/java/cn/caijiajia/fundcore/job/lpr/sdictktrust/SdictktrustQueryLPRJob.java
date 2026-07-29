package cn.caijiajia.fundcore.job.lpr.sdictktrust;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.sdictktrust.SdictktrustLprInfoResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 国投 LPR 信息同步
 *
 * @author zhangyusong
 * @date 2019-11-28
 */
@Slf4j
@JobInfo(jobName = "sdictktrustQueryLPRJob")
public class SdictktrustQueryLPRJob extends FundcoreJobExecutor {


    @Autowired
    private SdictktrustLprInfoResolveService sdictktrustLprInfoResolveService;

    @Override
    protected void executeInternal(String externalData) {
        try {

            sdictktrustLprInfoResolveService.saveLprInfo();
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("LPR信息查询失败", e);
            throw new CjjServerException(ErrorResponse.LPR_QUERY_ERROR_CODE, ErrorResponse.LPR_QUERY_ERROR_MSG);
        }
    }

    /**
     * 设置资方
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SDICTKTRUST.name());
        return externalData;
    }
}
