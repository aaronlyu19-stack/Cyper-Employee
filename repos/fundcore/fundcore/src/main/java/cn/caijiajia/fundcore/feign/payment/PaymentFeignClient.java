//package cn.caijiajia.fundcore.feign.payment;
//
//import cn.caijiajia.bankgateway.common.bo.PaymentResultBo;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Map;
//
///**
// * PaymentFeignClient
// *
// * @Author wangjingyuan
// * @Date 2019-06-04 18:16
// * @Version 1.0
// **/
//@FeignClient("payment")
//@RequestMapping("/payment")
//public interface PaymentFeignClient {
//
//    /**
//     * 同步用户扣款
//     *
//     * @param req
//     * @return
//     */
//    @PostMapping("/userPay")
//    PaymentResultBo payment(@RequestBody Map<String, Object> req);
//
//    /**
//     * 异步用户扣款
//     *
//     * @param req
//     * @return
//     */
//    @PostMapping("/asyncUserPay")
//    PaymentResultBo paymentAsync(@RequestBody Map<String, Object> req);
//
//    /**
//     * 查询payment
//     * @param req
//     * @return
//     */
//    @RequestMapping(value = "/searchLog", method = RequestMethod.GET)
//    PaymentResultBo searchLog(@RequestParam Map<String, String> req);
//
//}
