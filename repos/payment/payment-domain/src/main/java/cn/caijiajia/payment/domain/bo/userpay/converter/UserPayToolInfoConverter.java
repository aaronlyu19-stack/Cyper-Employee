package cn.caijiajia.payment.domain.bo.userpay.converter;

import cn.caijiajia.payment.common.req.GetUserPayToolInfoReq;
import cn.caijiajia.payment.common.resp.GetUserPayToolInfoResp;
import cn.caijiajia.payment.domain.bo.userpay.GetUserPayToolInfoInput;
import cn.caijiajia.payment.domain.bo.userpay.GetUserPayToolInfoOutput;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Component
@Mapper(componentModel = "spring", uses = {UserPayToolInfoConverter.class})
public interface UserPayToolInfoConverter {

    /**
     * req 2 bo -------------- begin ----------------
     */
    GetUserPayToolInfoInput mappingGetUserPayToolInfoReq2GetUserPayToolInfoInput(GetUserPayToolInfoReq getUserPayToolInfoReq);
    /**
     * req 2 bo -------------- begin ----------------
     */


    /**
     * bo 2 resp -------------- begin ----------------
     */
    GetUserPayToolInfoResp mappingGetUserPayToolInfoOutput2GetUserPayToolInfoResp(GetUserPayToolInfoOutput getUserPayToolInfoOutput);
    /**
     * bo 2 resp -------------- end ----------------
     */

    /**
     * do 2 bo -------------- begin ----------------
     */

    /**
     * do 2 bo -------------- end ----------------
     */
}