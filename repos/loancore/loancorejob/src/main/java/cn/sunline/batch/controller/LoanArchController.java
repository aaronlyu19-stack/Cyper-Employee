package cn.sunline.batch.controller;

import cn.sunline.batch.controller.req.LoanArchRollbackReq;
import cn.sunline.batch.controller.resp.LoanArchRollbackResp;
import cn.sunline.cls.own.batch.datamigrate.arch.LoanArchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

/**
 * 归档数据管理接口
 *
 * @author changliang
 * @date 2026/4/1
 */
@Api(value = "归档数据管理")
@RestController
@RequestMapping("/arch")
public class LoanArchController {

    private static final Logger log = LoggerFactory.getLogger(LoanArchController.class);

    @Autowired
    private LoanArchService loanArchService;

    /**
     * 归档订单捞回（从HBase恢复到MySQL）
     *
     * @param req 捞回请求，包含待捞回的订单号列表
     * @return 捞回结果
     */
    @ApiOperation(value = "归档订单捞回")
    @PostMapping(value = "/rollback", produces = "application/json;charset=UTF-8")
    public LoanArchRollbackResp rollback(@Valid @RequestBody LoanArchRollbackReq req) {
        log.info("归档订单捞回请求, uid:{}, billNos:{}", req.getUid(), req.getBillNos());

        List<String> successBillNos = new ArrayList<>();
        List<LoanArchRollbackResp.FailDetail> failDetails = new ArrayList<>();

        for (String billNo : req.getBillNos()) {
            try {
                loanArchService.rollbackLoanInfo(billNo);
                successBillNos.add(billNo);
                log.info("归档订单捞回成功, uid:{}, billNo:{}", req.getUid(), billNo);
            } catch (Exception e) {
                log.warn("归档订单捞回失败, uid:{}, billNo:{}, 原因:{}", req.getUid(), billNo, e.getMessage(), e);
                failDetails.add(new LoanArchRollbackResp.FailDetail(billNo, e.getMessage()));
            }
        }

        LoanArchRollbackResp resp = new LoanArchRollbackResp();
        resp.setSuccess(failDetails.isEmpty());
        resp.setSuccessBillNos(successBillNos);
        resp.setFailDetails(failDetails);

        return resp;
    }
}
