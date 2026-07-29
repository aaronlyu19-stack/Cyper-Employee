package cn.sunline.cls.own.facility.query;

import cn.caijiajia.framework.global.GlobalErrorResponseConstants;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.own.facility.query.exception.LoanQueryException;
import cn.sunline.cls.own.facility.query.req.LoanInfoQueryReq;
import cn.sunline.cls.own.facility.query.resp.LoanInfoQueryResp;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <pre>
 * 通用订单查询方法
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/17
 */
@Service
public class ClsLoanInfoQueryService {

    public Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private List<BaseLoanInfoQueryService> loanInfoQueryServices;

    /**
     * 通用订单查询
     *
     * @param req
     * @return
     */
    public LoanInfoQueryResp queryLoanInfo(LoanInfoQueryReq req) {
        String uid = req.getUid();
        List<String> billNos = req.getBillNos();
        List<String> cusOrderNos = req.getCusOrderNos();
        if (StringUtils.isBlank(uid) && CollectionUtils.isEmpty(billNos) && CollectionUtils.isEmpty(cusOrderNos)) {
            RespCode.E_001.exception("uid billNo and cusOrderNo all null");
        }

        QueryRange range = req.getQueryRange();
        BaseLoanInfoQueryService loanInfoQueryService = this.fetchLoanInfoQueryService(range);
        return loanInfoQueryService.fetchData(req);
    }

    private BaseLoanInfoQueryService fetchLoanInfoQueryService(QueryRange range) {
        return loanInfoQueryServices.stream().filter(service -> service.range(range)).findFirst()
                .orElseThrow(() -> new LoanQueryException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                        String.format("%s range cant match LoanInfoQueryService", range)));
    }

}
