/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2016 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.controller;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.constant.ErrorCodes;
import cn.caijiajia.user.common.constant.ErrorMsgs;
import cn.caijiajia.user.form.PendingMessageForm;
import cn.caijiajia.user.form.PushMessageForm;
import cn.caijiajia.user.form.UidForm;
import cn.caijiajia.user.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * deprecated
 * 去除user对push的依赖，下线这几个接口
 *
 * @author Elliott
 */
@RestController
public class MessageController {


    @Autowired
    private MessageService messageService;

    /**
     * 根据用户ID列表或者手机号码列表进行消息推送
     *
     * @param pushMessageForm
     */
    @RequestMapping(value = "/pushUserMessage", method = RequestMethod.POST)
    public void pushUserMessage(@Valid @RequestBody PushMessageForm pushMessageForm) {
        throw new CjjClientException(ErrorCodes.ERR_DEPRECATED_API_CODE, ErrorMsgs.ERR_DEPRECATED_API_MSG);
    }

    /**
     * 由其它系统在确保 uid 和 deviceToken 等关联后调用，处理代推送给用户的消息
     *
     * @param uidForm
     */
    @RequestMapping(value = "/pushUserMessagesInQueue", method = RequestMethod.POST)
    public void pushUserMessagesInQueue(@Valid @RequestBody UidForm uidForm) {
        throw new CjjClientException(ErrorCodes.ERR_DEPRECATED_API_CODE, ErrorMsgs.ERR_DEPRECATED_API_MSG);
    }

    /**
     * 保存用户带推送消息记录
     *
     * @param pendingMessageForm
     */
    @RequestMapping(value = "/pendUserMessage", method = RequestMethod.POST)
    public void savePendingMessage(@Valid @RequestBody PendingMessageForm pendingMessageForm) {
        throw new CjjClientException(ErrorCodes.ERR_DEPRECATED_API_CODE, ErrorMsgs.ERR_DEPRECATED_API_MSG);
    }
}
