package cn.caijiajia.feecalculator.client.loancore;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.ContractClient;
import cn.sunline.feignclient.StmtQueryClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.ContractInfoFeign;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.TNQContractReqFeign;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryReqFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * loancore相关查询接口封装
 */
@Service
public class LoanCoreProxy {

    @Autowired
    private ContractClient contractClient;
    @Autowired
    private StmtQueryClient stmtQueryClient;
    @Autowired
    private TnqBillClientV2 tnqBillClientV2;


    public TNTStmtQueryRespFeign getStmtQueryRespFeign(String uid, List<String> stmtNos) {
        TNTStmtQueryReqFeign stmtQueryReq = new TNTStmtQueryReqFeign();
        stmtQueryReq.setContrNo(queryContrNo(uid));
        stmtQueryReq.setStmtNoList(stmtNos);
        return stmtQueryClient.tntStmtQueryGroup(stmtQueryReq);
    }

    /**
     * 查询合同号，查询账期信息前置步骤，不建议单独使用
     * @param uid
     * @return
     */
    public String queryContrNo(String uid) {
        //查询合同信息
        TNQContractReqFeign tnqContractReq = new TNQContractReqFeign();
        tnqContractReq.setUid(uid);
        tnqContractReq.setRange("C");
        List<String> productGroupCd = Lists.newArrayList("DCP_GROUP");
        tnqContractReq.setProductGroupCd(productGroupCd);
        TNQContractRespFeign respFeign = contractClient.tnqContract(tnqContractReq);

        if (respFeign == null || CollectionUtils.isEmpty(respFeign.getContrList())) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "查询合同号失败");
        }

        ContractInfoFeign contractInfoFeign = respFeign.getContrList().get(0);
        return contractInfoFeign.getContrNo();
    }


    public Map<String, LoanInfoNewItemFeignV2> queryClsLoanMapByBillNos(List<String> orderNos) {
        List<LoanInfoNewItemFeignV2> clsLoanList = queryClsLoanByBillNos(orderNos);
        return clsLoanList.stream()
                .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity()));
    }

    public List<LoanInfoNewItemFeignV2> queryClsLoanByBillNos(List<String> billNos) {
        TNQBillReqFeign var1 = new TNQBillReqFeign();
        var1.setBillNos(billNos);
        var1.setRange("T");
        TnqBillRespFeignV2 resp = tnqBillClientV2.tnqBillV2(var1);
        return resp != null ? resp.getLoanList() : Lists.newArrayList();
    }
}
