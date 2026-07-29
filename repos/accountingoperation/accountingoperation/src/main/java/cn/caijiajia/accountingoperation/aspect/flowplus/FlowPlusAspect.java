package cn.caijiajia.accountingoperation.aspect.flowplus;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Name: FlowPlusService<br>
 * Date: 2018/8/13<br>
 * Time: 上午11:45<br>
 * 封装 flow plus 相关的异常 这货太多出问题了...
 * <p>
 * 封装之后调用出忙不过来都抛 client exception
 * 并给出比 忙不过来 更好的 error message
 *
 * @author yaocheng
 */
@Aspect
@Component
@Slf4j
public class FlowPlusAspect {
//    /**
//     * @param point the jointpoint of method in {@link cn.caijiajia.flowplus.client.FlowPlusRpc}
//     */
//    // https://stackoverflow.com/a/8464375/4680436
//    @SuppressWarnings("MethodMayBeStatic")
//    public Object dealWithFlowplusCommonError(ProceedingJoinPoint point) throws Throwable {
//        try {
//            return point.proceed();
//        } catch (HttpClientException e) {
//            //  调用方传入的数据不对 
//            ErrorResponse errorResponse = e.getErrorResponse();
//            if (errorResponse != null && isCommonError(errorResponse)) {
//                log.warn("调用 flowplus 报忙不过来: method name: {}, input args:{}", point.getSignature().getName(), point.getArgs());
//                throw new CjjClientException(ErrorResponseConstants.CALL_FLOW_PLUS_500_CODE,
//                        "调工单系统flowplus报错." + StringUtils.defaultIfBlank(errorResponse.getDeveloperMessage(), ""), e);
//            } else {
//                throw e;
//            }
//        }
//    }
//
//    private static boolean isCommonError(ErrorResponse errorResponse) {
//        return HttpStatus.INTERNAL_SERVER_ERROR.value() == errorResponse.getStatus() && errorResponse.getCode() == GlobalErrorResponseConstants.COMMON_SERVER_ERROR_CODE && GlobalErrorResponseConstants.COMMON_SERVER_ERROR_MESSAGE.equals(errorResponse.getMessage());
//    }
}
