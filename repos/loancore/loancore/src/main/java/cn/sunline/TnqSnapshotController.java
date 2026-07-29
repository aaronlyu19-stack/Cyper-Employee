package cn.sunline;

import cn.sunline.cls.base.service.api.tnq.proto.TnqLoanSnapshotReq;
import cn.sunline.cls.base.service.api.tnq.proto.TnqLoanSnapshotResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * <pre>
 * 快照数据查询接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
@Api(value = "快照数据查询接口")
@RestController
public class TnqSnapshotController {

    /**
     * 订单快照数据查询
     */
    private final static String TNQ_LOAN_SNAPSHOT = "tnqLoanSnapshot";

    @Autowired
    private ControllerHandler controllerHandler;

    @ApiOperation(value = "订单快照数据查询接口")
    @PostMapping(value = "/tnqLoanSnapshot", produces = "application/json;charset=UTF-8")
    public TnqLoanSnapshotResp tnqContract(@RequestBody TnqLoanSnapshotReq req) {
        return controllerHandler.handler(TNQ_LOAN_SNAPSHOT, req, TnqLoanSnapshotResp.class);
    }
}
