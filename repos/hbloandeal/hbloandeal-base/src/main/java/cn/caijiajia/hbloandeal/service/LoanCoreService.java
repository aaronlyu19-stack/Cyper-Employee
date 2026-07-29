package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.ContractClient;
import cn.sunline.feignclient.StmtQueryClient;
import cn.sunline.feignclient.model.tnq.ContractInfoFeign;
import cn.sunline.feignclient.model.tnq.TNQContractReqFeign;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryReqFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author guoyk
 */
@Service
@Slf4j
public class LoanCoreService {

    @Autowired
    private ContractClient contractClient;

    @Autowired
    private StmtQueryClient stmtQueryClient;

    public static final String RANG_C = "C";

    public static final String DCP_GROUP = "DCP_GROUP";

    public static final String RANG_B = "B";

    public static final String PAY_FLAG_Y = "Y";

    /**
     * 查询合同详情获得合同号
     */
    public String queryEnjoyPayContractNo(String uid){
        TNQContractReqFeign req = new TNQContractReqFeign();
        req.setUid(uid);
        req.setProductGroupCd(Lists.newArrayList(DCP_GROUP));
        req.setRange(RANG_C);

        TNQContractRespFeign contractResp = null;
        try {
            contractResp = contractClient.tnqContract(req);
        } catch (HttpClientException ex) {
            log.warn(String.format("/loancore/TNQContract HttpClientException by req %s", req.toString()), ex);
        } catch (Exception ex) {
            log.error(String.format("/loancore/TNQContract Exception by req %s", req.toString()), ex);
        }
        if (null !=  contractResp && CollectionUtils.isNotEmpty(contractResp.getContrList())){
            return contractResp.getContrList().get(0).getContrNo();
        }
        return null;
    }

    /**
     * 查询合同详情
     */
    public TNQContractRespFeign queryContractInfo(TNQContractReqFeign req) {
        try {
            return contractClient.tnqContract(req);
        } catch (HttpClientException ex) {
            log.warn(String.format("/loancore/tnqContract HttpClientException by req %s", req.toString()), ex);
        } catch (Exception ex) {
            log.error(String.format("/loancore/tnqContract Exception by req %s", req.toString()), ex);
        }
        return new TNQContractRespFeign();
    }

    /**
     * 查询账单
     */
    public TNTStmtQueryRespFeign queryBillInfo(String contrNo, String repayStatus, List<String> stmtNoList) {
        //无合同号的处理方案
        if(StringUtil.isNullOrEmpty(contrNo)){
            return new TNTStmtQueryRespFeign();
        }
        TNTStmtQueryReqFeign req = new TNTStmtQueryReqFeign();
        req.setContrNo(contrNo);
        req.setStmtNoList(stmtNoList);
        req.setRepayStatus(repayStatus);
        try {
            return stmtQueryClient.tntStmtQueryGroup(req);
        } catch (HttpClientException ex) {
            log.warn(String.format("/loancore/tntStmtQuery HttpClientException by req %s", req.toString()), ex);
        } catch (Exception ex) {
            log.error(String.format("/loancore/TNTStmtQuery Exception by req %s", req.toString()), ex);
        }
        return new TNTStmtQueryRespFeign();
    }

    //还享花快速还款，还款处理中入口拦截。
    public void enjoyPayFastRepayIntercept(String uid,String productType,List<String> billCycleList){
        if (BusinessTypeEnum.ENJOY_PAY.name().equals(productType)){
            String contractNo = queryEnjoyPayContractNo(uid);
            TNTStmtQueryRespFeign queryRespFeign = queryBillInfo(contractNo,null,billCycleList);
            List<String> billNos = Lists.newArrayList();
            queryRespFeign.getStmtList().forEach(x->  x.getTermList().forEach(y -> billNos.add(y.getBillNo())));
            //调用合同详情
            TNQContractReqFeign req = new TNQContractReqFeign();
            req.setUid(uid);
            req.setBillNos(billNos);
            req.setRange(RANG_B);
            TNQContractRespFeign contractResp = queryContractInfo(req);
            if (havePayingStatus(contractResp)){
                throw new CjjClientException(ErrorResponseConstants.ENJOY_PAY_PAYING_REPAY_ERROR_CODE,ErrorResponseConstants.ENJOY_PAY_PAYING_REPAY_ERROR_MSG);
            }
        }
    }

    //判断一笔订单是否有还款中
    public boolean havePayingStatus(TNQContractRespFeign contractResp){
        final AtomicBoolean havePaying = new AtomicBoolean(false);
        List<ContractInfoFeign> contractList = contractResp.getContrList();
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(contractList)){
            contractList.stream().forEach(x ->{
                if (org.apache.commons.collections.CollectionUtils.isNotEmpty(x.getLoanList())){
                    x.getLoanList().stream().forEach(y -> {
                        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(y.getTermList())){
                            y.getTermList().stream().forEach(z ->{
                                if(PAY_FLAG_Y.equals(z.getPayFlag())) {
                                    havePaying.set(true);
                                }
                            });
                        }
                    });
                }
            });
        }
        return havePaying.get();
    }


}
