package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.creditdata.common.req.UserPhotoReq;
import cn.caijiajia.creditdata.common.resp.PhotoSupplierDataResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "creditdata", path = "/creditdata")
public interface CreditDataFeignClient {

    /**
     * 包含是否可以 截图参数
     *
     * @param req 是否拿截图请求
     * @return
     */
    @PostMapping("/supplierData/photos/v2")
    PhotoSupplierDataResp getUserLivePhotos(@RequestBody UserPhotoReq req);
}
