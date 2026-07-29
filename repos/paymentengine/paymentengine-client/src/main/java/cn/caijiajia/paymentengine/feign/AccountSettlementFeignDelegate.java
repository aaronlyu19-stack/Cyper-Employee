package cn.caijiajia.paymentengine.feign;

import cn.caijiajia.accountsettlement.common.dto.deposit.DepositSummaryDto;
import cn.caijiajia.accountsettlement.common.request.deposit.UpdateDepositStatusRequest;
import cn.caijiajia.accountsettlement.common.response.GenericResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;
import java.util.List;

@FeignClient(value = "accountsettlement",path = "/accountsettlement")
public interface AccountSettlementFeignDelegate {

    @RequestMapping(value = "/deposit/getUnDepositedDataList", method = RequestMethod.GET)
    GenericResponse<List<DepositSummaryDto>> getUnDepositedDataList();

    @RequestMapping(value = "/deposit/updateDepositStatus", method = RequestMethod.POST)
    GenericResponse updateDepositStatus(@Valid @RequestBody UpdateDepositStatusRequest request);
}
