package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.paymentengine.common.enums.DepositHandleStatusEnum;
import cn.caijiajia.paymentengine.common.request.DepositReq;
import cn.caijiajia.paymentengine.common.request.DepositResultReq;
import cn.caijiajia.paymentengine.common.response.DepositResp;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositInput;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositOutput;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositResultInput;
import cn.caijiajia.paymentengine.service.deposit.IDepositService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Objects;

/**
 * @program paymentcore-parent
 * @description: 打款流程
 * @author: moruihai
 * @create: 2019/04/15 10:39
 */
@RestController
@Api(description = "支付中心打款接口")
@RequestMapping("deposit")
public class DepositController {
    @Autowired
    private IDepositService depositService;

    /**
     * 打款接口
     *
     * @param depositReq
     * @return
     */
    @RequestMapping(value = "submit", method = RequestMethod.POST)
    @ApiOperation("打款接口")
    public DepositResp submitDeposit(@Valid @RequestBody DepositReq depositReq) {
        DepositInput depositInput = new DepositInput();
        BeanUtils.copyProperties(depositReq, depositInput);
        DepositOutput depositOutput = depositService.submitDeposit(depositInput);
        return convertOutputToResp(depositOutput);
    }

    /**
     * 打款查询接口
     *
     * @param resultReq
     * @return
     */
    @RequestMapping(value = "result", method = RequestMethod.POST)
    @ApiOperation("打款查询接口")
    public DepositResp depositResult(@Valid @RequestBody DepositResultReq resultReq) {
        DepositResultInput resultInput = new DepositResultInput();
        BeanUtils.copyProperties(resultReq, resultInput);
        DepositOutput depositOutput = depositService.queryDepositResult(resultInput);
        if (Objects.isNull(depositOutput)) {
            return null;
        }
        return convertOutputToResp(depositOutput);
    }

    private DepositResp convertOutputToResp(DepositOutput depositOutput) {
        return DepositResp.builder()
                .applyNo(depositOutput.getApplyNo())
                .handleStatus(convertDepositRespStatus(depositOutput.getHandleStatus()))
                .handleDesc(depositOutput.getHandleDesc()).build();

    }

    private String convertDepositRespStatus(String status) {
        return DepositHandleStatusEnum.INIT.name().equals(status) ? DepositHandleStatusEnum.PROCESSING.name() : status;

    }
}
