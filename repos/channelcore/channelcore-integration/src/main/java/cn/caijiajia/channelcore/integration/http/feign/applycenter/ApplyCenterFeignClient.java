/*
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2019 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.channelcore.integration.http.feign.applycenter;

import cn.caijiajia.applycenter.common.bo.AuditResultResp;
import cn.caijiajia.applycenter.common.req.IdCardOcrReq;
import cn.caijiajia.applycenter.common.req.supplement.SaveIDCardInfoReq;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.applycenter.common.resp.SceneSupplymentResp;
import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.suppliercommon.face.res.IdCardOcrResp;
import com.alibaba.fastjson.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


@FeignClient(name = "applycenter", path = "/applycenter")
public interface ApplyCenterFeignClient {

    /**
     * 身份证ocr
     *
     * @param idCardOcrReq
     * @return
     */
    @RequestMapping(value = "/idCard/idCardOcr", method = RequestMethod.POST)
    IdCardOcrResp ocrIdCard(@Validated @RequestBody IdCardOcrReq idCardOcrReq);

    @PostMapping("/serviceApi/channelApply")
    ApplyResp channelApply(@RequestBody JSONObject req);

    @PostMapping(value = "/supplementV2/sceneSupplyment")
    public SceneSupplymentResp sceneSupplyment(@RequestBody @Valid SceneSupplymentReq sceneSupplymentReq);
    /**
     * 根据案件号查询导流结果
     *
     * @param uid     uid
     * @param lawId   案件号
     * @param fundTag 导流标识
     * @return 资方审核结果列表
     * @see cn.caijiajia.applycenter.common.constant.FundTagEnum  fundTag 导流标识枚举
     */
    @GetMapping("/fund/flow/queryResultList")
    AuditResultResp queryFundList(@RequestParam("uid") String uid,
                                  @RequestParam("lawId") String lawId,
                                  @RequestParam("fundTag") String fundTag);

    /**
     * 保存身份证信息
     *
     * @param saveIDCardInfoReq
     */
    @RequestMapping(value = "/supplementV2/saveIdCardInfo", method = RequestMethod.POST)
    void saveIdCardInfo(@RequestBody @Valid SaveIDCardInfoReq saveIDCardInfoReq);

}
