/*
 * Copyright (C) 2016 Square, Inc.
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

import cn.caijiajia.payment.service.paychannel.yqb.client.impl.paygw.YqbIapsBuilder;
import cn.caijiajia.payment.service.paychannel.yqb.impl.YqbFunctions;
import lombok.extern.slf4j.Slf4j;
import okhttp3.ResponseBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import retrofit2.Converter;

import java.io.IOException;

@Slf4j
@Service
class IapsResponseBodyConverter implements Converter<ResponseBody, String> {

    @Autowired
    private YqbFunctions yqbFunctions;

    @Override
    public String convert(ResponseBody src) throws IOException {
        return YqbIapsBuilder.buildResp(src.string(), yqbFunctions.getYqbConfig());
    }
}
