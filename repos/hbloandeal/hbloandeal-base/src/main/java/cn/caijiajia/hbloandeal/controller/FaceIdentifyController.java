package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.hbloandeal.annotation.VerifySession;
import cn.caijiajia.hbloandeal.lend.req.FaceIdentifyReq;
import cn.caijiajia.hbloandeal.lend.resp.LicenseAgreementResp;
import cn.caijiajia.hbloandeal.lend.resp.NeedFaceIdentifyResp;
import cn.caijiajia.hbloandeal.service.impl.FaceIdentifyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author shehong
 * @date 2019/6/12
 */
@RestController
@Api(description = "人行授权协议与人脸识别")
public class FaceIdentifyController {

    @Autowired
    private FaceIdentifyService faceIdentifyService;

    @ApiOperation("人行授权协议")
    @RequestMapping(value = "/lend/queryLicenseAgreement", method = RequestMethod.GET)
    public LicenseAgreementResp queryLicenseAgreement(String assetBank) {
        return faceIdentifyService.queryLicenseAgreement(assetBank);
    }

    @ApiOperation("是否需要人脸识别")
    @VerifySession
    @RequestMapping(value = "/lend/needFaceIdentify", method = RequestMethod.GET)
    public NeedFaceIdentifyResp needFaceIdentify(String assetBank, String loanLifeToken) {
        return faceIdentifyService.needFaceIdentify(assetBank, loanLifeToken);
    }

    @ApiOperation("人脸识别")
    @VerifySession
    @RequestMapping(value = "/lend/faceIdentify", method = RequestMethod.POST)
    public void faceIdentify(@RequestBody FaceIdentifyReq faceIdentifyReq) {
        faceIdentifyService.faceIdentify(faceIdentifyReq);
    }
}
