package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.common.req.SendVCodeReq;
import cn.caijiajia.hbloandeal.common.req.VerifyVcodeReq;
import cn.caijiajia.hbloandeal.common.resp.SendVCodeResp;
import cn.caijiajia.hbloandeal.service.CcpBaseService;
import cn.caijiajia.hbloandeal.service.card.signcard.ISignCardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Objects;

/**
 * 老版本客户端在用发动码
 *
 * @author shehong
 * @date 2019/3/7
 */
@RestController
@RequestMapping("/vcode")
@Api("动码")
public class VcodeController {
    @Autowired
    private ISignCardService signCardService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CcpBaseService ccpBaseService;

    /**
     * 「协议支付」判断是否需要发动码
     * 包含绑储蓄卡，切换储蓄卡，设置默认卡，补协议支付，借款，还款等场景
     */
    @ApiOperation("发送动码")
    @RequestMapping(value = "/send", method = RequestMethod.POST)
    public SendVCodeResp signCardVCodeSend(@RequestBody SendVCodeReq sendVCodeReq) {
        // todo:埋点
        ccpBaseService.verifySession();
        VCodeSendInput input = modelMapper.map(sendVCodeReq, VCodeSendInput.class);
        if (StringUtils.isNotBlank(input.getCardId()) && Objects.equals(input.getScene(), VCodeSceneCode.SEND_VCODE)) {
            input.setScene(VCodeSceneCode.REPAY);
        }
        VCodeSendOutput output = signCardService.signCardVCodeSend(input);
        SendVCodeResp resp = SendVCodeResp.builder()
                .needVerifyCode(output.isNeedVerifyCode())
                .seqNo(output.getSeqNo())
                .tip(output.getTip())
                .mobile(output.getMobile())
                .build();
        if (BooleanUtils.isFalse(resp.isNeedVerifyCode())) {
            resp.setTip(null);
            resp.setSeqNo(null);
            resp.setMobile(null);
        }
        return resp;
    }

    /**
     * 「协议支付」验证动码
     * 包含绑储蓄卡，切换储蓄卡，设置默认卡，补协议支付，借款，还款等场景
     */
    @ApiOperation("验证动码")
    @RequestMapping(value = "/verify", method = RequestMethod.POST)
    public void signCardVCodeVerify(@RequestBody @Valid VerifyVcodeReq verifyVcodeReq) {
        ccpBaseService.verifySession();
        VCodeVerifyInput input = modelMapper.map(verifyVcodeReq, VCodeVerifyInput.class);
        signCardService.signCardVCodeVerify(input);
    }
}
