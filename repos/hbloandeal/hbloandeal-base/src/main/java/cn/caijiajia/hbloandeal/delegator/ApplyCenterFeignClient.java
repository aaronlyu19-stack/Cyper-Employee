package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.applycenter.common.req.IDCardInfoReq;
import cn.caijiajia.applycenter.common.req.JudgeNeedFaceRecognizeReq;
import cn.caijiajia.applycenter.common.req.QueryLightCreditListReq;
import cn.caijiajia.applycenter.common.req.supplement.SaveFaceInfoReq;
import cn.caijiajia.applycenter.common.resp.JudgeNeedFaceRecognizeResp;
import cn.caijiajia.applycenter.common.resp.QueryLightCreditListResp;
import cn.caijiajia.applycenter.common.resp.api.AcCreditLightChannelInfoResp;
import cn.caijiajia.applycenter.common.vo.SubmitSupplementDataResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@FeignClient(name = "applycenter", path = "/applycenter")
public interface ApplyCenterFeignClient {

    /**
     * 判断用户是否在大额贷白名单中
     *
     * @param uid
     * @return
     */
    @GetMapping("/hugeLoan/isInWhiteList")
    Boolean isInWhiteList(@RequestParam("uid") String uid);

    /**
     * 判断用户是否在灰名单补件中
     *
     * @param uid
     * @return
     */
    @GetMapping("/isGreyListIng")
    Boolean isGreyListIng(@RequestParam("uid") String uid);

    /**
     * 保存人脸识别信息
     *
     * @param saveFaceInfoReq
     */
    @PostMapping("/supplementV2/saveFaceInfo")
    void saveFaceInfo(@RequestBody @Valid SaveFaceInfoReq saveFaceInfoReq);

    /**
     * 是否需要人脸识别
     *
     * @param judgeNeedFaceRecognizeReq
     */
    @PostMapping("/judgeNeedFaceRecognize")
    JudgeNeedFaceRecognizeResp judgeNeedFaceRecognize(@RequestBody @Valid JudgeNeedFaceRecognizeReq judgeNeedFaceRecognizeReq);

    @PostMapping(value = "/saveIdCardInfo")
    SubmitSupplementDataResp saveIdCardInfo(@RequestBody @Valid IDCardInfoReq idCardInfoReq);

    /**
     * * 查询用户的轻资产授权情况
     *
     * @param uid
     */
    @GetMapping("/lightChannelAuthorize/{uid}")
    List<AcCreditLightChannelInfoResp> queryLightChannelAuthorizeList(@PathVariable("uid") String uid);

    /**
     * 查询用户当前可申请的轻资产列表（包含补件情况）
     *
     * @param req
     */
    @PostMapping("/lightCreditApplyInfo")
    QueryLightCreditListResp queryLightCreditApplyInfo(@RequestBody @Valid QueryLightCreditListReq req);
}
