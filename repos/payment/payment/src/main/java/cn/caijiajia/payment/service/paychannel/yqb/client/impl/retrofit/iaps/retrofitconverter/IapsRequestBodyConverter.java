/*
 * Copyright (C) 2015 Square, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package cn.caijiajia.payment.service.paychannel.yqb.client.impl.retrofit.iaps.retrofitconverter;

import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.util.IapsEncryptUtils;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import org.springframework.stereotype.Service;
import retrofit2.Converter;

@Slf4j
@Service
final class IapsRequestBodyConverter<T> implements Converter<T, RequestBody> {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private static final MediaType MEDIA_TYPE = MediaType.get("application/x-www-form-urlencoded; charset=UTF-8");

    @Override
    public RequestBody convert(T value) {
        PAY_LOG.info("平安壹钱包IAPS请求明文：" + JSON.toJSONString(value));
        String msg = IapsEncryptUtils.createRequestText(value, true);
        RequestBody requestBody = RequestBody.create(MEDIA_TYPE, msg);
        PAY_LOG.info("平安壹钱包IAPS请求密文：" + msg);
        return requestBody;
    }
}
