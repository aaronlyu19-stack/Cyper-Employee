package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.collection.common.req.ReductionFrontDataReq;
import cn.caijiajia.collection.common.resp.ReductionFrontDataResp;
import cn.caijiajia.collection.feignclient.ReductionFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @description: 贷后接口代理类
 * @author: xiajiyun
 * @createDate: 2022-12-07 1:57 下午
 */
@Service
@Slf4j
public class ReductionProx {

    @Autowired
    private ReductionFeignClient reductionFeignClient;

    /**
     * 调账减免，前置数据获取
     * 获取贷后经办、客户减免数据
     * @param handlerId
     * @param uid
     */
    public ReductionFrontDataResp getFrontData(Long handlerId, String uid) {
        try {
            ReductionFrontDataReq var1 = new ReductionFrontDataReq();
            var1.setHandlerId(handlerId);
            var1.setUid(uid);
            ReductionFrontDataResp frontData = reductionFeignClient.getFrontData(var1);
//            String str = "{\"customer\":{\"allPlanMaxAmount\":0,\"canAllPlanAdjust\":false,\"canCurrentPlanAdjust\":true,\"currentPlanMaxAmount\":0,\"overduePlanMaxAmount\":11,\"recommendationFactor\":\"19.92\"},\"user\":{\"canAdjustAmount\":99,\"canAdjustNum\":888}}";
//            ReductionFrontDataResp frontData = JSON.parseObject(str, ReductionFrontDataResp.class);
            Checker.checkAndThrowException(Objects.isNull(frontData), "该经办或客户uid不满足减免规则");
            return frontData;
        } catch (CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.error("调账减免，前置数据获取, 调用接口异常：", e);
            throw new CjjClientException(12001, "调账减免，前置数据获取异常：" + e.getMessage());
        }
    }

    /**
     * 调账减免，前置数据获取,且校验经办字段
     *
     * @param handlerId
     * @param uid
     */
    public ReductionFrontDataResp getFrontDataAndCheckUser(Long handlerId, String uid) {
        ReductionFrontDataResp frontData = getFrontData(handlerId, uid);
        checkFrontDataByUser(frontData);
        return frontData;
    }

    /**
     * 调账减免，前置数据获取,且校验客户字段
     *
     * @param handlerId
     * @param uid
     */
    public ReductionFrontDataResp getFrontDataAndCheckCustomer(Long handlerId, String uid) {
        ReductionFrontDataResp frontData = getFrontData(handlerId, uid);
        checkFrontDataByCustomer(frontData);
        return frontData;
    }

    /**
     * 校验经办字段
     *
     * @param reductionFrontDataResp
     * @return
     */
    public void checkFrontDataByUser(ReductionFrontDataResp reductionFrontDataResp) {
        Checker.checkAndThrowException(Objects.isNull(reductionFrontDataResp.getUser()), "前置数据获取异常：经办信息返回为空");
        ReductionFrontDataResp.User user = reductionFrontDataResp.getUser();
        Checker.checkAndThrowException(Objects.isNull(user.getCanAdjustNum()), "前置数据获取异常：可减免客户数量返回为空");
        Checker.checkAndThrowException(Objects.isNull(user.getCanAdjustAmount()), "前置数据获取异常：可减免金额额度返回为空");
    }


    /**
     * 校验客户字段
     *
     * @param reductionFrontDataResp
     * @return
     */
    public void checkFrontDataByCustomer(ReductionFrontDataResp reductionFrontDataResp) {
        Checker.checkAndThrowException(Objects.isNull(reductionFrontDataResp.getCustomer()), "前置数据获取异常：客户信息返回为空");
    }


}
