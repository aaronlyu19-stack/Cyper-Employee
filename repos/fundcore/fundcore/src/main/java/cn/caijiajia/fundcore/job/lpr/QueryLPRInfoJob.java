package cn.caijiajia.fundcore.job.lpr;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LprQueryParam;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.lpr.ILprInfoResolveService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 查询LPR信息
 *
 * @Author wangjingyuan
 * @Date 2019-06-25 20:59
 * @Version 1.0
 **/
@Slf4j
public class QueryLPRInfoJob extends FundcoreJobExecutor {

    @Autowired
    private List<ILprInfoResolveService> lprInfoResolveServiceList;

    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;

    @Override
    protected void executeInternal(String externalData) {
        try {

            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            ILprInfoResolveService analysisService = ServiceSupportUtils.getAnalysisService(lprInfoResolveServiceList, BankEnum.valueOf(bank), defaultLprInfoResolveService);

            LprQueryParam lprQueryParam = LprQueryParam.builder()
                    .bank(bank).build();
            analysisService.saveLprInfo(lprQueryParam);
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("LPR信息查询失败", e);
            throw new CjjServerException(ErrorResponse.LPR_QUERY_ERROR_CODE, ErrorResponse.LPR_QUERY_ERROR_MSG);
        }
    }

}
