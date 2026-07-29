///*
// * Caijiajia confidential
// * <p>
// * Copyright (C) 2019 Shanghai Shuhe Co., Ltd. All rights reserved.
// * <p>
// * No parts of this file may be reproduced or transmitted in any form or by any means,
// * electronic, mechanical, photocopying, recording, or otherwise, without prior written
// * permission of Shanghai Shuhe Co., Ltd.
// */
//package cn.caijiajia.channelcore.integration.http.feign.vcode;
//
//import cn.caijiajia.zhongxinchannel.entity.req.SendVCodeForm;
//import cn.caijiajia.zhongxinchannel.entity.req.VcodeVerifyReq;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestMethod;
//
//import javax.validation.Valid;
//import java.util.Map;
//
///*
// * created by xiongyongquan on 20191122
// */
//@FeignClient(name="vcode", path="/vcode")
//public interface VcodeFeignClient {
//
//    @RequestMapping(value = "/send", method = RequestMethod.POST)
//    Map<String, Object> sendVCode(@Valid @RequestBody SendVCodeForm sendVCodeForm);
//
//    @RequestMapping(value = "/verify", method = RequestMethod.POST)
//    void verifyVCode(@Valid @RequestBody VcodeVerifyReq req);
//}
